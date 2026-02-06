package g424.klokov.conwaysgameoflife;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConwayApiClient {
    private static final String TAG = "ConwayApi";
    public static final String BASE_URL = "https://conway-game-api.onrender.com";

    private final String baseUrl;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ConwayApiClient() {
        this(BASE_URL);
    }

    public ConwayApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public void getMaps(Callback<List<GameMap>> callback) {
        executor.execute(() -> {
            try {
                HttpURLConnection conn = request("GET", baseUrl + "/api/maps", null);
                int code = conn.getResponseCode();
                String body = readBody(conn);
                conn.disconnect();
                if (code >= 200 && code < 300) {
                    List<GameMap> list = parseMapList(body);
                    runOnMain(() -> callback.onSuccess(list));
                } else {
                    runOnMain(() -> callback.onError("Ошибка: " + code + " " + body));
                }
            } catch (Exception e) {
                Log.e(TAG, "getMaps", e);
                runOnMain(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public void getMap(int id, Callback<GameMap> callback) {
        executor.execute(() -> {
            try {
                HttpURLConnection conn = request("GET", baseUrl + "/api/maps/" + id, null);
                int code = conn.getResponseCode();
                String body = readBody(conn);
                conn.disconnect();
                if (code >= 200 && code < 300) {
                    GameMap map = parseMap(body);
                    runOnMain(() -> callback.onSuccess(map));
                } else {
                    runOnMain(() -> callback.onError("Ошибка: " + code));
                }
            } catch (Exception e) {
                Log.e(TAG, "getMap", e);
                runOnMain(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public void createMap(String name, int width, int height, String cells, Callback<GameMap> callback) {
        executor.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("name", name != null ? name : "Новая карта");
                json.put("width", width);
                json.put("height", height);
                if (cells != null) json.put("cells", cells);
                HttpURLConnection conn = request("POST", baseUrl + "/api/maps", json.toString());
                int code = conn.getResponseCode();
                String body = readBody(conn);
                conn.disconnect();
                if (code >= 200 && code < 300) {
                    GameMap map = parseMap(body);
                    runOnMain(() -> callback.onSuccess(map));
                } else {
                    runOnMain(() -> callback.onError("Ошибка: " + code + " " + body));
                }
            } catch (Exception e) {
                Log.e(TAG, "createMap", e);
                runOnMain(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public void updateMap(int id, String name, Integer width, Integer height, String cells, Callback<GameMap> callback) {
        executor.execute(() -> {
            try {
                JSONObject json = new JSONObject();
                if (name != null) json.put("name", name);
                if (width != null) json.put("width", width);
                if (height != null) json.put("height", height);
                if (cells != null) json.put("cells", cells);
                HttpURLConnection conn = request("PUT", baseUrl + "/api/maps/" + id, json.toString());
                int code = conn.getResponseCode();
                String body = readBody(conn);
                conn.disconnect();
                if (code >= 200 && code < 300) {
                    GameMap map = parseMap(body);
                    runOnMain(() -> callback.onSuccess(map));
                } else {
                    runOnMain(() -> callback.onError("Ошибка: " + code));
                }
            } catch (Exception e) {
                Log.e(TAG, "updateMap", e);
                runOnMain(() -> callback.onError(e.getMessage()));
            }
        });
    }

    public void deleteMap(int id, Callback<Void> callback) {
        executor.execute(() -> {
            try {
                HttpURLConnection conn = request("DELETE", baseUrl + "/api/maps/" + id, null);
                int code = conn.getResponseCode();
                conn.disconnect();
                if (code == 204 || (code >= 200 && code < 300)) {
                    runOnMain(() -> callback.onSuccess(null));
                } else {
                    runOnMain(() -> callback.onError("Ошибка: " + code));
                }
            } catch (Exception e) {
                Log.e(TAG, "deleteMap", e);
                runOnMain(() -> callback.onError(e.getMessage()));
            }
        });
    }

    private HttpURLConnection request(String method, String urlString, String body) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Accept", "application/json");
        if (body != null && !body.isEmpty()) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
        }
        return conn;
    }

    private String readBody(HttpURLConnection conn) throws Exception {
        BufferedReader r = new BufferedReader(
                new InputStreamReader(conn.getErrorStream() != null ? conn.getErrorStream() : conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = r.readLine()) != null) sb.append(line);
        return sb.toString();
    }

    private List<GameMap> parseMapList(String body) throws Exception {
        List<GameMap> list = new ArrayList<>();
        JSONObject root = new JSONObject(body);
        JSONArray arr = root.optJSONArray("maps");
        if (arr == null) return list;
        for (int i = 0; i < arr.length(); i++) {
            GameMap m = parseMap(arr.getJSONObject(i));
            list.add(m);
        }
        return list;
    }

    private GameMap parseMap(String body) throws Exception {
        return parseMap(new JSONObject(body));
    }

    private GameMap parseMap(JSONObject o) throws Exception {
        GameMap m = new GameMap();
        m.setId(o.optInt("id", 0));
        m.setName(o.optString("name", ""));
        m.setWidth(o.optInt("width", 1));
        m.setHeight(o.optInt("height", 1));
        m.setCells(o.optString("cells", ""));
        m.setCreated_at(o.optLong("created_at", 0));
        m.setUpdated_at(o.optLong("updated_at", 0));
        return m;
    }

    private void runOnMain(Runnable r) {
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        main.post(r);
    }

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}
