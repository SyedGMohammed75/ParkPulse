import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class AppEvents {
    private static final List<Runnable> listeners = new ArrayList<>();

    public static synchronized void addListener(Runnable r) {
        if (r != null && !listeners.contains(r)) listeners.add(r);
    }
    public static synchronized void removeListener(Runnable r) {
        listeners.remove(r);
    }
    public static void fireDataChanged() {
        List<Runnable> copy;
        synchronized (AppEvents.class) {
            if (listeners.isEmpty()) return;
            copy = new ArrayList<>(listeners);
        }
        for (Runnable r : copy) SwingUtilities.invokeLater(r);
    }
}
