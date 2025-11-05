package ar.pensa.keepawake;

import java.awt.*;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Servicio que mantiene activo el sistema moviendo el mouse
 * periódicamente durante una duración determinada.
 */
class KeepAwakeService {

    private ScheduledThreadPoolExecutor exec;
    private Robot robot;
    private volatile boolean running = false;
    private volatile long startTimeMs = 0L;
    private volatile long durationMs = 0L; // duración total deseada
    private final long tickMs = 30_000L; // movimiento cada 30 s
    private int dx = 1;

    private TimeWindow window;
    private Runnable onAutoStop; // callback cuando se detiene automáticamente

    public void setOnAutoStop(Runnable callback) {
        this.onAutoStop = callback;
    }

    public synchronized void start(long durationMs, TimeWindow window) throws AWTException {
        stop();
        this.window = window;
        this.durationMs = durationMs;
        this.robot = new Robot();
        this.robot.setAutoDelay(0);

        exec = new ScheduledThreadPoolExecutor(1, r -> {
            Thread t = new Thread(r, "KeepAwake-Timer");
            t.setDaemon(true);
            return t;
        });

        running = true;
        startTimeMs = System.currentTimeMillis();

        // Ejecutar tick inmediato y luego cada 30 segundos
        exec.scheduleAtFixedRate(this::tick, 0, tickMs, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        if (!running) return;

        // Verificar duración total
        long elapsed = System.currentTimeMillis() - startTimeMs;
        if (elapsed >= durationMs) {
            stop();
            if (onAutoStop != null) onAutoStop.run();
            return;
        }

        // Solo moverse si estamos dentro de la ventana activa
        boolean shouldAct = (window == null) || window.isWithinWindowNow();
        if (!shouldAct) return;

        try {
            PointerInfo pi = MouseInfo.getPointerInfo();
            if (pi != null) {
                Point p = pi.getLocation();
                int x = p.x;
                int y = p.y;

                // Movimiento visible (5 px)
                int nx = x + dx * 5;
                Rectangle screen = getScreenBoundsAt(x, y);
                if (screen != null) {
                    int minX = (int) screen.getMinX();
                    int maxX = (int) screen.getMaxX() - 1;
                    if (nx < minX) nx = x + 5;
                    if (nx > maxX) nx = x - 5;
                }

                robot.mouseMove(nx, y);
                try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                robot.mouseMove(x, y);

                dx = -dx;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Rectangle getScreenBoundsAt(int x, int y) {
        GraphicsDevice[] gds = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        for (GraphicsDevice gd : gds) {
            Rectangle b = gd.getDefaultConfiguration().getBounds();
            if (b.contains(x, y)) return b;
        }
        return null;
    }

    public synchronized void stop() {
        running = false;
        if (exec != null) {
            exec.shutdownNow();
            exec = null;
        }
        robot = null;
    }

    public boolean isRunning() {
        return running;
    }

    public long getActiveElapsedMillis() {
        if (!running) return 0;
        return System.currentTimeMillis() - startTimeMs;
    }

    public long getDurationMillis() {
        return durationMs;
    }
}
