import javax.swing.*;
import java.awt.*;

public class StatusBarPanel extends JPanel {
    private final JLabel label = new JLabel("Ready");

    public StatusBarPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        add(label, BorderLayout.WEST);
    }

    public void setMessage(String msg) {
        label.setText(msg);
    }
}
