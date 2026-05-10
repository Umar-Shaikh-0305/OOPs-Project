import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

// ===== CUSTOM EXCEPTIONS =====
class InvalidQuantityException extends Exception {
    public InvalidQuantityException(String msg) { super(msg); }
}

class InvalidMenuItemException extends Exception {
    public InvalidMenuItemException(String msg) { super(msg); }
}

class InvalidInputException extends Exception {
    public InvalidInputException(String msg) { super(msg); }
}

// ===== Major =====
interface Discountable {
    default double applyDiscount(double price) {
        return price * 0.90;
    }
    double getDiscountedPrice();
}

abstract class MenuItem<T extends MenuItem<?>> implements Discountable {
    private String name;
    private double price;

    public MenuItem(String name, double price) throws InvalidInputException {
        if (name == null || name.trim().isEmpty())
            throw new InvalidInputException("Item name cannot be empty.");
        if (price < 0)
            throw new InvalidInputException("Item price cannot be negative.");
        this.name = name;
        this.price = price;
    }

    public abstract double calculatePrice();
    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public double getDiscountedPrice() { return applyDiscount(calculatePrice()); }
}

class FoodItem extends MenuItem<FoodItem> {
    public FoodItem(String name, double price) throws InvalidInputException { super(name, price); }
    @Override
    public double calculatePrice() { return getPrice() * 1.05; }
}

class DrinkItem extends MenuItem<DrinkItem> {
    public DrinkItem(String name, double price) throws InvalidInputException { super(name, price); }
    @Override
    public double calculatePrice() { return getPrice() * 1.10; }
}

class Customer {
    private String name;
    private String phone;

    public Customer(String name, String phone) throws InvalidInputException {
        if (name == null || name.trim().isEmpty())
            throw new InvalidInputException("Customer name cannot be empty.");
        if (phone == null || !phone.matches("\\d{7,11}"))
            throw new InvalidInputException("Phone number must be 7 digits (numbers only).");
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
}

class Order {
    private static int counter = 1000;
    private int orderId;
    private Customer customer;
    private ArrayList<OrderItem> items = new ArrayList<>();

    class OrderItem {
        MenuItem<?> item;
        int qty;

        OrderItem(MenuItem<?> item, int qty) throws InvalidQuantityException {
            if (qty <= 0)
                throw new InvalidQuantityException("Quantity must be greater than 0.");
            this.item = item;
            this.qty = qty;
        }

        double subtotal() { return item.calculatePrice() * qty; }
    }

    public Order(Customer customer) throws InvalidInputException {
        if (customer == null)
            throw new InvalidInputException("Customer cannot be null.");
        this.customer = customer;
        this.orderId = counter++;
    }

    public int getId() { return orderId; }

    public void addItem(MenuItem<?> item, int qty)
            throws InvalidQuantityException, InvalidMenuItemException {
        if (item == null)
            throw new InvalidMenuItemException("Menu item cannot be null.");
        if (qty <= 0)
            throw new InvalidQuantityException("Quantity must be greater than 0.");

        for (OrderItem o : items) {  // validation check for multiple same order
            if (o.item.getName().equals(item.getName())) {
                o.qty += qty;
                return;
            }
        }
        items.add(new OrderItem(item, qty));
    }

    public void removeItem(int index) throws InvalidInputException {
        if (index < 0 || index >= items.size())
            throw new InvalidInputException("Invalid item index for removal.");
        items.remove(index);
    }

    public void cancelOrder() { items.clear(); }

    public boolean isEmpty() { return items.isEmpty(); }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem o : items) total += o.subtotal();
        return total;
    }

    public ArrayList<OrderItem> getItems() { return items; }
}

class Restaurant {
    private static Restaurant instance = new Restaurant();
    private ArrayList<MenuItem<?>> menu = new ArrayList<>();

    private Restaurant() {
        try {
            menu.add(new FoodItem(" Chk Biryani", 300));
            menu.add(new FoodItem(" Beef Burger", 450));
            menu.add(new FoodItem(" Pizza Margrita", 350));
            menu.add(new DrinkItem(" Mango Lassi", 150));
            menu.add(new DrinkItem(" Cold Coffee", 180));
            menu.add(new DrinkItem(" Soft Drink", 120));
            menu.add(new FoodItem(" Waffles", 600));
        } catch (InvalidInputException e) {
            System.err.println("Menu init error: " + e.getMessage());
        }
    }

