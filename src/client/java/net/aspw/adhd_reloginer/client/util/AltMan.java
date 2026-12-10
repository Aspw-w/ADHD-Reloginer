package net.aspw.adhd_reloginer.client.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.FriendsService;
import com.mojang.authlib.services.MinecraftServicesDiscoveryService;
import com.mojang.authlib.services.response.discovery.Discovery;
import com.mojang.authlib.services.response.discovery.DiscoveryResponse;
import com.mojang.authlib.services.response.discovery.Endpoint;
import com.mojang.authlib.services.response.discovery.Endpoints;
import com.mojang.authlib.services.signaling.MinecraftServicesSignalingService;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.util.UndashedUuid;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import net.aspw.adhd_reloginer.client.mixin.IMinecraftClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.server.Services;
import net.minecraft.util.Util;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class AltMan {

    private static final String ALTENING_AUTH_URL = "http://authserver.thealtening.com/";
    private static final String ALTENING_PASSWORD = "Dew";
    private static final String FREE_ALT_BASE_URL = "https://api.thealtening.com/v2/generate";
    private static final String FREE_ALT_API_KEY_URL = "https://uraguchi.okamabeauty.net/GPT/dwe45eysjg89u39r%5Bife/altenin.txt";
    private static final int FREE_ALT_TIMEOUT_MS = 15000;
    private static final String MICROSOFT_CLIENT_ID = "e92d34e9-149f-40fc-bbf2-5e5d4f3c43f4";
    private static final int MICROSOFT_REDIRECT_PORT = 42069;
    private static final URI MICROSOFT_TOKEN_URL = URI.create("https://login.live.com/oauth20_token.srf");
    private static final URI XBL_AUTH_URL = URI.create("https://user.auth.xboxlive.com/user/authenticate");
    private static final URI XSTS_AUTH_URL = URI.create("https://xsts.auth.xboxlive.com/xsts/authorize");
    private static final URI MINECRAFT_XBOX_LOGIN_URL = URI.create("https://api.minecraftservices.com/authentication/login_with_xbox");
    private static final URI MINECRAFT_ENTITLEMENTS_URL = URI.create("https://api.minecraftservices.com/entitlements/mcstore");
    private static final URI MINECRAFT_PROFILE_URL = URI.create("https://api.minecraftservices.com/minecraft/profile");
    private static final long SAVED_ACCESS_TOKEN_TTL_MS = 24L * 60L * 60L * 1000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path MICROSOFT_ACCOUNTS_PATH = FabricLoader.getInstance().getConfigDir().resolve("adhd_reloginer_ms_accounts.json");
    private static final String ALTENING_SESSION_HOST = "http://sessionserver.thealtening.com";
    private static final String ALTENING_SERVICES_HOST = "http://authserver.thealtening.com";
    private static final String ALTENING_PROFILES_HOST = "https://api.mojang.com";
    private static final DiscoveryResponse ALTENING_DISCOVERY = createAlteningDiscovery();

    private static UUID cachedUuid = null;
    private static String cachedUsername = null;
    private static String cachedToken = null;
    private static volatile boolean microsoftLoginInProgress;
    private static volatile HttpServer microsoftReplyServer;
    public static String lastLoginUsername = null;

    public static class LoginResult {
        private final String username;
        private final String uuid;
        private final String accessToken;

        public LoginResult(String username, String uuid, String accessToken) {
            this.username = username;
            this.uuid = uuid;
            this.accessToken = accessToken;
        }

        public String getUsername() {
            return username;
        }

        public String getUuid() {
            return uuid;
        }

        public String getAccessToken() {
            return accessToken;
        }
    }

    public static boolean loginWithToken(String token) {
        return loginWithToken(token, false);
    }

    public static boolean loginWithToken(String token, boolean saveMicrosoftAccessToken) {
        try {
            String normalizedToken = extractPrimaryToken(token);
            if (normalizedToken.isEmpty()) {
                return false;
            }

            if (isAlteningToken(normalizedToken)) {
                LoginResult loginResult = loginWithAlteningToken(normalizedToken);
                applySession(loginResult.getUsername(), loginResult.getUuid(), loginResult.getAccessToken(), createAlteningAuthService(), false);
                return true;
            }

            String[] profileToken = getProfileInfo(normalizedToken);
            applySession(profileToken[0], profileToken[1], normalizedToken, createMojangAuthService(), true);
            if (saveMicrosoftAccessToken) {
                saveMicrosoftAccessToken(profileToken[0], profileToken[1], normalizedToken);
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static LoginResult loginWithFreeAlt() throws Exception {
        String freeAltToken = fetchFreeAltToken();
        LoginResult loginResult = loginWithAlteningToken(freeAltToken);
        applySession(loginResult.getUsername(), loginResult.getUuid(), loginResult.getAccessToken(), createAlteningAuthService(), false);
        return loginResult;
    }

    public static boolean isMicrosoftLoginInProgress() {
        return microsoftLoginInProgress;
    }

    public static void cancelMicrosoftBrowserLogin() {
        if (microsoftReplyServer != null) {
            stopMicrosoftReplyServer();
            microsoftLoginInProgress = false;
        }
    }

    public static boolean isCurrentAccount(String uuid, String username) {
        User currentSession = Minecraft.getInstance().getUser();
        if (currentSession == null) {
            return false;
        }

        UUID currentUuid = currentSession.getProfileId();
        if (currentUuid != null && uuid != null && !uuid.isBlank()) {
            return currentUuid.equals(UndashedUuid.fromStringLenient(uuid));
        }

        String currentUsername = currentSession.getName();
        return currentUsername != null && username != null && currentUsername.equalsIgnoreCase(username);
    }

    public static String getRestoreTargetUsername() {
        return cachedUsername == null || cachedUsername.isBlank() ? null : cachedUsername;
    }

    public static boolean beginMicrosoftBrowserLogin(Consumer<LoginResult> callback) {
        synchronized (AltMan.class) {
            if (microsoftReplyServer != null) {
                stopMicrosoftReplyServer();
                microsoftLoginInProgress = false;
            }
            if (microsoftLoginInProgress) {
                return false;
            }
            microsoftLoginInProgress = true;
        }

        if (!startMicrosoftReplyServer(authToken -> {
            if (authToken == null) {
                microsoftLoginInProgress = false;
                if (callback != null) {
                    callback.accept(null);
                }
                return;
            }

            Thread loginThread = new Thread(() -> {
                LoginResult result = null;
                try {
                    result = loginWithMicrosoftAuthToken(authToken, true);
                } catch (Exception exception) {
                    exception.printStackTrace();
                } finally {
                    microsoftLoginInProgress = false;
                }

                if (callback != null) {
                    callback.accept(result);
                }
            }, "microsoft-browser-login-complete");
            loginThread.setDaemon(true);
            loginThread.start();
        })) {
            microsoftLoginInProgress = false;
            return false;
        }

        String redirectUri = "http://127.0.0.1:" + MICROSOFT_REDIRECT_PORT;
        String authUrl = "https://login.live.com/oauth20_authorize.srf"
                + "?client_id=" + encodeQueryParam(MICROSOFT_CLIENT_ID)
                + "&response_type=code"
                + "&redirect_uri=" + encodeQueryParam(redirectUri)
                + "&scope=" + encodeQueryParam("XboxLive.signin offline_access openid profile")
                + "&prompt=select_account";
        Blaze3D.openUri(URI.create(authUrl));
        return true;
    }

    public static List<SavedMicrosoftAccount> getSavedMicrosoftAccounts() {
        return readMicrosoftAccounts().stream()
                .sorted((left, right) -> Boolean.compare(right.favorite, left.favorite))
                .map(account -> new SavedMicrosoftAccount(account.username, account.uuid, account.isAccessTokenAccount(), account.favorite))
                .toList();
    }

    public static void deleteSavedMicrosoftAccount(String uuid) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        accounts.removeIf(account -> account.uuid != null && account.uuid.equalsIgnoreCase(uuid));
        writeMicrosoftAccounts(accounts);
    }

    public static void deleteSavedMicrosoftAccessTokenAccounts() {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        accounts.removeIf(StoredMicrosoftAccount::isAccessTokenAccount);
        writeMicrosoftAccounts(accounts);
    }

    public static void toggleSavedMicrosoftAccountFavorite(String uuid) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        for (StoredMicrosoftAccount account : accounts) {
            if (account.uuid != null && account.uuid.equalsIgnoreCase(uuid)) {
                account.favorite = !account.favorite;
                writeMicrosoftAccounts(accounts);
                return;
            }
        }
    }

    public static void moveSavedMicrosoftAccount(String uuid, int direction) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        for (int index = 0; index < accounts.size(); index++) {
            StoredMicrosoftAccount account = accounts.get(index);
            if (account.uuid != null && account.uuid.equalsIgnoreCase(uuid)) {
                int newIndex = Math.max(0, Math.min(accounts.size() - 1, index + direction));
                if (newIndex != index) {
                    accounts.remove(index);
                    accounts.add(newIndex, account);
                    writeMicrosoftAccounts(accounts);
                }
                return;
            }
        }
    }

    public static boolean beginSavedMicrosoftLogin(String uuid, Consumer<LoginResult> callback) {
        synchronized (AltMan.class) {
            if (microsoftLoginInProgress) {
                return false;
            }
            microsoftLoginInProgress = true;
        }

        Thread loginThread = new Thread(() -> {
            LoginResult result = null;
            try {
                StoredMicrosoftAccount account = readMicrosoftAccounts().stream()
                        .filter(savedAccount -> savedAccount.uuid != null && savedAccount.uuid.equalsIgnoreCase(uuid))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Saved Microsoft account not found"));
                if (account.isAccessTokenAccount()) {
                    if (account.isExpired()) {
                        throw new IllegalStateException("Saved Microsoft access token expired");
                    }
                    result = getMinecraftProfile(account.accessToken);
                    applySession(result.getUsername(), result.getUuid(), result.getAccessToken(), createMojangAuthService(), true);
                } else {
                    result = loginWithMicrosoftAuthToken(new MicrosoftAuthToken("", account.refreshToken), false);
                    updateSavedMicrosoftAccountToken(result.getUsername(), result.getUuid(), account.uuid, result.getAccessToken(), null);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            } finally {
                microsoftLoginInProgress = false;
            }

            if (callback != null) {
                callback.accept(result);
            }
        }, "saved-microsoft-login");
        loginThread.setDaemon(true);
        loginThread.start();
        return true;
    }

    public static boolean restoreTokenToLastAcc() {
        if (!canRestoreTokenToLastAcc()) {
            return false;
        }

        try {
            applySession(cachedUsername, UndashedUuid.toString(cachedUuid), cachedToken, createMojangAuthService(), true);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean canRestoreTokenToLastAcc() {
        if (!hasCachedSession()) {
            return false;
        }

        User currentSession = Minecraft.getInstance().getUser();
        if (currentSession == null) {
            return true;
        }

        UUID currentUuid = currentSession.getProfileId();
        if (currentUuid != null && cachedUuid != null) {
            return !currentUuid.equals(cachedUuid);
        }

        String currentUsername = currentSession.getName();
        return currentUsername == null || cachedUsername == null || !currentUsername.equalsIgnoreCase(cachedUsername);
    }

    private static LoginResult loginWithAlteningToken(String token) throws Exception {
        String sanitizedToken = sanitizeToken(token);
        if (sanitizedToken.isEmpty()) {
            throw new IllegalArgumentException("Token is empty");
        }

        JsonObject payload = new JsonObject();
        JsonObject agent = new JsonObject();
        agent.addProperty("name", "Minecraft");
        agent.addProperty("version", 1);
        payload.add("agent", agent);
        payload.addProperty("username", sanitizedToken);
        payload.addProperty("password", ALTENING_PASSWORD);
        payload.addProperty("clientToken", UUID.randomUUID().toString());

        JsonObject responseJson = new JsonParser().parse(executeRequest(
                URI.create(ALTENING_AUTH_URL + "authenticate"),
                "POST",
                payload.toString(),
                Map.of("Content-Type", "application/json")
        )).getAsJsonObject();
        if (!responseJson.has("accessToken") || responseJson.get("accessToken").isJsonNull()) {
            throw new IllegalStateException("TheAltening did not return an access token");
        }

        JsonObject selectedProfile = null;
        if (responseJson.has("selectedProfile") && responseJson.get("selectedProfile").isJsonObject()) {
            selectedProfile = responseJson.getAsJsonObject("selectedProfile");
        }

        if (selectedProfile == null && responseJson.has("availableProfiles") && responseJson.get("availableProfiles").isJsonArray() && responseJson.getAsJsonArray("availableProfiles").size() > 0 && responseJson.getAsJsonArray("availableProfiles").get(0).isJsonObject()) {
            selectedProfile = responseJson.getAsJsonArray("availableProfiles").get(0).getAsJsonObject();
        }

        if (selectedProfile == null || !selectedProfile.has("name") || !selectedProfile.has("id")) {
            throw new IllegalStateException("TheAltening did not return a valid profile");
        }

        return new LoginResult(
                selectedProfile.get("name").getAsString(),
                selectedProfile.get("id").getAsString(),
                responseJson.get("accessToken").getAsString()
        );
    }

    private static String fetchFreeAltToken() throws Exception {
        String apiKey = fetchFreeApiKey();
        JsonObject responseJson = new JsonParser().parse(executeRequest(
                URI.create(FREE_ALT_BASE_URL + "?key=" + encodeQueryParam(apiKey) + "&info=true"),
                "GET",
                null,
                Map.of("Accept", "application/json")
        )).getAsJsonObject();
        if (!responseJson.has("token") || responseJson.get("token").isJsonNull()) {
            throw new IllegalStateException("Unexpected free Altening response");
        }

        return responseJson.get("token").getAsString();
    }

    private static String fetchFreeApiKey() throws Exception {
        String apiKey = executeRequest(
                URI.create(FREE_ALT_API_KEY_URL),
                "GET",
                null,
                Map.of()
        ).replace("\uFEFF", "").trim();
        if (apiKey.contains("\n") || apiKey.contains("\r")) {
            String[] lines = apiKey.split("\\R");
            apiKey = lines.length > 0 ? lines[0].trim() : "";
        }

        if (apiKey.startsWith("key=")) {
            apiKey = apiKey.substring(4).trim();
        }

        if ((apiKey.startsWith("\"") && apiKey.endsWith("\"")) || (apiKey.startsWith("'") && apiKey.endsWith("'"))) {
            apiKey = apiKey.substring(1, apiKey.length() - 1).trim();
        }

        if (apiKey.isEmpty()) {
            throw new IllegalStateException("API key is empty");
        }

        return apiKey;
    }

    private static LoginResult loginWithMicrosoftAuthToken(MicrosoftAuthToken authToken, boolean saveAccount) throws Exception {
        MicrosoftAuthToken renewedToken = renewMicrosoftAuthToken(authToken);
        XstsToken xblToken = getXblToken(renewedToken);
        XstsToken xstsToken = getXstsToken(xblToken);
        String minecraftAccessToken = getMinecraftAccessToken(xblToken, xstsToken);
        if (!hasMinecraftEntitlement(minecraftAccessToken)) {
            throw new IllegalStateException("Microsoft account does not own Minecraft");
        }

        LoginResult loginResult = getMinecraftProfile(minecraftAccessToken);
        applySession(loginResult.getUsername(), loginResult.getUuid(), loginResult.getAccessToken(), createMojangAuthService(), true);

        if (saveAccount) {
            saveMicrosoftAccount(loginResult.getUsername(), loginResult.getUuid(), renewedToken.refreshToken());
        }

        return loginResult;
    }

    private static MicrosoftAuthToken renewMicrosoftAuthToken(MicrosoftAuthToken authToken) throws Exception {
        String payload = "client_id=" + encodeQueryParam(MICROSOFT_CLIENT_ID)
                + "&refresh_token=" + encodeQueryParam(authToken.refreshToken())
                + "&grant_type=refresh_token"
                + "&redirect_uri=" + encodeQueryParam("http://127.0.0.1:" + MICROSOFT_REDIRECT_PORT);
        return parseMicrosoftAuthToken(executeRequest(
                MICROSOFT_TOKEN_URL,
                "POST",
                payload,
                Map.of("Accept", "application/json", "Content-Type", "application/x-www-form-urlencoded")
        ));
    }

    private static XstsToken getXblToken(MicrosoftAuthToken authToken) throws Exception {
        String payload = "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\",\"RpsTicket\":\"d="
                + authToken.accessToken()
                + "\"},\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}";
        JsonObject json = new JsonParser().parse(executeRequest(
                XBL_AUTH_URL,
                "POST",
                payload,
                Map.of("Accept", "application/json", "Content-Type", "application/json")
        )).getAsJsonObject();
        return parseXstsToken(json);
    }

    private static XstsToken getXstsToken(XstsToken xblToken) throws Exception {
        String payload = "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"" + xblToken.token()
                + "\"]},\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}";
        JsonObject json = new JsonParser().parse(executeRequest(
                XSTS_AUTH_URL,
                "POST",
                payload,
                Map.of("Accept", "application/json", "Content-Type", "application/json")
        )).getAsJsonObject();
        return parseXstsToken(json);
    }

    private static String getMinecraftAccessToken(XstsToken xblToken, XstsToken xstsToken) throws Exception {
        String payload = "{\"identityToken\":\"XBL3.0 x=" + xblToken.uhs() + ";" + xstsToken.token()
                + "\",\"ensureLegacyEnabled\":true}";
        JsonObject json = new JsonParser().parse(executeRequest(
                MINECRAFT_XBOX_LOGIN_URL,
                "POST",
                payload,
                Map.of("Accept", "application/json", "Content-Type", "application/json")
        )).getAsJsonObject();
        return json.get("access_token").getAsString();
    }

    private static boolean hasMinecraftEntitlement(String minecraftAccessToken) throws Exception {
        JsonObject json = new JsonParser().parse(executeRequest(
                MINECRAFT_ENTITLEMENTS_URL,
                "GET",
                null,
                Map.of("Accept", "application/json", "Authorization", "Bearer " + minecraftAccessToken)
        )).getAsJsonObject();

        boolean hasProduct = false;
        boolean hasGame = false;
        JsonArray items = json.getAsJsonArray("items");
        if (items != null) {
            for (JsonElement item : items) {
                JsonObject itemObject = item.getAsJsonObject();
                String name = itemObject.get("name").getAsString();
                hasProduct |= "product_minecraft".equals(name);
                hasGame |= "game_minecraft".equals(name);
            }
        }
        return hasProduct && hasGame;
    }

    private static LoginResult getMinecraftProfile(String minecraftAccessToken) throws Exception {
        JsonObject json = new JsonParser().parse(executeRequest(
                MINECRAFT_PROFILE_URL,
                "GET",
                null,
                Map.of("Accept", "application/json", "Authorization", "Bearer " + minecraftAccessToken)
        )).getAsJsonObject();
        return new LoginResult(
                json.get("name").getAsString(),
                json.get("id").getAsString(),
                minecraftAccessToken
        );
    }

    private static MicrosoftAuthToken parseMicrosoftAuthToken(String responseBody) {
        JsonObject json = new JsonParser().parse(responseBody).getAsJsonObject();
        return new MicrosoftAuthToken(
                json.get("access_token").getAsString(),
                json.get("refresh_token").getAsString()
        );
    }

    private static XstsToken parseXstsToken(JsonObject json) {
        String token = json.get("Token").getAsString();
        JsonArray xui = json.getAsJsonObject("DisplayClaims").getAsJsonArray("xui");
        String uhs = xui.get(0).getAsJsonObject().get("uhs").getAsString();
        return new XstsToken(token, uhs);
    }

    private static boolean startMicrosoftReplyServer(Consumer<MicrosoftAuthToken> callback) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", MICROSOFT_REDIRECT_PORT), 0);
            microsoftReplyServer = server;
            server.createContext("/", exchange -> handleMicrosoftAuthReply(exchange, callback));
            server.setExecutor(null);
            server.start();
            return true;
        } catch (IOException exception) {
            microsoftReplyServer = null;
            return false;
        }
    }

    private static void handleMicrosoftAuthReply(HttpExchange exchange, Consumer<MicrosoftAuthToken> callback) throws IOException {
        MicrosoftAuthToken authToken = null;
        try {
            String code = readQueryParam(exchange.getRequestURI().getRawQuery(), "code");
            if (code != null && !code.isBlank()) {
                String payload = "client_id=" + encodeQueryParam(MICROSOFT_CLIENT_ID)
                        + "&code=" + encodeQueryParam(code)
                        + "&grant_type=authorization_code"
                        + "&redirect_uri=" + encodeQueryParam("http://127.0.0.1:" + MICROSOFT_REDIRECT_PORT);
                authToken = parseMicrosoftAuthToken(executeRequest(
                        MICROSOFT_TOKEN_URL,
                        "POST",
                        payload,
                        Map.of("Accept", "application/json", "Content-Type", "application/x-www-form-urlencoded")
                ));
                writeBrowserReply(exchange, "Microsoft login completed. You can return to Minecraft.");
            } else {
                writeBrowserReply(exchange, "Microsoft login failed. No authorization code was received.");
            }
        } catch (Exception exception) {
            exception.printStackTrace();
            writeBrowserReply(exchange, "Microsoft login failed. You can close this tab.");
        } finally {
            stopMicrosoftReplyServer();
        }

        callback.accept(authToken);
    }

    private static void writeBrowserReply(HttpExchange exchange, String message) throws IOException {
        byte[] response = ("<html><body><h3>" + message + "</h3></body></html>").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    private static void stopMicrosoftReplyServer() {
        HttpServer server = microsoftReplyServer;
        if (server != null) {
            server.stop(0);
            microsoftReplyServer = null;
        }
    }

    private static String readQueryParam(String rawQuery, String key) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }

        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && key.equalsIgnoreCase(urlDecode(parts[0]))) {
                return urlDecode(parts[1]);
            }
        }
        return null;
    }

    private static String urlDecode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static void saveMicrosoftAccount(String username, String uuid, String refreshToken) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        accounts.removeIf(account -> uuid.equalsIgnoreCase(account.uuid));
        accounts.add(new StoredMicrosoftAccount(username, uuid, refreshToken, null, 0L, false));
        writeMicrosoftAccounts(accounts);
    }

    private static void saveMicrosoftAccessToken(String username, String uuid, String accessToken) {
        saveMicrosoftAccessToken(username, uuid, accessToken, System.currentTimeMillis());
    }

    private static void saveMicrosoftAccessToken(String username, String uuid, String accessToken, long addedAtEpochMillis) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        accounts.removeIf(account -> uuid.equalsIgnoreCase(account.uuid));
        accounts.add(new StoredMicrosoftAccount(username, uuid, null, accessToken, addedAtEpochMillis, false));
        writeMicrosoftAccounts(accounts);
    }

    private static void updateSavedMicrosoftAccountToken(String username, String uuid, String oldUuid, String accessToken, Long addedAtEpochMillis) {
        List<StoredMicrosoftAccount> accounts = readMicrosoftAccounts();
        for (StoredMicrosoftAccount account : accounts) {
            if (account.uuid != null && account.uuid.equalsIgnoreCase(oldUuid)) {
                account.username = username;
                account.uuid = uuid;
                if (account.isAccessTokenAccount()) {
                    account.accessToken = accessToken;
                    if (addedAtEpochMillis != null) {
                        account.addedAtEpochMillis = addedAtEpochMillis;
                    }
                }
                writeMicrosoftAccounts(accounts);
                return;
            }
        }
    }

    private static void writeMicrosoftAccounts(List<StoredMicrosoftAccount> accounts) {
        try {
            Files.createDirectories(MICROSOFT_ACCOUNTS_PATH.getParent());

            try (Writer writer = Files.newBufferedWriter(MICROSOFT_ACCOUNTS_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(accounts, writer);
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    private static List<StoredMicrosoftAccount> readMicrosoftAccounts() {
        List<StoredMicrosoftAccount> accounts = new ArrayList<>();
        if (!Files.exists(MICROSOFT_ACCOUNTS_PATH)) {
            return accounts;
        }

        try (Reader reader = Files.newBufferedReader(MICROSOFT_ACCOUNTS_PATH, StandardCharsets.UTF_8)) {
            JsonElement root = new JsonParser().parse(reader);
            if (!root.isJsonArray()) {
                return accounts;
            }

            for (JsonElement element : root.getAsJsonArray()) {
                StoredMicrosoftAccount account = GSON.fromJson(element, StoredMicrosoftAccount.class);
                if (account != null && account.uuid != null && account.isUsable()) {
                    accounts.add(account);
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        if (accounts.removeIf(StoredMicrosoftAccount::isExpired)) {
            writeMicrosoftAccounts(accounts);
        }
        return accounts;
    }

    private static String executeRequest(URI uri, String method, String requestBody, Map<String, String> headers) throws Exception {
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(FREE_ALT_TIMEOUT_MS)
                .setConnectionRequestTimeout(FREE_ALT_TIMEOUT_MS)
                .setSocketTimeout(FREE_ALT_TIMEOUT_MS)
                .build();

        HttpClientBuilder clientBuilder = HttpClients.custom()
                .setDefaultRequestConfig(requestConfig);

        RequestBuilder requestBuilder = RequestBuilder.create(method).setUri(uri);
        headers.forEach(requestBuilder::setHeader);
        if (requestBody != null && !requestBody.isEmpty()) {
            requestBuilder.setEntity(new StringEntity(requestBody, StandardCharsets.UTF_8));
        }

        HttpUriRequest request = requestBuilder.build();
        try (CloseableHttpClient client = clientBuilder.build();
             CloseableHttpResponse response = client.execute(request)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = response.getEntity() == null
                    ? ""
                    : EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

            if (statusCode < 200 || statusCode >= 300 || responseBody.trim().isEmpty()) {
                String bodyPreview = responseBody.trim();
                if (bodyPreview.length() > 200) {
                    bodyPreview = bodyPreview.substring(0, 200) + "...";
                }
                throw new IllegalStateException("Request failed: " + statusCode + (bodyPreview.isEmpty() ? "" : " body=" + bodyPreview));
            }
            return responseBody;
        }
    }

    private static void applySession(String username, String uuid, String accessToken, MinecraftServicesDiscoveryService authService, boolean supportsSignaling) {
        Minecraft mc = Minecraft.getInstance();
        cacheCurrentSessionIfNeeded(mc);

        IMinecraftClient minecraftClientAccessor = (IMinecraftClient) mc;
        MinecraftServicesSignalingService previousSignalingClient = minecraftClientAccessor.getSignalingClient();
        if (previousSignalingClient != null) {
            previousSignalingClient.close();
            minecraftClientAccessor.setSignalingClient(null);
        }
        User session = new User(username, UndashedUuid.fromStringLenient(uuid), accessToken, Optional.empty(), Optional.empty());
        minecraftClientAccessor.setSession(session);
        minecraftClientAccessor.setApiServices(Services.create(authService, mc.gameDirectory));

        try {
            UserApiService apiService = authService.createUserApiService(session.getAccessToken());
            FriendsService friendsService = authService.createFriendsService(session.getAccessToken());
            RemoteFriendListUpdateHandler friendListUpdateHandler = new RemoteFriendListUpdateHandler(friendsService, mc);
            PlayerSocialManager playerSocialManager = new PlayerSocialManager(mc, apiService, friendsService, friendListUpdateHandler);

            RemoteFriendListUpdateHandler previousFriendListUpdateHandler = minecraftClientAccessor.getRemoteFriendListUpdateHandler();
            if (previousFriendListUpdateHandler != null) {
                previousFriendListUpdateHandler.close();
            }

            minecraftClientAccessor.setUserApiService(apiService);
            minecraftClientAccessor.setRemoteFriendListUpdateHandler(friendListUpdateHandler);
            minecraftClientAccessor.setSocialInteractionsManager(playerSocialManager);
            if (playerSocialManager.isFriendListEnabled()) {
                friendListUpdateHandler.start();
            }
            minecraftClientAccessor.setProfileKeys(ProfileKeyPairManager.create(apiService, session, mc.gameDirectory.toPath()));
            minecraftClientAccessor.setAbuseReportContext(ReportingContext.create(ReportEnvironment.local(), apiService));
            if (supportsSignaling && !mc.isOfflineDeveloperMode()) {
                MinecraftServicesSignalingService signalingClient = authService.createSignalingService(session.getAccessToken());
                signalingClient.addPresenceListener(playerSocialManager.getPresenceHandler()::updatePresenceWith);
                signalingClient.addFriendsListener(update -> friendListUpdateHandler.applyFriendUpdate(update.updateType(), update.friendDto()));
                minecraftClientAccessor.setSignalingClient(signalingClient);
                signalingClient.start();
            }
        } catch (Exception ignored) {
        }
        minecraftClientAccessor.setGameProfileFuture(CompletableFuture.supplyAsync(() -> mc.services().sessionService().fetchProfile(mc.getUser().getProfileId(), true), Util.ioPool()));

        lastLoginUsername = mc.getUser().getName();
        mc.execute(mc::updateTitle);
    }

    private static void cacheCurrentSessionIfNeeded(Minecraft minecraftClient) {
        if (cachedUuid == null || cachedUsername == null || cachedToken == null) {
            if (minecraftClient.getUser().getProfileId() != null && minecraftClient.getUser().getName() != null && minecraftClient.getUser().getAccessToken() != null) {
                cachedUuid = minecraftClient.getUser().getProfileId();
                cachedUsername = minecraftClient.getUser().getName();
                cachedToken = minecraftClient.getUser().getAccessToken();
                System.out.println("Cached " + cachedUsername);
            } else {
                System.out.println("Failed to cache acc");
            }
        }
    }

    private static MinecraftServicesDiscoveryService createMojangAuthService() {
        return MinecraftServicesDiscoveryService.create(Proxy.NO_PROXY, SharedConstants.getCurrentVersion().id());
    }

    private static MinecraftServicesDiscoveryService createAlteningAuthService() {
        // authlib only resolves endpoints through a discovery document, and its constructor that accepts one is private.
        try {
            Constructor<MinecraftServicesDiscoveryService> constructor = MinecraftServicesDiscoveryService.class
                    .getDeclaredConstructor(Proxy.class, boolean.class, Supplier.class, String.class);
            constructor.setAccessible(true);
            Supplier<DiscoveryResponse> discoverySupplier = () -> ALTENING_DISCOVERY;
            return constructor.newInstance(Proxy.NO_PROXY, true, discoverySupplier, SharedConstants.getCurrentVersion().id());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create The Altening auth service", e);
        }
    }

    // Same host layout as the old authlib Environment: session -> session host, Minecraft services -> services host, profiles -> Mojang API.
    private static DiscoveryResponse createAlteningDiscovery() {
        Endpoints authentication = new Endpoints(Map.of(
                "getPublicKeys", new Endpoint(ALTENING_SERVICES_HOST + "/publickeys"),
                "loginXbox", new Endpoint(ALTENING_SERVICES_HOST + "/authentication/login_with_xbox")
        ));
        Endpoints session = new Endpoints(Map.of(
                "getProfileById", new Endpoint(ALTENING_SESSION_HOST + "/session/minecraft/profile/{profileId}"),
                "verify", new Endpoint(ALTENING_SESSION_HOST + "/session/minecraft/hasJoined"),
                "join", new Endpoint(ALTENING_SESSION_HOST + "/session/minecraft/join")
        ));
        Endpoints player = new Endpoints(Map.of(
                "updatePresence", new Endpoint(ALTENING_SERVICES_HOST + "/presence"),
                "sendReport", new Endpoint(ALTENING_SERVICES_HOST + "/player/report"),
                "getAttributes", new Endpoint(ALTENING_SERVICES_HOST + "/player/attributes"),
                "getFriends", new Endpoint(ALTENING_SERVICES_HOST + "/friends"),
                "getCertificates", new Endpoint(ALTENING_SERVICES_HOST + "/player/certificates"),
                "updateAttributes", new Endpoint(ALTENING_SERVICES_HOST + "/player/attributes"),
                "updateFriends", new Endpoint(ALTENING_SERVICES_HOST + "/friends"),
                "getBlocklist", new Endpoint(ALTENING_SERVICES_HOST + "/privacy/blocklist")
        ));
        Endpoints profiles = new Endpoints(Map.of(
                "getManyByName", new Endpoint(ALTENING_PROFILES_HOST + "/profiles/minecraft"),
                "getByName", new Endpoint(ALTENING_PROFILES_HOST + "/users/profiles/minecraft/{name}"),
                "getTexture", new Endpoint(null, List.of(
                        "https://textures.minecraft.net/texture/{textureId}",
                        "http://textures.minecraft.net/texture/{textureId}"
                ))
        ));
        Endpoints telemetry = new Endpoints(Map.of(
                "sendEvents", new Endpoint(ALTENING_SERVICES_HOST + "/events")
        ));
        Endpoints signaling = new Endpoints(Map.of());
        return new DiscoveryResponse("thealtening", "minecraft", new Discovery("minecraft", authentication, session, player, profiles, telemetry, signaling));
    }

    private static boolean hasCachedSession() {
        return cachedUuid != null && cachedUsername != null && cachedToken != null;
    }

    private static String extractPrimaryToken(String token) {
        if (token == null) {
            return "";
        }

        String normalized = token.trim();
        if (normalized.contains("|")) {
            normalized = normalized.split("\\|")[0].trim();
        }

        return normalized;
    }

    private static boolean isAlteningToken(String token) {
        return extractPrimaryToken(token).toLowerCase(Locale.ROOT).contains("@alt.com");
    }

    private static String sanitizeToken(String token) {
        String sanitized = extractPrimaryToken(token);
        if (sanitized.isEmpty()) {
            return "";
        }

        if (!sanitized.isEmpty() && !sanitized.contains("@")) {
            sanitized = sanitized + "@alt.com";
        }

        return sanitized;
    }

    private static String encodeQueryParam(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (Exception exception) {
            return value;
        }
    }

    public static String[] getProfileInfo(String token) throws IOException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet("https://api.minecraftservices.com/minecraft/profile");
            request.setHeader("Authorization", "Bearer " + token);
            try (CloseableHttpResponse response = client.execute(request)) {
                String jsonString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                JsonObject jsonObject = new JsonParser().parse(jsonString).getAsJsonObject();
                String ign = jsonObject.get("name").getAsString();
                String uuid = jsonObject.get("id").getAsString();
                return new String[]{ign, uuid};
            }
        }
    }

    private record MicrosoftAuthToken(String accessToken, String refreshToken) {
    }

    private record XstsToken(String token, String uhs) {
    }

    public record SavedMicrosoftAccount(String username, String uuid, boolean temporary, boolean favorite) {
    }

    private static final class StoredMicrosoftAccount {
        @SerializedName("username")
        private String username;
        @SerializedName("uuid")
        private String uuid;
        @SerializedName("refreshToken")
        private String refreshToken;
        @SerializedName("accessToken")
        private String accessToken;
        @SerializedName("addedAtEpochMillis")
        private long addedAtEpochMillis;
        @SerializedName("favorite")
        private boolean favorite;

        private StoredMicrosoftAccount(String username, String uuid, String refreshToken, String accessToken, long addedAtEpochMillis, boolean favorite) {
            this.username = username;
            this.uuid = uuid;
            this.refreshToken = refreshToken;
            this.accessToken = accessToken;
            this.addedAtEpochMillis = addedAtEpochMillis;
            this.favorite = favorite;
        }

        private boolean isAccessTokenAccount() {
            return accessToken != null && !accessToken.isBlank();
        }

        private boolean isExpired() {
            return isAccessTokenAccount() && addedAtEpochMillis > 0L && System.currentTimeMillis() - addedAtEpochMillis >= SAVED_ACCESS_TOKEN_TTL_MS;
        }

        private boolean isUsable() {
            return (refreshToken != null && !refreshToken.isBlank()) || isAccessTokenAccount();
        }
    }
}
