package rtx.kimiko.api.events.funtime;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class FunTimeApi {
    public static final FunTimeApi INSTANCE = new FunTimeApi();
    private static final String BASE_URL = "https://api.funtime.su/method";
    private static final int EVENT_BATCH = 30;
    private static final Map<String, String> EVENT_NAMES = Map.ofEntries(
        Map.entry("airdrop", "\u0410\u0438\u0440\u0434\u0440\u043e\u043f"),
        Map.entry("hellm", "\u0427\u0435\u0440\u0435\u043f"),
        Map.entry("altar", "\u0410\u043b\u0442\u0430\u0440\u044c"),
        Map.entry("altarundead", "\u0410\u043b\u0442\u0430\u0440\u044c \u041c\u0451\u0440\u0442\u0432\u044b\u0445"),
        Map.entry("beacon", "\u041c\u0430\u044f\u043a"),
        Map.entry("myst_beacon", "\u041c\u0438\u0441\u0442\u0438\u0447\u0435\u0441\u043a\u0438\u0439 \u041c\u0430\u044f\u043a"),
        Map.entry("vulkan", "\u0412\u0443\u043b\u043a\u0430\u043d"),
        Map.entry("meteor_rain", "\u041c\u0435\u0442\u0435\u043e\u0440\u0438\u0442\u043d\u044b\u0439 \u0434\u043e\u0436\u0434\u044c"),
        Map.entry("express", "\u041f\u043e\u0441\u044b\u043b\u043a\u0430"),
        Map.entry("santa", "\u0421\u0430\u043d\u0442\u0430"),
        Map.entry("deathchest", "\u041a\u043e\u043d\u0442\u0435\u0439\u043d\u0435\u0440"),
        Map.entry("geyser", "\u0413\u0435\u0439\u0437\u0435\u0440")
    );
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).build();
    private volatile String token = FunTimeToken.get();

    private FunTimeApi() {
    }

    public String getToken() {
        return this.token;
    }

    public void setToken(String string) {
        String value = string == null ? "" : string.trim();
        this.token = value;
        FunTimeToken.set(value);
    }

    private String requireToken() throws FunTimeApiException {
        String current = this.token;
        if (current == null || current.isBlank()) {
            throw new FunTimeApiException(401, "no_token", "\u0412\u0432\u0435\u0434\u0438\u0442\u0435 API \u0442\u043e\u043a\u0435\u043d");
        }
        return current;
    }

    private JsonObject get(String url, String token) throws FunTimeApiException {
        HttpResponse<String> httpResponse;
        HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10L)).header("Accept", "application/json").header("Authorization-Token", token).GET().build();
        try {
            httpResponse = this.http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new FunTimeApiException(-1, "interrupted", "\u0417\u0430\u043f\u0440\u043e\u0441 \u043f\u0440\u0435\u0440\u0432\u0430\u043d");
        }
        catch (IOException iOException) {
            throw new FunTimeApiException(-1, "network", "\u0421\u0435\u0442\u044c \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u0430: " + iOException.getClass().getSimpleName());
        }
        if (httpResponse.statusCode() == 401 || httpResponse.statusCode() == 403) {
            throw new FunTimeApiException(httpResponse.statusCode(), "unauthorized", "\u041d\u0435\u0432\u0435\u0440\u043d\u044b\u0439 API \u0442\u043e\u043a\u0435\u043d");
        }
        if (httpResponse.statusCode() == 429) {
            throw new FunTimeApiException(429, "rate", "\u0421\u043b\u0438\u0448\u043a\u043e\u043c \u043c\u043d\u043e\u0433\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u043e\u0432");
        }
        if (httpResponse.statusCode() != 200) {
            throw new FunTimeApiException(httpResponse.statusCode(), "http", "HTTP " + httpResponse.statusCode());
        }
        try {
            String body = httpResponse.body() == null ? "" : httpResponse.body();
            JsonElement jsonElement = JsonParser.parseString(body);
            return jsonElement.isJsonObject() ? jsonElement.getAsJsonObject() : new JsonObject();
        }
        catch (RuntimeException runtimeException) {
            throw new FunTimeApiException(-1, "parse", "\u041e\u0448\u0438\u0431\u043a\u0430 \u0440\u0430\u0437\u0431\u043e\u0440\u0430 \u043e\u0442\u0432\u0435\u0442\u0430");
        }
    }

    private static String string(JsonObject jsonObject, String string, String string2) {
        if (jsonObject == null) {
            return string2;
        }
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement == null || !jsonElement.isJsonPrimitive()) {
            return string2;
        }
        String string3 = jsonElement.getAsString().trim();
        return string3.isEmpty() ? string2 : string3;
    }

    private static long number(JsonObject jsonObject, String string) {
        try {
            JsonElement jsonElement = jsonObject == null ? null : jsonObject.get(string);
            if (jsonElement != null && jsonElement.isJsonPrimitive()) {
                return jsonElement.getAsLong();
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return 0L;
    }

    public List<String> servers() throws FunTimeApiException {
        String current = this.requireToken();
        JsonObject jsonObject = this.get(BASE_URL + "/servers-info", current);
        ArrayList<String> arrayList = new ArrayList<String>();
        JsonElement response = jsonObject.get("response");
        if (response == null || !response.isJsonArray()) {
            return arrayList;
        }
        for (JsonElement jsonElement : response.getAsJsonArray()) {
            if (!jsonElement.isJsonPrimitive()) continue;
            arrayList.add(jsonElement.getAsString());
        }
        return arrayList;
    }

    public List<FunTimeEvent> events() throws FunTimeApiException {
        String current = this.requireToken();
        List<String> servers = this.servers();
        ArrayList<FunTimeEvent> arrayList = new ArrayList<FunTimeEvent>();
        for (int i = 0; i < servers.size(); i += EVENT_BATCH) {
            List<String> batch = servers.subList(i, Math.min(i + EVENT_BATCH, servers.size()));
            JsonObject jsonObject = this.get(BASE_URL + "/events-info?event-type=all&server-type=" + String.join(",", batch), current);
            JsonElement response = jsonObject.get("response");
            if (response == null || !response.isJsonArray()) continue;
            for (JsonElement item : response.getAsJsonArray()) {
                if (!item.isJsonObject()) continue;
                JsonObject serverObject = item.getAsJsonObject();
                String server = FunTimeApi.string(serverObject, "server", "");
                JsonElement events = serverObject.get("events");
                if (events == null || !events.isJsonArray()) continue;
                for (JsonElement eventElement : events.getAsJsonArray()) {
                    if (!eventElement.isJsonObject()) continue;
                    JsonObject eventObject = eventElement.getAsJsonObject();
                    String eventType = FunTimeApi.string(eventObject, "event-type", "");
                    String id = FunTimeApi.string(eventObject, "id", "");
                    if ("system".equals(eventType) && id.isEmpty()) continue;
                    String actual = id.isEmpty() ? eventType : id;
                    if (actual.isEmpty()) continue;
                    String phase = FunTimeApi.string(eventObject, "phase", "");
                    if ("CLOSED".equalsIgnoreCase(phase)) continue;
                    long timeLeft = Math.max(0L, FunTimeApi.number(eventObject, "time-seconds-left"));
                    int anarchy = FunTimeApi.anarchyOf(server);
                    arrayList.add(new FunTimeEvent(FunTimeApi.displayName(actual), anarchy, (int)Math.min(timeLeft, Integer.MAX_VALUE), actual, "", phase));
                }
            }
        }
        return arrayList;
    }

    public List<FunTimeMine> mines() throws FunTimeApiException {
        String current = this.requireToken();
        JsonObject jsonObject = this.get(BASE_URL + "/mines-info?server-types=all", current);
        ArrayList<FunTimeMine> arrayList = new ArrayList<FunTimeMine>();
        JsonElement servers = jsonObject.get("servers");
        if (servers == null || !servers.isJsonObject()) {
            return arrayList;
        }
        long now = System.currentTimeMillis();
        for (Map.Entry<String, JsonElement> entry : servers.getAsJsonObject().entrySet()) {
            if (!entry.getValue().isJsonArray()) continue;
            for (JsonElement mineElement : entry.getValue().getAsJsonArray()) {
                if (!mineElement.isJsonObject()) continue;
                JsonObject mineObject = mineElement.getAsJsonObject();
                long reset = Math.max(0L, FunTimeApi.number(mineObject, "reset-seconds-left"));
                arrayList.add(new FunTimeMine(entry.getKey(), FunTimeApi.string(mineObject, "server-ru-name", ""), FunTimeApi.string(mineObject, "mine-name", ""), FunTimeApi.string(mineObject, "mine-rarity", ""), FunTimeApi.string(mineObject, "next-mine-rarity", ""), reset > 0L ? now + reset * 1000L : 0L));
            }
        }
        return arrayList;
    }

    public static String displayName(String eventId) {
        if (eventId == null || eventId.isBlank()) {
            return "\u0421\u043e\u0431\u044b\u0442\u0438\u0435";
        }
        String known = EVENT_NAMES.get(eventId.toLowerCase(Locale.ROOT));
        if (known != null) {
            return known;
        }
        String[] parts = eventId.split("[_\\-\\s]+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.length() == 0 ? "\u0421\u043e\u0431\u044b\u0442\u0438\u0435" : builder.toString();
    }

    private static int anarchyOf(String string) {
        if (string == null) {
            return 0;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c < '0' || c > '9') continue;
            stringBuilder.append(c);
        }
        try {
            return stringBuilder.isEmpty() ? 0 : Integer.parseInt(stringBuilder.toString());
        }
        catch (NumberFormatException numberFormatException) {
            return 0;
        }
    }
}