    public static Restaurant getInstance() { return instance; }

    public ArrayList<MenuItem<?>> getMenu() { return menu; }

    public MenuItem<?> findItem(int index) throws InvalidMenuItemException {
        if (index < 0 || index >= menu.size())
            throw new InvalidMenuItemException("Invalid menu item selected.");
        return menu.get(index);
    }
}

// ===== CUSTOM UI COMPONENTS =====
class ColorPalette {
    public static final Color PRIMARY_DARK = new Color(30, 41, 59);
    public static final Color PRIMARY = new Color(51, 65, 85);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);
    public static final Color ACCENT_GREEN = new Color(34, 197, 94);
    public static final Color ACCENT_RED = new Color(239, 68, 68);
    public static final Color ACCENT_ORANGE = new Color(245, 158, 11);
    public static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    public static final Color LIGHT_BG = new Color(248, 250, 252);
    public static final Color CARD_BG = new Color(255, 255, 255);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
}

class RoundedBorder extends AbstractBorder {
    private int radius;
    private Color color;
    private int thickness;

    public RoundedBorder(int radius, Color color) { this(radius, color, 2); }

    public RoundedBorder(int radius, Color color, int thickness) {
        this.radius = radius;
        this.color = color;
        this.thickness = thickness;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
    }

    @Override
    public Insets getBorderInsets(Component c) { return new Insets(5, 5, 5, 5); }
}

class StyledButton extends JButton {
    private Color bgColor;
    private int cornerRadius = 12;

    public StyledButton(String text, Color bgColor) {
        super(text);
        this.bgColor = bgColor;
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setPreferredSize(new Dimension(140, 40));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fillColor = bgColor;
        if (getModel().isArmed()) fillColor = darker(bgColor, 30);
        else if (getModel().isRollover()) fillColor = lighter(bgColor, 20);
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        super.paintComponent(g);
    }

    private Color darker(Color c, int a) {
        return new Color(Math.max(0, c.getRed()-a), Math.max(0, c.getGreen()-a), Math.max(0, c.getBlue()-a));
    }

    private Color lighter(Color c, int a) {
        return new Color(Math.min(255, c.getRed()+a), Math.min(255, c.getGreen()+a), Math.min(255, c.getBlue()+a));
    }
}

class StyledTextField extends JTextField {
    private int cornerRadius = 8;

    public StyledTextField() {
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        setPreferredSize(new Dimension(150, 35));
        setCaretColor(ColorPalette.ACCENT_BLUE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ColorPalette.LIGHT_BG);
        g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, cornerRadius, cornerRadius);
        g2.setColor(isFocusOwner() ? ColorPalette.ACCENT_BLUE : ColorPalette.BORDER_LIGHT);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, cornerRadius, cornerRadius);
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {}
}

class StyledComboBox extends JComboBox<String> {
    public StyledComboBox() {
        setOpaque(false);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        setPreferredSize(new Dimension(150, 35));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (isSelected) { setBackground(ColorPalette.ACCENT_BLUE); setForeground(Color.WHITE); }
                else { setBackground(ColorPalette.CARD_BG); setForeground(ColorPalette.PRIMARY); }
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return c;
            }
        });
    }
}

// ===== MAIN GUI =====
public class ROMS_GUI_Modern extends JFrame {

    private Order order;
    private final Restaurant res;
    private double totalSales = 0;
    private int customers = 0;

    private StyledTextField nameField, phoneField, qtyField;
    private StyledComboBox menuBox;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalLabel, orderIdLabel, statsLabel;

    public ROMS_GUI_Modern() {
        res = Restaurant.getInstance();
        setupFrame();
        buildUI();
        setVisible(true);
    }

    private void setupFrame() {
        setTitle("Java Bistro - Restaurant POS System");
        setSize(1400, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(ColorPalette.LIGHT_BG);
    }

    private void buildUI() {
        add(createTopBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);
    }

    // ===== TOP BAR =====
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ColorPalette.PRIMARY_DARK);
        topBar.setBorder(new EmptyBorder(15, 20, 15, 20));
        topBar.setPreferredSize(new Dimension(0, 70));

