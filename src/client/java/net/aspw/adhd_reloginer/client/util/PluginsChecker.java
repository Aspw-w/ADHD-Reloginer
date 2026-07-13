package net.aspw.adhd_reloginer.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public final class PluginsChecker {

    private static final Object LOCK = new Object();
    private static final AtomicInteger REQUEST_COUNTER = new AtomicInteger(731000);
    private static final List<String> ANTI_CHEATS = List.of(
            "nocheatplus", "grimac", "aac", "hawk", "intave", "horizon",
            "vulcan", "spartan", "kauri", "anticheatreloaded", "matrix",
            "themis", "negativity", "polar", "wave", "storm", "oxa", "light", "fox", "ghost", "godseye"
    );

    private static boolean checking = false;
    private static int requestBase = 0;
    private static int step = -1;
    private static int waitTicks = 0;
    private static long startedAtMillis = 0L;
    private static long finishedAtMillis = 0L;
    private static int responseCount = 0;
    private static String lastServerMessage = "";
    private static List<String> plugins = List.of();
    private static List<String> antiCheats = List.of();
    private static String status = "Press Check";
    private static String detail = "";

    private PluginsChecker() {
    }

    public static void beginCheck(Minecraft minecraft) {
        synchronized (LOCK) {
            plugins = List.of();
            antiCheats = List.of();
            step = -1;
            waitTicks = 0;
            responseCount = 0;
            lastServerMessage = "";
            startedAtMillis = System.currentTimeMillis();
            finishedAtMillis = 0L;
            detail = "";

            if (!isConnected(minecraft)) {
                checking = false;
                status = "Not connected to a server";
                detail = "Join a multiplayer server before checking.";
                finishedAtMillis = System.currentTimeMillis();
                return;
            }

            checking = true;
            requestBase = REQUEST_COUNTER.addAndGet(16);
            status = "Checking...";
        }

        sendNextProbe(minecraft);
    }

    public static void tick(Minecraft minecraft) {
        synchronized (LOCK) {
            if (!checking) {
                return;
            }

            if (!isConnected(minecraft)) {
                checking = false;
                status = "Disconnected";
                detail = "The server connection closed while checking.";
                finishedAtMillis = System.currentTimeMillis();
                return;
            }

            waitTicks++;
            if (waitTicks < 20) {
                return;
            }
        }

        sendNextProbe(minecraft);
    }

    public static boolean handleCommandSuggestions(ClientboundCommandSuggestionsPacket packet) {
        int packetStep;
        synchronized (LOCK) {
            if (!checking || packet.id() < requestBase || packet.id() > requestBase + 4) {
                return false;
            }
            packetStep = packet.id() - requestBase;
            responseCount++;
        }

        String[] suggests = packet.suggestions().stream()
                .map(ClientboundCommandSuggestionsPacket.Entry::text)
                .toArray(String[]::new);
        if (suggests.length == 0) {
            synchronized (LOCK) {
                detail = probeName(packetStep) + " returned no suggestions.";
            }
            return true;
        }

        List<String> detected = parsePlugins(packetStep, suggests);
        synchronized (LOCK) {
            if (!detected.isEmpty()) {
                plugins = detected;
                antiCheats = detectAntiCheats(detected);
                checking = false;
                finishedAtMillis = System.currentTimeMillis();
                status = "Found " + plugins.size() + " plugins in " + formatElapsed(finishedAtMillis - startedAtMillis);
                detail = antiCheats.isEmpty()
                        ? "No known anti-cheat plugin names matched."
                        : "Anti-cheats: " + String.join(", ", antiCheats);
            } else {
                detail = probeName(packetStep) + " returned " + suggests.length + " suggestions, but no plugin names matched.";
            }
        }
        return true;
    }

    public static boolean handleSystemChat(String content) {
        if (content == null || content.isBlank()) {
            return false;
        }

        synchronized (LOCK) {
            if (!checking) {
                return false;
            }
            lastServerMessage = content;
        }

        String normalized = content.trim();
        if (!normalized.matches("Plugins \\([0-9]+\\): ([a-zA-Z0-9]{1,32})(, [a-zA-Z0-9]{1,32})*")) {
            synchronized (LOCK) {
                detail = "Last server message: " + trimDetail(normalized);
            }
            return false;
        }

        List<String> detected = Arrays.stream(normalized.replaceFirst("Plugins \\([0-9]+\\): ", "").split(", "))
                .collect(Collectors.toList());
        if (detected.isEmpty()) {
            synchronized (LOCK) {
                detail = "Plugin chat response could not be parsed.";
            }
            return false;
        }

        synchronized (LOCK) {
            plugins = detected;
            antiCheats = detectAntiCheats(detected);
            checking = false;
            finishedAtMillis = System.currentTimeMillis();
            status = "Found " + plugins.size() + " plugins in " + formatElapsed(finishedAtMillis - startedAtMillis);
            detail = antiCheats.isEmpty()
                    ? "Detected from plugin chat response."
                    : "Anti-cheats: " + String.join(", ", antiCheats);
        }
        return true;
    }

    public static Snapshot snapshot() {
        synchronized (LOCK) {
            long elapsedMillis = startedAtMillis == 0L
                    ? 0L
                    : (finishedAtMillis == 0L ? System.currentTimeMillis() : finishedAtMillis) - startedAtMillis;
            return new Snapshot(checking, status, detail, elapsedMillis, new ArrayList<>(plugins), new ArrayList<>(antiCheats));
        }
    }

    public static void reset() {
        synchronized (LOCK) {
            checking = false;
            requestBase = 0;
            step = -1;
            waitTicks = 0;
            startedAtMillis = 0L;
            finishedAtMillis = 0L;
            responseCount = 0;
            lastServerMessage = "";
            plugins = List.of();
            antiCheats = List.of();
            status = "Press Check";
            detail = "";
        }
    }

    private static void sendNextProbe(Minecraft minecraft) {
        String command = null;
        int packetId;
        synchronized (LOCK) {
            if (!checking) {
                return;
            }

            step++;
            waitTicks = 0;

            if (step == 0) {
                command = "/version ";
                status = "Checking /version...";
            } else if (step == 1) {
                command = "/bukkit:version ";
                status = "Checking /bukkit:version...";
            } else if (step == 2 || step == 3) {
                status = "Waiting for plugin suggestions...";
                return;
            } else if (step == 4) {
                command = "/";
                status = "Checking command namespaces...";
            } else {
                checking = false;
                finishedAtMillis = System.currentTimeMillis();
                status = "Failed after " + formatElapsed(finishedAtMillis - startedAtMillis);
                detail = responseCount == 0
                        ? "No command suggestion response was received. Last server message: " + trimDetail(lastServerMessage)
                        : "Responses were received, but no plugin-like suggestions were found. Last server message: " + trimDetail(lastServerMessage);
                return;
            }

            packetId = requestBase + step;
        }

        if (!isConnected(minecraft)) {
            synchronized (LOCK) {
                checking = false;
                status = "Disconnected";
                detail = "The server connection closed while checking.";
                finishedAtMillis = System.currentTimeMillis();
            }
            return;
        }

        try {
            minecraft.getConnection().send(new ServerboundCommandSuggestionPacket(packetId, command));
        } catch (Exception e) {
            synchronized (LOCK) {
                checking = false;
                finishedAtMillis = System.currentTimeMillis();
                status = "Failed after " + formatElapsed(finishedAtMillis - startedAtMillis);
                detail = "Could not send " + command.trim() + ": " + e.getClass().getSimpleName();
            }
        }
    }

    private static boolean isConnected(Minecraft minecraft) {
        return minecraft != null && minecraft.player != null && minecraft.level != null && minecraft.getConnection() != null;
    }

    private static List<String> parsePlugins(int packetStep, String[] suggests) {
        if (packetStep == 0 || packetStep == 1) {
            return Arrays.stream(suggests)
                    .filter(s -> s.matches("[a-zA-Z0-9]{1,32}"))
                    .distinct()
                    .collect(Collectors.toList());
        }

        if (packetStep == 4) {
            return Arrays.stream(suggests)
                    .filter(s -> s.matches("[a-z0-9]{1,32}:[a-zA-Z0-9]{1,31}"))
                    .map(s -> s.split(":", 2)[0])
                    .distinct()
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    private static List<String> detectAntiCheats(List<String> detectedPlugins) {
        return detectedPlugins.stream()
                .filter(plugin -> ANTI_CHEATS.contains(plugin.toLowerCase(Locale.ROOT).replace(" ", "")))
                .distinct()
                .collect(Collectors.toList());
    }

    private static String probeName(int packetStep) {
        return switch (packetStep) {
            case 0 -> "/version";
            case 1 -> "/bukkit:version";
            case 4 -> "/";
            default -> "probe " + packetStep;
        };
    }

    private static String formatElapsed(long elapsedMillis) {
        return String.format(Locale.ROOT, "%.2fs", elapsedMillis / 1000.0D);
    }

    private static String trimDetail(String value) {
        if (value == null || value.isBlank()) {
            return "none";
        }
        return value.length() <= 96 ? value : value.substring(0, 93) + "...";
    }

    public record Snapshot(boolean checking, String status, String detail, long elapsedMillis, List<String> plugins, List<String> antiCheats) {
    }
}
