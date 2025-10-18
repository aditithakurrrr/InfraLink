package smartcity;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class Env {
    private static volatile boolean loaded = false;
    private static final Map<String, String> values = new HashMap<>();

    private Env() {}

    public static synchronized void loadIfNeeded() {
        if (loaded) return;
        File file = new File(".env");
        if (!file.exists()) { loaded = true; return; }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                int eq = trimmed.indexOf('=');
                if (eq <= 0) continue;
                String key = trimmed.substring(0, eq).trim();
                String val = trimmed.substring(eq + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    val = val.substring(1, val.length() - 1);
                }
                values.put(key, val);
            }
        } catch (Exception ignored) {
        } finally {
            loaded = true;
        }
    }

    public static String get(String key, String def) {
        loadIfNeeded();
        String env = System.getenv(key);
        if (env != null && !env.isEmpty()) return env;
        String v = values.get(key);
        return (v != null && !v.isEmpty()) ? v : def;
    }
}


