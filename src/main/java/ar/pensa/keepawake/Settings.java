package ar.pensa.keepawake;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.time.LocalTime;
import java.util.Properties;

class Settings {

    private int intervalHours = 0;
    private int intervalMinutes = 1;
    private boolean useActiveWindow = false;
    private LocalTime activeStart = LocalTime.of(9, 0);
    private LocalTime activeEnd = LocalTime.of(18, 0);

    private final Path dir;
    private final Path file;

    public Settings() {
        dir = Paths.get(System.getProperty("user.home"), ".keepawake");
        file = dir.resolve("config.properties");
        load();
    }

    public void load() {
        if (Files.exists(file)) {
            Properties p = new Properties();
            InputStream in = null;
            try {
                in = Files.newInputStream(file);
                p.load(in);
                intervalHours = Integer.parseInt(p.getProperty("interval.hours", "0"));
                intervalMinutes = Integer.parseInt(p.getProperty("interval.minutes", "1"));
                useActiveWindow = Boolean.parseBoolean(p.getProperty("active.window.enabled", "false"));
                activeStart = LocalTime.parse(p.getProperty("active.window.start", "09:00"));
                activeEnd = LocalTime.parse(p.getProperty("active.window.end", "18:00"));
            } catch (Exception ignored) {
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        }
    }

    public void save() {
        try {
            if (!Files.exists(dir)) Files.createDirectories(dir);
            Properties p = new Properties();
            p.setProperty("interval.hours", String.valueOf(intervalHours));
            p.setProperty("interval.minutes", String.valueOf(intervalMinutes));
            p.setProperty("active.window.enabled", String.valueOf(useActiveWindow));
            p.setProperty("active.window.start", activeStart.toString());
            p.setProperty("active.window.end", activeEnd.toString());

            OutputStream out = null;
            try {
                out = Files.newOutputStream(file, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                p.store(out, "KeepAwake settings");
            } finally {
                if (out != null) {
                    try {
                        out.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    public long getIntervalMillis() {
        long totalMin = (intervalHours * 60L) + intervalMinutes;
        if (totalMin <= 0) totalMin = 1; // mínimo
        return totalMin * 60_000L;
    }

    // Getters/Setters
    public int getIntervalHours() { return intervalHours; }
    public void setIntervalHours(int h) { this.intervalHours = Math.max(0, h); }
    public int getIntervalMinutes() { return intervalMinutes; }
    public void setIntervalMinutes(int m) { this.intervalMinutes = Math.max(0, Math.min(59, m)); }
    public boolean isUseActiveWindow() { return useActiveWindow; }
    public void setUseActiveWindow(boolean v) { this.useActiveWindow = v; }
    public LocalTime getActiveStart() { return activeStart; }
    public void setActiveStart(LocalTime t) { this.activeStart = t; }
    public LocalTime getActiveEnd() { return activeEnd; }
    public void setActiveEnd(LocalTime t) { this.activeEnd = t; }
}
