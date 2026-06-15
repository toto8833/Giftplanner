package com.example.giftplanner;
import java.util.Calendar;
public class CountdownHelper {
    public static long getDaysUntil(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return -999;
        try {
            String[] p = dateStr.split("/");
            if (p.length < 3) return -999;
            Calendar event = Calendar.getInstance();
            event.set(Integer.parseInt(p[2].trim()),
                    Integer.parseInt(p[1].trim()) - 1,
                    Integer.parseInt(p[0].trim()), 0, 0, 0);
            event.set(Calendar.MILLISECOND, 0);
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            long diff = event.getTimeInMillis() - today.getTimeInMillis();
            return diff / (1000L * 60 * 60 * 24);
        } catch (Exception e) {
            return -999;
        }
    }

    public static String getLabel(long days) {
        if (days == -999) return "No date set";
        if (days < 0)     return "Overdue!";
        if (days == 0)    return "Today!";
        if (days == 1)    return "Tomorrow!";
        if (days <= 7)    return days + " days left";
        if (days <= 30)   return (days / 7) + " weeks left";
        return (days / 30) + " months left";
    }

    public static int getBadgeColor(long days) {
        if (days < 0)    return 0xFFB71C1C; // dark red  — overdue
        if (days <= 3)   return 0xFFE53935; // red       — urgent
        if (days <= 7)   return 0xFFF57C00; // orange    — soon
        if (days <= 30)  return 0xFF388E3C; // green     — coming up
        return           0xFF546E7A;        // blue-gray — far away
    }
}
