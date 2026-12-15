import javax.swing.*;
import java.awt.*;

public class LegendPanel extends JPanel {
    public LegendPanel() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
        add(box(new Color(0x54,0xC7,0x4F), "Free"));
        add(box(Color.WHITE, "Occupied"));
        add(box(new Color(0xFF,0xD1,0x4D), "Reserved"));
    }
    private JComponent box(Color c, String text) {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(18,18));
        p.setBackground(c);
        p.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        JLabel l = new JLabel(text);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        wrap.add(p); wrap.add(l);
        return wrap;
    }
}
