package SBR;

import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import javax.swing.*;

public class SBR_RegistrationPage extends JFrame implements ActionListener {

    JLabel titleLabel, nameLabel, emailLabel, ageLabel, genderLabel, mobileLabel, passwordLabel, imageLabel;
    JTextField nameField, emailField, ageField, mobileField;
    JPasswordField passwordField;
    JButton registerButton;
    JRadioButton maleRadio, femaleRadio, otherRadio;
    ButtonGroup genderGroup;

    public SBR_RegistrationPage() {

        ImageIcon icon = new ImageIcon(getClass().getResource("/images/SBR.png"));

        Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
        imageLabel = new JLabel(new ImageIcon(img));
        setLayout(null);
        imageLabel.setBounds(320, 10, 150, 150);
        add(imageLabel);

        titleLabel = new JLabel("SBR User Registration");
        titleLabel.setBounds(220, 160, 400, 40);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        add(titleLabel);

        nameLabel = new JLabel("Name:");
        nameLabel.setBounds(150, 220, 150, 30);
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(300, 220, 300, 30);
        nameField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(nameField);

        emailLabel = new JLabel("Email:");
        emailLabel.setBounds(150, 270, 150, 30);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(emailLabel);

        emailField = new JTextField();
        emailField.setBounds(300, 270, 300, 30);
        emailField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(emailField);

        ageLabel = new JLabel("Age:");
        ageLabel.setBounds(150, 320, 150, 30);
        ageLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(ageLabel);

        ageField = new JTextField();
        ageField.setBounds(300, 320, 300, 30);
        ageField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(ageField);

        genderLabel = new JLabel("Gender:");
        genderLabel.setBounds(150, 370, 150, 30);
        genderLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(genderLabel);

        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");
        otherRadio = new JRadioButton("Other");

        maleRadio.setBounds(300, 370, 80, 30);
        femaleRadio.setBounds(400, 370, 100, 30);
        otherRadio.setBounds(520, 370, 80, 30);

        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);
        genderGroup.add(otherRadio);

        add(maleRadio);
        add(femaleRadio);
        add(otherRadio);

        mobileLabel = new JLabel("Mobile No:");
        mobileLabel.setBounds(150, 420, 150, 30);
        mobileLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(mobileLabel);

        mobileField = new JTextField();
        mobileField.setBounds(300, 420, 300, 30);
        mobileField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(mobileField);

        passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(150, 470, 150, 30);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        add(passwordLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(300, 470, 300, 30);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 18));
        add(passwordField);

        registerButton = new JButton("Register");
        registerButton.setBounds(320, 550, 150, 50);
        registerButton.setFont(new Font("Arial", Font.BOLD, 20));
        add(registerButton);
        registerButton.addActionListener(this);

        setTitle("SBR Registration Page");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource().equals(registerButton)) {
            try {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String age = ageField.getText().trim();
                String mobile = mobileField.getText().trim();
                String password = String.valueOf(passwordField.getPassword()).trim();

                String gender = "";
                if (maleRadio.isSelected()) gender = "Male";
                else if (femaleRadio.isSelected()) gender = "Female";
                else if (otherRadio.isSelected()) gender = "Other";

                Class.forName("oracle.jdbc.driver.OracleDriver");
                Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe","system","satya");

                PreparedStatement pst = con.prepareStatement(
                        "insert into SBR_USERSBillerDATA values(?,?,?,?,?,?)");
                pst.setString(1, name);
                pst.setString(2, email);
                pst.setString(3, gender);
                pst.setString(4, age);
                pst.setString(5, mobile);
                pst.setString(6, password);

                int i = pst.executeUpdate();
                con.close();

                if (i > 0) {
                    JOptionPane.showMessageDialog(this, "Registration Successful");
                    dispose();
                    new SBR_BillingPage();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
