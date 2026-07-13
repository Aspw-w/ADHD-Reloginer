package net.aspw.adhd_reloginer.client.util;

import io.netty.handler.proxy.Socks5ProxyHandler;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public final class ProxyManager {

    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 10000;
    private static final String BUTTON_CONNECT_TEXT = "Connect Proxy";
    private static final String BUTTON_CONNECTING_TEXT = "Connecting Proxy";
    private static final String BUTTON_DISCONNECT_TEXT = "Disconnect Proxy";

    private static final Object STATE_LOCK = new Object();
    private static final Object VALIDATION_LOCK = new Object();

    private static volatile ProxyConnection activeConnection;
    private static volatile boolean connecting;
    private static volatile String lastError;

    private ProxyManager() {
    }

    public static boolean isProxyActive() {
        return activeConnection != null;
    }

    public static boolean isConnecting() {
        return connecting;
    }

    public static String getButtonText() {
        if (connecting) {
            return BUTTON_CONNECTING_TEXT;
        }
        return activeConnection == null ? BUTTON_CONNECT_TEXT : BUTTON_DISCONNECT_TEXT;
    }

    public static String decorateWindowTitle(String originalTitle) {
        StringBuilder titleBuilder = new StringBuilder(originalTitle);

        Minecraft client = Minecraft.getInstance();
        String username = client.getUser().getName();
        if (!username.isBlank()) {
            titleBuilder.append(" | Account ").append(username);
        }

        ProxyConnection connection = activeConnection;
        if (connection != null) {
            titleBuilder.append(" | Proxy Connected");
        }

        return titleBuilder.toString();
    }

    public static ProxyConnection getActiveConnection() {
        return activeConnection;
    }

    public static boolean disconnectProxy() {
        synchronized (STATE_LOCK) {
            if (connecting || activeConnection == null) {
                return false;
            }
            activeConnection = null;
            lastError = null;
        }
        refreshWindowTitle();
        return true;
    }

    public static boolean beginProxyConnect(String proxySpec, Consumer<ConnectResult> callback) {
        synchronized (STATE_LOCK) {
            if (connecting || activeConnection != null) {
                return false;
            }
            connecting = true;
            lastError = null;
        }

        Thread thread = new Thread(() -> {
            ConnectResult result;
            try {
                ProxyConnection parsedConnection = parseProxyConnection(proxySpec);
                ProxyConnection connection = validateProxyConnection(parsedConnection);
                synchronized (STATE_LOCK) {
                    activeConnection = connection;
                    lastError = null;
                }
                result = ConnectResult.success(connection);
            } catch (Exception exception) {
                String errorMessage = buildErrorMessage(exception);
                synchronized (STATE_LOCK) {
                    activeConnection = null;
                    lastError = errorMessage;
                }
                result = ConnectResult.failure(errorMessage);
                exception.printStackTrace();
            } finally {
                synchronized (STATE_LOCK) {
                    connecting = false;
                }
                refreshWindowTitle();
            }

            if (callback != null) {
                callback.accept(result);
            }
        }, "proxy-connect");
        thread.setDaemon(true);
        thread.start();
        return true;
    }

    private static ProxyConnection parseProxyConnection(String proxySpec) throws IOException {
        if (proxySpec == null || proxySpec.trim().isEmpty()) {
            throw new IOException("proxy is empty");
        }

        String[] parts = proxySpec.trim().split(":", 4);
        if (parts.length != 4
                || parts[0].isBlank()
                || parts[1].isBlank()
                || parts[2].isBlank()
                || parts[3].isBlank()) {
            throw new IOException("proxy must be host:port:username:password");
        }

        int port;
        try {
            port = Integer.parseInt(parts[1]);
        } catch (NumberFormatException exception) {
            throw new IOException("proxy port is invalid", exception);
        }

        if (port < 1 || port > 65535) {
            throw new IOException("proxy port is out of range");
        }

        return new ProxyConnection(parts[0], port, parts[2], parts[3]);
    }

    private static ProxyConnection validateProxyConnection(ProxyConnection connection) throws Exception {
        synchronized (VALIDATION_LOCK) {
            try (Socket socket = new Socket()) {
                socket.connect(connection.address(), CONNECT_TIMEOUT_MS);
                socket.setSoTimeout(READ_TIMEOUT_MS);

                InputStream inputStream = socket.getInputStream();
                java.io.OutputStream outputStream = socket.getOutputStream();

                performSocksGreeting(inputStream, outputStream);
                performSocksAuthentication(inputStream, outputStream, connection);
                return connection;
            }
        }
    }

    private static void performSocksGreeting(InputStream inputStream, java.io.OutputStream outputStream) throws IOException {
        outputStream.write(new byte[]{0x05, 0x01, 0x02});
        outputStream.flush();

        byte[] response = readFully(inputStream, 2);
        if (response[0] != 0x05 || response[1] != 0x02) {
            throw new IOException("proxy did not accept username/password auth");
        }
    }

    private static void performSocksAuthentication(InputStream inputStream, java.io.OutputStream outputStream, ProxyConnection connection) throws IOException {
        byte[] usernameBytes = connection.username().getBytes(StandardCharsets.UTF_8);
        byte[] passwordBytes = connection.password().getBytes(StandardCharsets.UTF_8);
        if (usernameBytes.length > 255 || passwordBytes.length > 255) {
            throw new IOException("proxy credentials are too long");
        }

        ByteArrayOutputStream authRequest = new ByteArrayOutputStream();
        authRequest.write(0x01);
        authRequest.write(usernameBytes.length);
        authRequest.write(usernameBytes);
        authRequest.write(passwordBytes.length);
        authRequest.write(passwordBytes);

        outputStream.write(authRequest.toByteArray());
        outputStream.flush();

        byte[] response = readFully(inputStream, 2);
        if (response[0] != 0x01 || response[1] != 0x00) {
            throw new IOException("proxy authentication failed");
        }
    }

    private static byte[] readFully(InputStream inputStream, int length) throws IOException {
        byte[] buffer = new byte[length];
        int offset = 0;
        while (offset < length) {
            int read = inputStream.read(buffer, offset, length - offset);
            if (read < 0) {
                throw new IOException("unexpected end of stream");
            }
            offset += read;
        }
        return buffer;
    }

    private static String buildErrorMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }
        return message;
    }

    private static void refreshWindowTitle() {
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            client.execute(client::updateTitle);
        }
    }

    public record ProxyConnection(String host, int port, String username, String password) {
        public InetSocketAddress address() {
            return new InetSocketAddress(host, port);
        }

        public Socks5ProxyHandler createHandler() {
            Socks5ProxyHandler handler = new Socks5ProxyHandler(address(), username, password);
            handler.setConnectTimeoutMillis(CONNECT_TIMEOUT_MS);
            return handler;
        }
    }

    public record ConnectResult(boolean success, ProxyConnection connection, String errorMessage) {
        public static ConnectResult success(ProxyConnection connection) {
            return new ConnectResult(true, connection, null);
        }

        public static ConnectResult failure(String errorMessage) {
            return new ConnectResult(false, null, errorMessage);
        }
    }
}
