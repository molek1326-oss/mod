package pl.fioletvisuals;

import com.google.gson.JsonParser;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Reads the track from Windows media controls; fetches synced lyrics from lrclib.net. */
public class Spotify {
    volatile String artist = "", title = "";
    private volatile double position;
    private volatile long updated;
    private volatile boolean playing;
    private volatile TreeMap<Double, String> lines = new TreeMap<>();
    private volatile String status = "";
    private Process process;
    private final HttpClient http = HttpClient.newHttpClient();

    void start() {
        if (!System.getProperty("os.name").startsWith("Windows")) return;
        try (InputStream in = getClass().getResourceAsStream("/spotify.ps1")) {
            Path script = Files.createTempFile("fioletvisuals", ".ps1");
            Files.copy(in, script, StandardCopyOption.REPLACE_EXISTING);
            process = new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass",
                "-File", script.toString(), String.valueOf(ProcessHandle.current().pid()))
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            Thread t = new Thread(this::read, "fiolet-spotify");
            t.setDaemon(true);
            t.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void stop() { if (process != null) process.destroy(); }

    private void read() {
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] p = line.split("\t", -1);
                if (p.length < 4) continue;
                boolean changed = !p[0].equals(artist) || !p[1].equals(title);
                artist = p[0];
                title = p[1];
                position = Double.parseDouble(p[2].replace(',', '.'));
                playing = p[3].equals("1");
                updated = System.currentTimeMillis();
                if (changed && !title.isEmpty()) fetch(artist, title);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void fetch(String a, String t) {
        lines = new TreeMap<>();
        status = "Szukam tekstu...";
        String url = "https://lrclib.net/api/get?artist_name=" + URLEncoder.encode(a, StandardCharsets.UTF_8)
            + "&track_name=" + URLEncoder.encode(t, StandardCharsets.UTF_8);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "FioletVisuals/1.0").build();
        http.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
            if (!a.equals(artist) || !t.equals(title)) return;
            TreeMap<Double, String> map = new TreeMap<>();
            try {
                String lrc = JsonParser.parseString(res.body()).getAsJsonObject().get("syncedLyrics").getAsString();
                Pattern pat = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)](.*)");
                for (String l : lrc.split("\n")) {
                    Matcher m = pat.matcher(l);
                    if (m.find()) map.put(Integer.parseInt(m.group(1)) * 60 + Double.parseDouble(m.group(2)), m.group(3).trim());
                }
            } catch (Exception ignored) {}
            lines = map;
            status = map.isEmpty() ? "Brak tekstu dla tej piosenki" : "";
        }).exceptionally(e -> { status = "Błąd pobierania tekstu"; return null; });
    }

    String currentLine() {
        if (!status.isEmpty()) return status;
        double now = position + (playing ? (System.currentTimeMillis() - updated) / 1000.0 : 0);
        var entry = lines.floorEntry(now);
        return entry == null ? "..." : entry.getValue();
    }
}
