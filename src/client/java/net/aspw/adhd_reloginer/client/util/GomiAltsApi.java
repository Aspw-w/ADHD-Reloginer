package net.aspw.adhd_reloginer.client.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

public final class GomiAltsApi {

    private static final String BASE_URL = "https://alts.husei.cc";
    private static final int REQUEST_TIMEOUT_MS = 15000;
    private static final int DELIVERY_ATTEMPT_LIMIT = 10;
    private static final long DELIVERY_RETRY_INTERVAL_MS = 350L;
    private static final int TASK_POLL_LIMIT = 90;
    private static final long TASK_POLL_INTERVAL_MS = 700L;
    private static final Pattern SKU_LEVEL_PATTERN = Pattern.compile("(?i)^NFA_(\\d+)\\+?$");

    private GomiAltsApi() {
    }

    public static String purchaseToken(String apiKey, Pool pool) throws Exception {
        String normalizedKey = apiKey == null ? "" : apiKey.trim();
        if (normalizedKey.isEmpty()) {
            throw new GomiAltsException("GomiAlts API key is empty");
        }
        if (pool == null) {
            throw new GomiAltsException("GomiAlts account pool is missing");
        }

        JsonElement stockResponse = executeJson(
                buildUri("/accounts/stock", Map.of("type", pool.apiName)),
                normalizedKey
        );
        String sku = selectAvailableSku(stockResponse);
        if (sku == null) {
            throw new GomiAltsException("No " + pool.apiName + " GomiAlts stock is available");
        }

        Map<String, String> purchaseParameters = new LinkedHashMap<>();
        purchaseParameters.put("type", pool.apiName);
        purchaseParameters.put("name", sku);
        purchaseParameters.put("bancheck", "false");
        JsonElement purchaseResponse = executePurchaseWithRetries(
                buildUri("/accounts/get", purchaseParameters),
                normalizedKey
        );

        String token = findString(purchaseResponse, "token");
        if (token == null) {
            String taskId = findString(purchaseResponse, "taskid");
            if (taskId != null) {
                token = pollTaskForToken(normalizedKey, taskId);
            }
        }
        if (token == null || token.isBlank()) {
            throw new GomiAltsException("GomiAlts purchase did not return a token");
        }
        return token.trim();
    }

    private static JsonElement executePurchaseWithRetries(URI uri, String apiKey) throws Exception {
        GomiAltsException lastDeliveryError = null;
        for (int attempt = 1; attempt <= DELIVERY_ATTEMPT_LIMIT; attempt++) {
            try {
                return executeJson(uri, apiKey);
            } catch (GomiAltsException exception) {
                if (!isRetryableDeliveryError(exception) || attempt == DELIVERY_ATTEMPT_LIMIT) {
                    if (lastDeliveryError == null) {
                        throw exception;
                    }
                    throw new GomiAltsException(
                            "GomiAlts delivery failed after " + DELIVERY_ATTEMPT_LIMIT + " attempts: " + exception.getMessage(),
                            exception
                    );
                }
                lastDeliveryError = exception;
                try {
                    Thread.sleep(DELIVERY_RETRY_INTERVAL_MS);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new GomiAltsException("GomiAlts delivery retry was interrupted", interruptedException);
                }
            }
        }
        throw lastDeliveryError == null
                ? new GomiAltsException("GomiAlts delivery failed")
                : lastDeliveryError;
    }

    private static boolean isRetryableDeliveryError(GomiAltsException exception) {
        String message = exception.getMessage();
        if (message == null) {
            return false;
        }
        String normalizedMessage = message.toLowerCase(Locale.ROOT);
        return normalizedMessage.contains("auth_error") || normalizedMessage.contains("flow_stopped_");
    }

