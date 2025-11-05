package ar.pensa.keepawake;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.util.concurrent.TimeUnit;

public class App {

    private static final String VERSION = getAppVersion();
    private final JFrame frame;
    private final JLabel statusLabel;
    private final JLabel elapsedLabel;
    private final JSpinner hoursSpinner;
    private final JSpinner minutesSpinner;
    private final JCheckBox activeWindowCheck;
    private final JSpinner startTimeSpinner;
    private final JSpinner endTimeSpinner;
    private final JButton startStopBtn;
    private final KeepAwakeService service;
    private final Settings settings;
    private TraySupport tray;

    public App() {
        settings = new Settings();
        service = new KeepAwakeService();

        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

        frame = new JFrame("KeepAwake – Pensa " + VERSION);
        frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
        frame.setSize(520, 360);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.setIconImage(TraySupport.generateIconImage());

        // Callback para auto-stop
        service.setOnAutoStop(() -> SwingUtilities.invokeLater(() -> {
            updateStatusLabels();
            if (tray != null) {
                tray.setRunning(false);
                tray.showMessage("Tiempo completado. KeepAwake se ha detenido automáticamente.");
            }
            JOptionPane.showMessageDialog(frame,
                    "Tiempo de actividad completado.\nKeepAwake se ha detenido automáticamente.",
                    "Finalizado", JOptionPane.INFORMATION_MESSAGE);
        }));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 28, 20, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;

        JLabel title = new JLabel("⚙️  Configuración de sesión");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        c.gridwidth = 3;
        panel.add(title, c);
        c.gridwidth = 1;
        c.gridy++;

        panel.add(new JLabel("Duración total:"), c);
        c.gridx = 1;
        hoursSpinner = new JSpinner(new SpinnerNumberModel(settings.getIntervalHours(), 0, 24, 1));
        ((JSpinner.NumberEditor) hoursSpinner.getEditor()).getTextField().setColumns(3);
        panel.add(labeled(hoursSpinner, "horas"), c);
        c.gridx = 2;
        minutesSpinner = new JSpinner(new SpinnerNumberModel(settings.getIntervalMinutes(), 0, 59, 1));
        ((JSpinner.NumberEditor) minutesSpinner.getEditor()).getTextField().setColumns(3);
        panel.add(labeled(minutesSpinner, "minutos"), c);

        c.gridy++;
        c.gridx = 0;
        c.gridwidth = 3;
        panel.add(Box.createVerticalStrut(8), c);
        c.gridwidth = 1;

        c.gridy++;
        activeWindowCheck = new JCheckBox("Usar horario activo (ventana diaria)");
        activeWindowCheck.setSelected(settings.isUseActiveWindow());
        c.gridwidth = 3;
        panel.add(activeWindowCheck, c);
        c.gridwidth = 1;

        c.gridy++;
        panel.add(new JLabel("Inicio:"), c);
        c.gridx = 1;
        c.gridwidth = 2;
        startTimeSpinner = timeSpinner(settings.getActiveStart());
        panel.add(startTimeSpinner, c);
        c.gridwidth = 1;

        c.gridy++;
        c.gridx = 0;
        panel.add(new JLabel("Fin:"), c);
        c.gridx = 1;
        c.gridwidth = 2;
        endTimeSpinner = timeSpinner(settings.getActiveEnd());
        panel.add(endTimeSpinner, c);
        c.gridwidth = 1;

        c.gridy++;
        c.gridx = 0;
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        StatusIndicator indicator = new StatusIndicator(false);
        statusLabel = new JLabel("Estado: detenido");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));
        statusPanel.add(indicator);
        statusPanel.add(statusLabel);
        panel.add(statusPanel, c);

        c.gridx = 1;
        c.gridwidth = 2;
        elapsedLabel = new JLabel("Tiempo activo: 00:00:00");
        elapsedLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        panel.add(elapsedLabel, c);
        c.gridwidth = 1;

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        JButton saveBtn = new JButton("💾 Guardar configuración");
        saveBtn.addActionListener(e -> saveSettings());
        startStopBtn = new JButton("▶ Iniciar");
        startStopBtn.addActionListener(e -> toggleStartStop());
        JButton toTrayBtn = new JButton("🪟 Minimizar a bandeja");
        toTrayBtn.addActionListener(e -> minimizeToTray());
        buttons.add(saveBtn);
        buttons.add(startStopBtn);
        buttons.add(toTrayBtn);

        JLabel footer = new JLabel("KeepAwake " + VERSION + " – PensaInfra", SwingConstants.CENTER);
        footer.setFont(footer.getFont().deriveFont(Font.ITALIC, 11f));
        footer.setForeground(Color.DARK_GRAY);
        footer.setBorder(new EmptyBorder(4, 4, 6, 4));

        frame.add(panel, BorderLayout.CENTER);
        frame.add(buttons, BorderLayout.SOUTH);
        frame.add(footer, BorderLayout.NORTH);

        if (SystemTray.isSupported()) {
            tray = new TraySupport(this::onTrayStart, this::onTrayStop, this::bringToFront, this::exitApp);
        }

        new Timer(1000, e -> updateElapsed()).start();
        updateStatusLabels();

        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowIconified(WindowEvent e) { minimizeToTray(); }
            @Override public void windowClosing(WindowEvent e) { minimizeToTray(); }
        });
    }

    private static JPanel labeled(JComponent comp, String text) {
        JPanel p = new JPanel(new BorderLayout(6, 0));
        p.add(comp, BorderLayout.CENTER);
        JLabel label = new JLabel(text);
        label.setForeground(new Color(60, 60, 60));
        p.add(label, BorderLayout.EAST);
        return p;
    }

    private static JSpinner timeSpinner(LocalTime time) {
        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner sp = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(sp, "HH:mm");
        sp.setEditor(editor);
        TimeWindow.applyLocalTimeToSpinner(sp, time);
        return sp;
    }

    private void minimizeToTray() {
        if (tray != null) {
            frame.setVisible(false);
            tray.showMessage("Sigo ejecutándome en la bandeja 😉");
        } else {
            JOptionPane.showMessageDialog(frame, "Este sistema no soporta bandeja del sistema.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void bringToFront() {
        SwingUtilities.invokeLater(() -> {
            frame.setVisible(true);
            frame.setExtendedState(JFrame.NORMAL);
            frame.toFront();
            frame.requestFocus();
        });
    }

    private void exitApp() { service.stop(); System.exit(0); }
    private void onTrayStart() { if (!service.isRunning()) startFromUI(); }

    private void onTrayStop() {
        if (service.isRunning()) {
            service.stop();
            updateStatusLabels();
            if (tray != null) tray.setRunning(false);
        }
    }

    private void toggleStartStop() {
        if (service.isRunning()) onTrayStop();
        else startFromUI();
    }

    private void startFromUI() {
        saveSettings();
        long durationMs = settings.getIntervalMillis();
        TimeWindow window = new TimeWindow(settings.isUseActiveWindow(),
                settings.getActiveStart(), settings.getActiveEnd());
        try {
            service.start(durationMs, window);
            updateStatusLabels();
            if (tray != null) tray.setRunning(true);
        } catch (AWTException ex) {
            JOptionPane.showMessageDialog(frame,
                    "No se pudo inicializar los eventos del sistema (Robot):\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateElapsed() {
        if (service.isRunning()) {
            long ms = service.getActiveElapsedMillis();
            elapsedLabel.setText("Tiempo activo: " + formatHMS(ms));
            if (tray != null)
                tray.updateTooltip("Activo • " + formatHMS(ms) + " (" + VERSION + ")");
        }
    }

    private void updateStatusLabels() {
        boolean running = service.isRunning();
        statusLabel.setText(running ? "Estado: ejecutándose" : "Estado: detenido");
        startStopBtn.setText(running ? "⏹ Detener" : "▶ Iniciar");
        elapsedLabel.setText("Tiempo activo: " + formatHMS(service.getActiveElapsedMillis()));
        Component parent = statusLabel.getParent();
        if (parent instanceof JPanel) {
            JPanel p = (JPanel) parent;
            for (Component comp : p.getComponents()) {
                if (comp instanceof StatusIndicator) {
                    StatusIndicator ind = (StatusIndicator) comp;
                    ind.setActive(running);
                    ind.repaint();
                }
            }
        }
    }

    private void saveSettings() {
        int hours = (Integer) hoursSpinner.getValue();
        int minutes = (Integer) minutesSpinner.getValue();
        settings.setIntervalHours(hours);
        settings.setIntervalMinutes(minutes);
        settings.setUseActiveWindow(activeWindowCheck.isSelected());
        LocalTime start = TimeWindow.readLocalTimeFromSpinner(startTimeSpinner);
        LocalTime end = TimeWindow.readLocalTimeFromSpinner(endTimeSpinner);
        settings.setActiveStart(start);
        settings.setActiveEnd(end);
        settings.save();
        JOptionPane.showMessageDialog(frame, "Configuración guardada.", "OK",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static String formatHMS(long millis) {
        long s = TimeUnit.MILLISECONDS.toSeconds(millis);
        long h = s / 3600;
        long m = (s % 3600) / 60;
        long ss = s % 60;
        return String.format("%02d:%02d:%02d", h, m, ss);
    }

    private static String getAppVersion() {
        try {
            Package pkg = App.class.getPackage();
            if (pkg != null && pkg.getImplementationVersion() != null) {
                return "v" + pkg.getImplementationVersion();
            }
        } catch (Exception ignored) {}
        return "v?.?";
    }

    public void show() { SwingUtilities.invokeLater(() -> frame.setVisible(true)); }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");
        new App().show();
    }
}
