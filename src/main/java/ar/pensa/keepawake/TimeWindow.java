package ar.pensa.keepawake;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

class TimeWindow {

    private final boolean enabled;
    private final LocalTime start;
    private final LocalTime end;

    public TimeWindow(boolean enabled, LocalTime start, LocalTime end) {
        this.enabled = enabled;
        this.start = start;
        this.end = end;
    }

    boolean isWithinWindowNow() {
        if (!enabled) return true;
        LocalTime now = LocalTime.now();
        if (start.equals(end)) return true; // 24h
        if (start.isBefore(end)) {
            // ventana dentro del mismo día
            return !now.isBefore(start) && now.isBefore(end);
        } else {
            // ventana que cruza medianoche (ej.: 22:00 → 06:00)
            return !now.isBefore(start) || now.isBefore(end);
        }
    }

    // Utilidades para spinners HH:mm con Date
    static void applyLocalTimeToSpinner(JSpinner spinner, LocalTime t) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, t.getHour());
        cal.set(Calendar.MINUTE, t.getMinute());
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        spinner.setValue(cal.getTime());
    }

    static LocalTime readLocalTimeFromSpinner(JSpinner spinner) {
        Date d = (Date) spinner.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setTime(d);
        return LocalTime.of(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));
    }
}
