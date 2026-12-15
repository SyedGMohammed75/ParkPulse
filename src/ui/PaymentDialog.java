import javax.swing.*;
import java.awt.*;

public class PaymentDialog extends JDialog {
    private String paymentChoice = "PAY_LATER";
    private JTextField amountField;
    private JComboBox<String> paymentMethodCombo;
    
    public PaymentDialog(Frame parent, String slotName, double amount) {
        super(parent, "Payment for " + slotName, true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initComponents(amount);
    }
    
    private void initComponents(double amount) {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        JLabel headerLabel = new JLabel("Payment Required", SwingConstants.CENTER);
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        headerPanel.add(headerLabel);
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Amount display
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel amountLabel = new JLabel("Amount to Pay:");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(amountLabel, gbc);
        
        gbc.gridy = 1;
        amountField = new JTextField(String.format("$%.2f", amount), 15);
        amountField.setFont(new Font("Arial", Font.BOLD, 16));
        amountField.setEditable(false);
        amountField.setHorizontalAlignment(SwingConstants.CENTER);
        amountField.setBackground(new Color(240, 240, 240));
        mainPanel.add(amountField, gbc);
        
        // Payment method
        gbc.gridy = 2; gbc.gridwidth = 1;
        JLabel methodLabel = new JLabel("Payment Method:");
        methodLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(methodLabel, gbc);
        
        gbc.gridx = 1;
        paymentMethodCombo = new JComboBox<>(new String[]{"Credit Card", "Debit Card", "Digital Wallet", "Cash"});
        paymentMethodCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(paymentMethodCombo, gbc);
        
        // Payment status info
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><center>You can pay now or choose to pay later when exiting.<br>Payment later will be added to your total bill.</center></html>");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        infoLabel.setForeground(new Color(100, 100, 100));
        mainPanel.add(infoLabel, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton payNowButton = new JButton("Pay Now");
        payNowButton.setBackground(new Color(34, 139, 34));
        payNowButton.setForeground(Color.WHITE);
        payNowButton.setFont(new Font("Arial", Font.BOLD, 12));
        payNowButton.setPreferredSize(new Dimension(100, 35));
        payNowButton.addActionListener(e -> {
            paymentChoice = "PAID";
            dispose();
        });
        
        JButton payLaterButton = new JButton("Pay Later");
        payLaterButton.setBackground(new Color(255, 140, 0));
        payLaterButton.setForeground(Color.WHITE);
        payLaterButton.setFont(new Font("Arial", Font.BOLD, 12));
        payLaterButton.setPreferredSize(new Dimension(100, 35));
        payLaterButton.addActionListener(e -> {
            paymentChoice = "LATER";
            dispose();
        });
        
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setBackground(new Color(220, 20, 60));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFont(new Font("Arial", Font.BOLD, 12));
        cancelButton.setPreferredSize(new Dimension(100, 35));
        cancelButton.addActionListener(e -> {
            paymentChoice = "CANCELLED";
            dispose();
        });
        
        buttonPanel.add(payNowButton);
        buttonPanel.add(payLaterButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    public String getPaymentChoice() {
        return paymentChoice;
    }
    
    public String getPaymentMethod() {
        return (String) paymentMethodCombo.getSelectedItem();
    }
    
    public static String showPaymentDialog(Component parent, String slotName, double amount) {
        PaymentDialog dialog = new PaymentDialog((Frame) SwingUtilities.getWindowAncestor(parent), slotName, amount);
        dialog.setVisible(true);
        return dialog.getPaymentChoice();
    }
}