    private static String pollTaskForToken(String apiKey, String taskId) throws Exception {
        for (int attempt = 0; attempt < TASK_POLL_LIMIT; attempt++) {
            try {
                Thread.sleep(TASK_POLL_INTERVAL_MS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new GomiAltsException("GomiAlts task was interrupted", exception);
            }

            JsonElement taskResponse = executeJson(
                    buildUri("/accounts/task", Map.of("taskid", taskId)),
                    apiKey
            );
            String token = findString(taskResponse, "token");
            if (token != null && !token.isBlank()) {
                return token.trim();
            }

            String status = findString(taskResponse, "status");
            if (status != null) {
                String normalizedStatus = status.toLowerCase(Locale.ROOT);
                if (!normalizedStatus.equals("ban checking")
                        && !normalizedStatus.equals("pending")
                        && !normalizedStatus.equals("running")) {
                    throw new GomiAltsException("GomiAlts task failed: " + status);
                }
            }
        }
        throw new GomiAltsException("GomiAlts task timed out");
    }

    private static JsonElement executeJson(URI uri, String apiKey) throws Exception {
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(REQUEST_TIMEOUT_MS)
                .setConnectionRequestTimeout(REQUEST_TIMEOUT_MS)
                .setSocketTimeout(REQUEST_TIMEOUT_MS)
                .build();

        HttpGet request = new HttpGet(uri);
        request.setHeader("Accept", "application/json");
        request.setHeader("X-API-Key", apiKey);

        try (CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(requestConfig).build();
             CloseableHttpResponse response = client.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = response.getEntity() == null
                    ? ""
                    : EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            if (statusCode < 200 || statusCode >= 300) {
                throw createHttpException(statusCode, responseBody);
            }
            if (responseBody.isBlank()) {
                throw new GomiAltsException("GomiAlts returned an empty response");
            }

            JsonElement responseJson;
            try {
                responseJson = JsonParser.parseString(responseBody);
            } catch (RuntimeException exception) {
                throw new GomiAltsException("GomiAlts returned invalid JSON", exception);
            }
            throwIfApiError(responseJson);
            return responseJson;
        }
    }

    private static GomiAltsException createHttpException(int statusCode, String responseBody) {
        if (statusCode == 401) {
            return new GomiAltsException("Invalid GomiAlts API key");
        }
        if (statusCode == 403) {
            return new GomiAltsException("GomiAlts API key does not have permission");
        }
        if (statusCode == 429) {
            return new GomiAltsException("GomiAlts API rate limit reached");
        }

        String apiError = extractErrorMessage(responseBody);
        return new GomiAltsException(apiError == null
                ? "GomiAlts request failed (HTTP " + statusCode + ")"
                : apiError);
    }

    private static void throwIfApiError(JsonElement responseJson) throws GomiAltsException {
        if (!responseJson.isJsonObject()) {
            return;
        }
        JsonObject object = responseJson.getAsJsonObject();
        JsonElement ok = object.get("ok");
        if (ok != null && ok.isJsonPrimitive() && !ok.getAsBoolean()) {
            String error = primitiveString(object.get("error"));
            throw new GomiAltsException(error == null ? "GomiAlts request failed" : error);
        }
    }

    private static String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            JsonElement json = JsonParser.parseString(responseBody);
            if (json.isJsonObject()) {
                return primitiveString(json.getAsJsonObject().get("error"));
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private static URI buildUri(String path, Map<String, String> parameters) {
        StringBuilder uri = new StringBuilder(BASE_URL).append(path);
        if (!parameters.isEmpty()) {
            uri.append('?');
            boolean first = true;
            for (Map.Entry<String, String> parameter : parameters.entrySet()) {
                if (!first) {
                    uri.append('&');
                }
                first = false;
                uri.append(encode(parameter.getKey())).append('=').append(encode(parameter.getValue()));
            }
        }
        return URI.create(uri.toString());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String selectAvailableSku(JsonElement stockResponse) {
        LinkedHashMap<String, Double> candidates = new LinkedHashMap<>();
        collectSkuCandidates(stockResponse, candidates, 0);
        return candidates.entrySet().stream()
                .filter(entry -> entry.getValue() > 0.0D)
                .min(Comparator.comparingInt(entry -> skuLevel(entry.getKey())))
                .map(Map.Entry::getKey)
                .orElseGet(() -> hasPositiveStock(stockResponse, 0) ? "NFA_1+" : null);
    }

    private static void collectSkuCandidates(JsonElement element, Map<String, Double> candidates, int depth) {
        if (element == null || element.isJsonNull() || depth > 12) {
            return;
        }
        if (element.isJsonPrimitive()) {
            String value = primitiveString(element);
            if (looksLikeSku(value)) {
                mergeCandidate(candidates, value, 1.0D);
            }
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectSkuCandidates(child, candidates, depth + 1);
            }
            return;
        }

        JsonObject object = element.getAsJsonObject();
        String namedSku = firstString(object, "product_name", "name", "sku", "product", "id");
        if (looksLikeSku(namedSku)) {
            mergeCandidate(candidates, namedSku, readAvailability(object));
        }

        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (looksLikeSku(entry.getKey())) {
                mergeCandidate(candidates, entry.getKey(), readAvailability(entry.getValue()));
            }
            if ((entry.getKey().equals("product_name") || entry.getKey().equals("name") || entry.getKey().equals("sku") || entry.getKey().equals("product") || entry.getKey().equals("id"))
                    && entry.getValue().isJsonPrimitive()
                    && looksLikeSku(primitiveString(entry.getValue()))) {
                continue;
            }
            collectSkuCandidates(entry.getValue(), candidates, depth + 1);
        }
    }

    private static void mergeCandidate(Map<String, Double> candidates, String name, double availability) {
        candidates.merge(name, availability, Math::max);
    }

    private static double readAvailability(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return 0.0D;
        }
        if (element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive().isBoolean()) {
                return element.getAsBoolean() ? 1.0D : 0.0D;
            }
            String stringValue = primitiveString(element);
            if ("true".equalsIgnoreCase(stringValue)) {
                return 1.0D;
            }
            if ("false".equalsIgnoreCase(stringValue)) {
                return 0.0D;
            }
            try {
                return element.getAsDouble();
            } catch (RuntimeException ignored) {
                return 1.0D;
            }
        }
        if (!element.isJsonObject()) {
            return 1.0D;
        }

