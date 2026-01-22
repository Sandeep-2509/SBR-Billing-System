package SBR;

import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.LinkedHashMap;
import javax.swing.*;

public class SBR_BILLGENERATOR extends JFrame implements Printable {

    LinkedHashMap<String, Integer> prices;
    LinkedHashMap<String, Integer> quantities;
    LinkedHashMap<String, JLabel> quantityLabels;
    JTextArea billArea;
    String fullBillText = "";
    JPanel itemPanel;

    public SBR_BILLGENERATOR() {
        setTitle("Satya Bhai Restaurant - Billing");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        prices = new LinkedHashMap<>();
        quantities = new LinkedHashMap<>();
        quantityLabels = new LinkedHashMap<>();

        prices.put("Hyderabadi Chicken Biryani", 250);
        prices.put("Mutton Biryani", 300);
        prices.put("Prawns Biryani", 350);
        prices.put("Veg Dum Biryani", 200);
        prices.put("Egg Biryani", 220);
        prices.put("Paneer Biryani", 240);
        prices.put("Chicken 65", 180);
        prices.put("Paneer Butter Masala", 180);
        prices.put("Dal Tadka", 150);
        prices.put("Pepsi", 40);
        prices.put("Sprite", 40);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Satya Bhai Restaurant Billing", JLabel.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(0, 102, 204));
        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        topPanel.add(titleLabel);

        try {
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/images/SBR.png"));

            Image logo = logoIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            JLabel logoLabel = new JLabel(new ImageIcon(logo));
            logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            topPanel.add(logoLabel);
        } catch (Exception e) {
            e.printStackTrace();
        }

        topPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        add(topPanel, BorderLayout.NORTH);

        itemPanel = new JPanel(new GridLayout(0, 4, 10, 10));
        itemPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.BLACK, 2), 
        "Menu Items", 0, 0, new Font("SansSerif", Font.BOLD, 18), Color.BLUE));

        itemPanel.add(new JLabel("Item", JLabel.CENTER));
        itemPanel.add(new JLabel("Price (₹)", JLabel.CENTER));
        itemPanel.add(new JLabel("Quantity", JLabel.CENTER));
        itemPanel.add(new JLabel("Actions", JLabel.CENTER));

        for (String item : prices.keySet()) {
            quantities.put(item, 0);
            itemPanel.add(new JLabel(item, JLabel.CENTER));
            itemPanel.add(new JLabel("₹" + prices.get(item), JLabel.CENTER));

            JLabel qtyLabel = new JLabel("0", JLabel.CENTER);
            quantityLabels.put(item, qtyLabel);
            itemPanel.add(qtyLabel);

            JPanel buttonPanel = new JPanel();
            JButton plusBtn = styleSmallButton(new JButton("+"), new Color(0, 200, 83), Color.WHITE);
            JButton minusBtn = styleSmallButton(new JButton("-"), new Color(255, 87, 34), Color.WHITE);

            plusBtn.addActionListener(e -> updateQuantity(item, 1));
            minusBtn.addActionListener(e -> updateQuantity(item, -1));

            buttonPanel.add(plusBtn);
            buttonPanel.add(minusBtn);
            itemPanel.add(buttonPanel);
        }

        JScrollPane scrollPane = new JScrollPane(itemPanel);
        scrollPane.setPreferredSize(new Dimension(700, 400));
        add(scrollPane, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        billArea = new JTextArea(30, 30);
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        billArea.setEditable(false);
        rightPanel.add(new JScrollPane(billArea), BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new GridLayout(4, 1, 10, 10));

        JButton generateBtn = styleButton(new JButton("Generate Bill"), new Color(76, 175, 80), Color.WHITE);
        JButton printBtn = styleButton(new JButton("Print"), new Color(33, 150, 243), Color.WHITE);
        JButton resetBtn = styleButton(new JButton("Reset"), new Color(244, 67, 54), Color.WHITE);
        JButton addItemBtn = styleButton(new JButton("Add Item"), new Color(255, 152, 0), Color.WHITE);

        generateBtn.addActionListener(e -> calculateBill());
        printBtn.addActionListener(e -> printBill());
        resetBtn.addActionListener(e -> resetOrder());
        addItemBtn.addActionListener(e -> addNewItem());

        buttonsPanel.add(generateBtn);
        buttonsPanel.add(printBtn);
        buttonsPanel.add(resetBtn);
        buttonsPanel.add(addItemBtn);
        rightPanel.add(buttonsPanel, BorderLayout.SOUTH);
        add(rightPanel, BorderLayout.EAST);
    }

    private JButton styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFocusPainted(false);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        button.setPreferredSize(new Dimension(140, 40));
        return button;
    }

    private JButton styleSmallButton(JButton button, Color bgColor, Color fgColor) {
        button.setFocusPainted(false);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(50, 30));
        return button;
    }

    private void updateQuantity(String item, int delta) {
        int currentQty = quantities.get(item);
        currentQty += delta;
        if (currentQty < 0) currentQty = 0;
        quantities.put(item, currentQty);
        quantityLabels.get(item).setText(String.valueOf(currentQty));
    }

    private void calculateBill() {
        double total = 0;
        StringBuilder itemSummary = new StringBuilder();
        StringBuilder billBuilder = new StringBuilder();

        billBuilder.append("---------- Satya Bhai Restaurant ----------\n");
        billBuilder.append("           Thank You! Visit Again\n");
        billBuilder.append("-------------------------------------------\n");
        billBuilder.append(String.format("%-20s %5s %10s\n", "Item", "Qty", "Amount"));
        billBuilder.append("-------------------------------------------\n");

        for (String item : prices.keySet()) {
            int price = prices.get(item);
            int qty = quantities.get(item);
            total += price * qty;
            if (qty > 0) {
                itemSummary.append(item).append(" x").append(qty).append(", ");
                billBuilder.append(String.format("%-20s %5d %10.2f\n", item, qty, (double)(price * qty)));
            }
        }

        double discount = total * 0.10;
        double afterDiscount = total - discount;
        double sgst = afterDiscount * 0.09;
        double cgst = afterDiscount * 0.09;
        double grandTotal = afterDiscount + sgst + cgst;

        billBuilder.append("-------------------------------------------\n");
        billBuilder.append(String.format("Subtotal       :     ₹ %.2f\n", total));
        billBuilder.append(String.format("Discount (10%%):     ₹ %.2f\n", discount));
        billBuilder.append(String.format("SGST (9%%)     :     ₹ %.2f\n", sgst));
        billBuilder.append(String.format("CGST (9%%)     :     ₹ %.2f\n", cgst));
        billBuilder.append(String.format("Grand Total    :     ₹ %.2f\n", grandTotal));
        billBuilder.append("-------------------------------------------\n");
        billBuilder.append("      Thank You For Visiting Us!\n");

        billArea.setText(billBuilder.toString());
        fullBillText = billBuilder.toString();

        saveToDatabase(itemSummary.toString(), total, discount, sgst, cgst, grandTotal);
    }

    private void printBill() {
        try {
            billArea.print();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error printing: " + e.getMessage());
        }
    }

    private void resetOrder() {
        for (String item : quantities.keySet()) {
            quantities.put(item, 0);
            quantityLabels.get(item).setText("0");
        }
        billArea.setText("");
    }

    private void saveToDatabase(String items, double total, double discount, double sgst, double cgst, double grandTotal) {
        try {
            String username = "system";
            String password = "satya";

            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:xe", username, password);
            String query = "INSERT INTO BILLS (ITEMS, TOTAL, DISCOUNT, SGST, CGST, GRAND_TOTAL) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, items);
            ps.setDouble(2, total);
            ps.setDouble(3, discount);
            ps.setDouble(4, sgst);
            ps.setDouble(5, cgst);
            ps.setDouble(6, grandTotal);
            ps.executeUpdate();
            ps.close();
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving bill: " + e.getMessage());
        }
    }

    private void addNewItem() {
        JTextField itemNameField = new JTextField();
        JTextField itemPriceField = new JTextField();
        Object[] inputFields = {"Item Name:", itemNameField, "Item Price (₹):", itemPriceField};

        int option = JOptionPane.showConfirmDialog(this, inputFields, "Add New Menu Item", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newItem = itemNameField.getText().trim();
            String priceStr = itemPriceField.getText().trim();
            try {
                int newPrice = Integer.parseInt(priceStr);
                if (!newItem.isEmpty() && newPrice > 0) {
                    if (!prices.containsKey(newItem)) {
                        prices.put(newItem, newPrice);
                        quantities.put(newItem, 0);

                        JLabel itemLabel = new JLabel(newItem, JLabel.CENTER);
                        JLabel priceLabel = new JLabel("₹" + newPrice, JLabel.CENTER);
                        JLabel qtyLabel = new JLabel("0", JLabel.CENTER);
                        quantityLabels.put(newItem, qtyLabel);

                        JPanel buttonPanel = new JPanel();
                        JButton plusBtn = styleSmallButton(new JButton("+"), new Color(0, 200, 83), Color.WHITE);
                        JButton minusBtn = styleSmallButton(new JButton("-"), new Color(255, 87, 34), Color.WHITE);

                        plusBtn.addActionListener(e -> updateQuantity(newItem, 1));
                        minusBtn.addActionListener(e -> updateQuantity(newItem, -1));

                        buttonPanel.add(plusBtn);
                        buttonPanel.add(minusBtn);

                        itemPanel.add(itemLabel);
                        itemPanel.add(priceLabel);
                        itemPanel.add(qtyLabel);
                        itemPanel.add(buttonPanel);

                        itemPanel.revalidate();
                        itemPanel.repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "Item already exists!");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid input!");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price entered.");
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            SBR_BILLGENERATOR billingPage = new SBR_BILLGENERATOR();
            billingPage.setVisible(true);
        });
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (pageIndex > 0) return NO_SUCH_PAGE;
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        billArea.printAll(g);
        return PAGE_EXISTS;
    }
}
