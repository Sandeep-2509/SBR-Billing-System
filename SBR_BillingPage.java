package SBR;

import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.*;

public class SBR_BillingPage extends JFrame {

    JLabel logoLabel, emailLabel, passwordLabel, titleLabel;
    JTextField emailField;
    JPasswordField passwordField;
    JButton loginButton, signUpButton;
    ImageIcon logoIcon;

    public SBR_BillingPage() {
        setTitle("SBR Billing Page");
        setSize(800, 800);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        logoIcon = new ImageIcon(getClass().getResource("/images/SBR.png"));

        Image logoImg = logoIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
        logoIcon = new ImageIcon(logoImg);
        logoLabel = new JLabel(logoIcon);
        logoLabel.setBounds(300, 20, 200, 200);
        add(logoLabel);

        titleLabel = new JLabel("SBR Billing Login");
        titleLabel.setBounds(270, 230, 400, 40);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        add(titleLabel);

        emailLabel = new JLabel("Email:");
        emailLabel.setBounds(200, 300, 100, 30);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(320, 300, 250, 30);
        emailField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(emailField);

        passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(200, 380, 100, 30);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(320, 380, 250, 30);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setBounds(320, 470, 150, 50);
        loginButton.setFont(new Font("Arial", Font.BOLD, 20));
        add(loginButton);

        signUpButton = new JButton("Don't have an account? Sign Up");
        signUpButton.setBounds(250, 550, 300, 40);
        signUpButton.setFont(new Font("Arial", Font.PLAIN, 16));
        add(signUpButton);

        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String dbemail = emailField.getText().trim();
                String dbpassword = new String(passwordField.getPassword()).trim();
                try {
                    Class.forName("oracle.jdbc.driver.OracleDriver");
                    Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", "system", "satya");

                    PreparedStatement pst = con.prepareStatement("select * from SBR_USERSBillerDATA where EMAIL=? and PASSWORD=?");
                    pst.setString(1, dbemail);
                    pst.setString(2, dbpassword);
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(null, "Login Success");
                        SBR_BILLGENERATOR sbrg = new SBR_BILLGENERATOR();
                        sbrg.setTitle("Bill Generator");
                        sbrg.setSize(800, 800);
                        sbrg.setVisible(true);
                        sbrg.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    } else {
                        JOptionPane.showMessageDialog(null, "Login failed");
                    }
                    con.close();
                } catch (Exception ae) {
                    ae.printStackTrace();
                }
            }
        });

        signUpButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int response = JOptionPane.showConfirmDialog(null, "You don't have an account, want to register?", 
                            "Registration", JOptionPane.YES_NO_OPTION);
                if (response == JOptionPane.YES_OPTION) {
                    SBR_RegistrationPage registrationPage = new SBR_RegistrationPage();
                    registrationPage.setVisible(true);
                }
            }
        });
    }
}
