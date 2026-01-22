package SBR;

import java.awt.*;
import javax.swing.*;

public class SBR_HomePage extends JFrame {

    public SBR_HomePage() {

        setTitle("SBR Home Page");

        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/images/SBR.png"));

        Image logoImg = logoIcon.getImage().getScaledInstance(400, 300, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(logoImg));

        mainPanel.add(logoLabel, BorderLayout.NORTH);

        JLabel title = new JLabel("Welcome to Satya Bhai Restaurant", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        mainPanel.add(title, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        JButton billingBtn = new JButton("SBR Billing App");
        billingBtn.setFont(new Font("Arial", Font.BOLD, 22));
        billingBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(billingBtn);

        bottomPanel.add(Box.createVerticalStrut(20));

        ImageIcon goIcon = new ImageIcon(getClass().getResource("/images/GO.png"));
        Image goImg = goIcon.getImage().getScaledInstance(220, 60, Image.SCALE_SMOOTH);
        JButton goBtn = new JButton(new ImageIcon(goImg));
        goBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(goBtn);

        goBtn.addActionListener(e -> {
            new SBR_BillingPage().setVisible(true);
        });
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    public static void main(String[] args) {
        new SBR_HomePage();
    }
}
