package ar.pensa.keepawake;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

class TraySupport {

    private final SystemTray tray;
    private final TrayIcon icon;
    private final Runnable onStart, onStop, onShow, onExit;

    TraySupport(Runnable onStart, Runnable onStop, Runnable onShow, Runnable onExit) {
        this.onStart = onStart;
        this.onStop = onStop;
        this.onShow = onShow;
        this.onExit = onExit;

        if (!SystemTray.isSupported())
            throw new IllegalStateException("SystemTray no soportado");

        PopupMenu menu = new PopupMenu();

        MenuItem miShow = new MenuItem("Mostrar ventana");
        miShow.addActionListener(e -> onShow.run());
        menu.add(miShow);
        menu.addSeparator();

        MenuItem miStart = new MenuItem("Iniciar");
        miStart.setName("start");
        miStart.addActionListener(e -> onStart.run());
        menu.add(miStart);

        MenuItem miStop = new MenuItem("Detener");
        miStop.setName("stop");
        miStop.addActionListener(e -> onStop.run());
        miStop.setEnabled(false);
        menu.add(miStop);

        menu.addSeparator();
        MenuItem miExit = new MenuItem("Salir de KeepAwake");
        miExit.addActionListener(e -> onExit.run());
        menu.add(miExit);

        icon = new TrayIcon(generateIconImage(), "KeepAwake – Pensa v1.0.0", menu);
        icon.setImageAutoSize(true);
        icon.addActionListener(e -> onShow.run());

        tray = SystemTray.getSystemTray();
        try {
            tray.add(icon);
        } catch (AWTException e) {
            throw new RuntimeException("No se pudo agregar al SystemTray", e);
        }
    }

    void setRunning(boolean running) {
        PopupMenu popup = icon.getPopupMenu();
        for (int i = 0; i < popup.getItemCount(); i++) {
            MenuItem mi = popup.getItem(i);
            if (mi != null && mi.getName() != null) {
                if ("start".equals(mi.getName())) mi.setEnabled(!running);
                if ("stop".equals(mi.getName())) mi.setEnabled(running);
            }
        }
        updateTooltip(running ? "Activo" : "Detenido");
    }

    void updateTooltip(String text) {
        icon.setToolTip("KeepAwake – " + text + " (v1.0.0)");
    }

    void showMessage(String text) {
        icon.displayMessage("KeepAwake", text, TrayIcon.MessageType.INFO);
    }

    static Image generateIconImage() {
        int s = 16 * (int) Toolkit.getDefaultToolkit().getScreenResolution() / 96;
        s = Math.max(16, Math.min(32, s));
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(33, 150, 243));
        g.fillOval(0, 0, s - 1, s - 1);
        g.setColor(Color.WHITE);
        g.fillOval(s / 4, s / 4, s / 2, s / 2);
        g.dispose();
        return img;
    }
}