        JLabel titleLabel = new JLabel("☕ Java Bistro POS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 0));
        statsPanel.setOpaque(false);

        orderIdLabel = new JLabel("Order #1000");
        orderIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        orderIdLabel.setForeground(ColorPalette.ACCENT_BLUE);

        statsLabel = new JLabel("Customers: 0 | Sales: Rs. 0");
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statsLabel.setForeground(new Color(200, 210, 220));

        statsPanel.add(orderIdLabel);
        statsPanel.add(new JSeparator(JSeparator.VERTICAL));
        statsPanel.add(statsLabel);

        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(statsPanel, BorderLayout.EAST);
        return topBar;
    }

    // ===== SIDEBAR =====
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ColorPalette.PRIMARY);
        sidebar.setPreferredSize(new Dimension(320, 0));
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));

        sidebar.add(createSection("👤 Customer Info", createCustomerSection()));
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSection("🛒 Add Items", createMenuSection()));
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSection("⚙️ Actions", createActionsSection()));
        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(createBottomActions());
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JPanel createSection(String title, JPanel content) {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        section.add(titleLabel);
        section.add(content);
        return section;
    }

    private JPanel createCustomerSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel nameLabel = new JLabel("Name");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        nameField = new StyledTextField();
        nameField.setText("Enter name");
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.setPreferredSize(new Dimension(280, 35));
        nameField.setMaximumSize(new Dimension(280, 35));

        JLabel phoneLabel = new JLabel("Phone");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        phoneLabel.setForeground(Color.WHITE);
        phoneLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        phoneLabel.setBorder(new EmptyBorder(12, 0, 0, 0));

        phoneField = new StyledTextField();
        phoneField.setText("Enter phone");
        phoneField.setAlignmentX(Component.CENTER_ALIGNMENT);
        phoneField.setPreferredSize(new Dimension(280, 35));
        phoneField.setMaximumSize(new Dimension(280, 35));

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(phoneLabel);
        panel.add(phoneField);
        return panel;
    }

    private JPanel createMenuSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel menuLabel = new JLabel("Select Item");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuLabel.setForeground(Color.WHITE);
        menuLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        menuBox = new StyledComboBox();
        for (MenuItem<?> m : res.getMenu()) menuBox.addItem(m.getName());
        menuBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuBox.setPreferredSize(new Dimension(280, 35));
        menuBox.setMaximumSize(new Dimension(280, 35));

        JLabel qtyLabel = new JLabel("Quantity");
        qtyLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        qtyLabel.setForeground(Color.WHITE);
        qtyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        qtyLabel.setBorder(new EmptyBorder(15, 0, 12, 0));

        qtyField = new StyledTextField();
        qtyField.setText("1");
        qtyField.setPreferredSize(new Dimension(80, 35));
        qtyField.setMaximumSize(new Dimension(80, 35));

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        qtyPanel.setOpaque(false);
        qtyPanel.setBorder(new EmptyBorder(0, 0, 15, 0));
        qtyPanel.add(qtyField);

        StyledButton addBtn = new StyledButton("Add Item", ColorPalette.ACCENT_BLUE);
        addBtn.setPreferredSize(new Dimension(280, 50));
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.addActionListener(e -> addItem());

        JPanel addBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        addBtnPanel.setOpaque(false);
        addBtnPanel.add(addBtn);

        panel.add(menuLabel);
        panel.add(menuBox);
        panel.add(qtyLabel);
        panel.add(qtyPanel);
        panel.add(addBtnPanel);
        return panel;
    }

    private JPanel createActionsSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        StyledButton removeBtn = new StyledButton("Remove", ColorPalette.ACCENT_ORANGE);
        removeBtn.setPreferredSize(new Dimension(280, 50));
        removeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        removeBtn.addActionListener(e -> removeItem());

        JPanel removePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        removePanel.setOpaque(false);
        removePanel.add(removeBtn);

        StyledButton clearBtn = new StyledButton("Clear Order", ColorPalette.ACCENT_RED);
        clearBtn.setPreferredSize(new Dimension(280, 50));
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        clearBtn.addActionListener(e -> cancelOrder());

        JPanel clearPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        clearPanel.setOpaque(false);
        clearPanel.add(clearBtn);

        panel.add(removePanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(clearPanel);
        return panel;
    }

    private JPanel createBottomActions() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        StyledButton billBtn = new StyledButton("Generate Bill", ColorPalette.ACCENT_GREEN);
        billBtn.setPreferredSize(new Dimension(280, 45));
        billBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        billBtn.addActionListener(e -> bill());

        JPanel billPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        billPanel.setOpaque(false);
        billPanel.add(billBtn);

        StyledButton nextBtn = new StyledButton("Next Order", ColorPalette.ACCENT_ORANGE);
        nextBtn.setPreferredSize(new Dimension(280, 40));
        nextBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nextBtn.addActionListener(e -> nextOrder());

        JPanel nextPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        nextPanel.setOpaque(false);
        nextPanel.add(nextBtn);

        StyledButton closeBtn = new StyledButton("Close POS", ColorPalette.ACCENT_PURPLE);
        closeBtn.setPreferredSize(new Dimension(280, 40));
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.addActionListener(e -> closeRestaurant());

        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        closePanel.setOpaque(false);
        closePanel.add(closeBtn);

        panel.add(billPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(nextPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(closePanel);
        return panel;
    }

    // ===== MAIN CONTENT =====
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(ColorPalette.LIGHT_BG);
        main.setBorder(new EmptyBorder(20, 20, 0, 20));
        main.add(createTablePanel(), BorderLayout.CENTER);
        main.add(createSummaryPanel(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ColorPalette.CARD_BG);
        panel.setBorder(new RoundedBorder(15, ColorPalette.BORDER_LIGHT, 1));

        JLabel titleLabel = new JLabel(" Order Items");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(ColorPalette.PRIMARY_DARK);
        titleLabel.setBorder(new EmptyBorder(15, 20, 10, 20));

        tableModel = new DefaultTableModel(new String[]{"Item", "Qty", "Unit Price", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setBackground(ColorPalette.LIGHT_BG);
        table.setGridColor(ColorPalette.BORDER_LIGHT);
        table.setSelectionBackground(ColorPalette.ACCENT_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(ColorPalette.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(ColorPalette.LIGHT_BG);
        scrollPane.setBorder(null);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ColorPalette.CARD_BG);
        panel.setBorder(new RoundedBorder(15, ColorPalette.BORDER_LIGHT, 1));
        panel.setPreferredSize(new Dimension(0, 100));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 15));
        leftPanel.setOpaque(false);
        JLabel infoLabel = new JLabel("Payment Summary");
        infoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoLabel.setForeground(ColorPalette.PRIMARY_DARK);
        leftPanel.add(infoLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 15));
        rightPanel.setOpaque(false);
        totalLabel = new JLabel("Total: Rs. 0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        totalLabel.setForeground(ColorPalette.ACCENT_BLUE);
        rightPanel.add(totalLabel);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);
        return panel;
    }

    // ===== BOTTOM BAR =====
    private JPanel createBottomBar() {
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomBar.setBackground(ColorPalette.PRIMARY);
        bottomBar.setPreferredSize(new Dimension(0, 50));
        JLabel footerLabel = new JLabel("Java Bistro - Restaurant Management System | © 2024");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footerLabel.setForeground(new Color(200, 210, 220));
        bottomBar.add(footerLabel);
        return bottomBar;
    }

    // ===== LOGIC METHODS =====

    private void ensureOrder() throws InvalidInputException {
        if (order == null) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || name.equals("Enter name"))
                throw new InvalidInputException("Please enter a valid customer name.");

            if (phone.isEmpty() || phone.equals("Enter phone"))
                throw new InvalidInputException("Please enter a valid phone number.");

            // Customer constructor validates both fields (phone stored as String)
            Customer customer = new Customer(name, phone);
            order = new Order(customer);
            orderIdLabel.setText("Order #" + order.getId());
        }
    }

    private void addItem() {
        try {
            ensureOrder();

            int selectedIndex = menuBox.getSelectedIndex();
            MenuItem<?> item = res.findItem(selectedIndex);

            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText().trim());
            } catch (NumberFormatException e) {
                throw new InvalidInputException("Quantity must be a valid integer.");
            }

            order.addItem(item, qty);
            refreshTable();
            qtyField.setText("1");

        } catch (InvalidInputException e) {
            showError("Input Error", e.getMessage());
        } catch (InvalidMenuItemException e) {
            showError("Menu Error", e.getMessage());
        } catch (InvalidQuantityException e) {
            showError("Quantity Error", e.getMessage());
        }
    }


    private void removeItem() {
        int selectedRow = table.getSelectedRow();
        if (order == null || order.isEmpty()) {
            showWarning(" Empty Order", "No items in the order to remove.");
            return;
        }
        if (selectedRow < 0) {
            showWarning(" No Selection", "Please select an item to remove.");
            return;
        }
        try {
            order.removeItem(selectedRow);
            refreshTable();
        } catch (InvalidInputException e) {
            showError("Remove Error", e.getMessage());
        }
    }

     // * Clears all items from the current order.
    private void cancelOrder() {
        if (order != null) {
            order.cancelOrder();
            refreshTable();
        }
    }


     //* Generates a bill with payment method selection.
    private void bill() {
        if (order == null || order.isEmpty()) {
            showWarning("Empty Order", "No items in the order to bill.");
            return;
        }

        String[] paymentMethods = {"Card (10% Discount)", "Cash (No Discount)"};
        int choice = JOptionPane.showOptionDialog(
                this,
                "Select Payment Method:",
                "Payment Method",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                paymentMethods,
                paymentMethods[0]
        );

        if (choice == -1) return;

        double total = order.calculateTotal();
        double discount = (choice == 0) ? total * 0.10 : 0;
        double finalAmt = total - discount;
        String paymentType = (choice == 0) ? "Card Payment" : "Cash Payment";

        totalSales += finalAmt;
        customers++;

        String message = String.format(
                "BILL GENERATED\n\n" +
                        "Order #%d\n" +
                        "Payment: %s\n" +
                        "━━━━━━━━━━━━━━━━━━━━\n" +
                        "Subtotal:     Rs. %.2f\n" +
                        "Discount:     Rs. %.2f\n" +
                        "━━━━━━━━━━━━━━━━━━━━\n" +
                        "Final Amount: Rs. %.2f\n\n" +
                        "Thank you! 🙏",
                order.getId(), paymentType, total, discount, finalAmt
        );

        JOptionPane.showMessageDialog(this, message, "Bill", JOptionPane.INFORMATION_MESSAGE);
        nextOrder();
    }

    private void nextOrder() {
        order = null;
        tableModel.setRowCount(0);
        totalLabel.setText("Total: Rs. 0.00");
        orderIdLabel.setText("Order #1000");
        nameField.setText("Enter name");
        phoneField.setText("Enter phone");
        statsLabel.setText("Customers: " + customers + " | Sales: Rs. " + String.format("%.2f", totalSales));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        if (order == null) return;
        for (Order.OrderItem o : order.getItems()) {
            double unitPrice = o.item.calculatePrice();
            double subtotal = unitPrice * o.qty;
            tableModel.addRow(new Object[]{
                    o.item.getName(),
                    o.qty,
                    String.format("Rs. %.2f", unitPrice),
                    String.format("Rs. %.2f", subtotal)
            });
        }
        totalLabel.setText(String.format("Total: Rs. %.2f", order.calculateTotal()));
    }

    private void closeRestaurant() {
        double avg = (customers > 0) ? totalSales / customers : 0;
        String message = String.format(
                "RESTAURANT CLOSED\n\n" +
                        "━━━━━━━━━━━━━━━━\n" +
                        "Total Customers: %d\n" +
                        "Total Sales:     Rs. %.2f\n" +
                        "Average Order:   Rs. %.2f\n" +
                        "━━━━━━━━━━━━━━━━\n\n" +
                        "Thank you for using Java Bistro POS!",
                customers, totalSales, avg
        );
        JOptionPane.showMessageDialog(this, message, "Closing", JOptionPane.INFORMATION_MESSAGE);
        System.exit(0);
    }

    // ===== DIALOG HELPERS =====
    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ROMS_GUI_Modern::new);
    }
}