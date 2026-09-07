package rtx.kimiko.api.events.funtime;

import com.google.gson.JsonObject;
import rtx.kimiko.utils.storage.RepositoryStorage;

public final class FunTimeToken {
    private static final String KEY = "funtime_token";
    private static volatile String token;

    private FunTimeToken() {
    }

    public static String get() {
        String t = token;
        if (t == null) {
            synchronized (FunTimeToken.class) {
                t = token;
                if (t == null) {
                    t = load();
                    token = t;
                }
            }
        }
        return t;
    }

    public static void set(String value) {
        String v = value == null ? "" : value.trim();
        synchronized (FunTimeToken.class) {
            token = v;
        }
        try {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("token", v);
            RepositoryStorage.write(KEY, jsonObject);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static String load() {
        try {
            JsonObject jsonObject = RepositoryStorage.readObject(KEY);
            if (jsonObject != null && jsonObject.has("token") && jsonObject.get("token").isJsonPrimitive()) {
                return jsonObject.get("token").getAsString().trim();
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return "";
    }
}