        JsonObject object = element.getAsJsonObject();
        JsonElement soldOut = object.get("sold_out");
        if (soldOut != null && soldOut.isJsonPrimitive() && soldOut.getAsBoolean()) {
            return 0.0D;
        }
        for (String key : new String[]{"stock", "count", "quantity", "available", "in_stock"}) {
            JsonElement value = object.get(key);
            if (value != null && !value.isJsonNull()) {
                return readAvailability(value);
            }
        }
        return 1.0D;
    }

    private static boolean hasPositiveStock(JsonElement element, int depth) {
        if (element == null || element.isJsonNull() || depth > 12) {
            return false;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                if (hasPositiveStock(child, depth + 1)) {
                    return true;
                }
            }
            return false;
        }
        if (!element.isJsonObject()) {
            return false;
        }

        JsonObject object = element.getAsJsonObject();
        for (String key : new String[]{"stock", "count", "quantity", "available", "in_stock"}) {
            JsonElement value = object.get(key);
            if (value != null && value.isJsonPrimitive() && readAvailability(value) > 0.0D) {
                return true;
            }
        }
        for (JsonElement child : object.asMap().values()) {
            if (hasPositiveStock(child, depth + 1)) {
                return true;
            }
        }
        return false;
    }

    private static int skuLevel(String sku) {
        Matcher matcher = SKU_LEVEL_PATTERN.matcher(sku);
        if (!matcher.matches()) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return Integer.MAX_VALUE;
        }
    }

    private static boolean looksLikeSku(String value) {
        return value != null && value.toUpperCase(Locale.ROOT).startsWith("NFA_");
    }

    private static String firstString(JsonObject object, String... keys) {
        for (String key : keys) {
            String value = primitiveString(object.get(key));
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static String findString(JsonElement element, String key) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            for (JsonElement child : array) {
                String value = findString(child, key);
                if (value != null) {
                    return value;
                }
            }
            return null;
        }
        if (!element.isJsonObject()) {
            return null;
        }

        JsonObject object = element.getAsJsonObject();
        String directValue = primitiveString(object.get(key));
        if (directValue != null && !directValue.isBlank()) {
            return directValue;
        }
        for (JsonElement child : object.asMap().values()) {
            String value = findString(child, key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static String primitiveString(JsonElement element) {
        if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
            return null;
        }
        try {
            return element.getAsString();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public enum Pool {
        UNBAN("unban"),
        BANNED("banned");

        private final String apiName;

        Pool(String apiName) {
            this.apiName = apiName;
        }
    }

    public static class GomiAltsException extends Exception {
        public GomiAltsException(String message) {
            super(message);
        }

        public GomiAltsException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
