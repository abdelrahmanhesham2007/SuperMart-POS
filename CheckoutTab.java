import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class CheckoutTab extends JPanel {

    static final double TAX = 0.14;
    DashboardTab dash;

    List<Item> found = new ArrayList<>();
    List<int[]> cartData = new ArrayList<>(); // [itemId, qty]

    DefaultListModel<String> listModel = new DefaultListModel<>();
    DefaultTableModel cartModel = new DefaultTableModel(
        new String[]{"Item", "Qty", "Subtotal"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };

    JTextField tfSearch = new JTextField(14);
    JSpinner spQty = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    JLabel lblTotal = new JLabel("Total: $0.00");

    CheckoutTab(DashboardTab dash) {
        this.dash = dash;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Left: search panel ---
        JPanel left = new JPanel(new BorderLayout(4, 4));
        left.setBackground(Color.WHITE);
        left.setPreferredSize(new Dimension(230, 0));
        left.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JButton btnSearch = InventoryTab.btn("Search", new Color(0x1565C0));
        btnSearch.addActionListener(e -> doSearch());
        tfSearch.addActionListener(e -> doSearch());

        JPanel sTop = new JPanel(new BorderLayout(4, 4));
        sTop.setOpaque(false);
        sTop.add(new JLabel("Find Item:"), BorderLayout.NORTH);
        sTop.add(tfSearch, BorderLayout.CENTER);
        sTop.add(btnSearch, BorderLayout.EAST);

        JList<String> lst = new JList<>(listModel);
        lst.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton btnAdd = InventoryTab.btn("Add to Cart", new Color(0x2E7D32));
        btnAdd.addActionListener(e -> addToCart(lst.getSelectedIndex()));

        JPanel sBot = new JPanel(new GridLayout(2, 2, 4, 4));
        sBot.setOpaque(false);
        sBot.add(new JLabel("Qty:")); sBot.add(spQty);
        sBot.add(new JLabel());      sBot.add(btnAdd);

        left.add(sTop, BorderLayout.NORTH);
        left.add(new JScrollPane(lst), BorderLayout.CENTER);
        left.add(sBot, BorderLayout.SOUTH);

        // --- Center: cart table ---
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(24);
        cartTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cartTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JButton btnRemove = InventoryTab.btn("Remove", new Color(0xC62828));
        btnRemove.addActionListener(e -> {
            int r = cartTable.getSelectedRow();
            if (r >= 0) { cartData.remove(r); refreshCart(); }
        });

        JButton btnClear = InventoryTab.btn("Clear", Color.GRAY);
        btnClear.addActionListener(e -> { cartData.clear(); refreshCart(); });

        JPanel cTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        cTop.setOpaque(false);
        cTop.add(new JLabel("Cart:")); cTop.add(btnRemove); cTop.add(btnClear);

        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setBackground(Color.WHITE);
        center.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        center.add(cTop, BorderLayout.NORTH);
        center.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // --- Right: total + checkout ---
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotal.setForeground(new Color(0x1565C0));

        JButton btnCheckout = InventoryTab.btn("CHECKOUT", new Color(0x1565C0));
        btnCheckout.addActionListener(e -> checkout());
        btnCheckout.setAlignmentX(CENTER_ALIGNMENT);
        btnCheckout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(Color.WHITE);
        right.setPreferredSize(new Dimension(180, 0));
        right.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        right.add(new JLabel("Order Summary"));
        right.add(Box.createVerticalStrut(10));
        right.add(lblTotal);
        right.add(Box.createVerticalStrut(20));
        right.add(btnCheckout);

        add(left, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    void doSearch() {
        found = Store.search(tfSearch.getText().trim());
        listModel.clear();
        for (Item i : found)
            listModel.addElement(String.format("[%d] %s  $%.2f  (Qty:%d)", i.id, i.name, i.price, i.quantity));
    }

    void addToCart(int idx) {
        if (idx < 0) { JOptionPane.showMessageDialog(this, "Select an item first."); return; }
        Item item = found.get(idx);
        int qty = (int) spQty.getValue();
        if (item.quantity < qty) { JOptionPane.showMessageDialog(this, "Not enough stock: " + item.quantity); return; }
        for (int[] d : cartData) {
            if (d[0] == item.id) { d[1] += qty; refreshCart(); return; }
        }
        cartData.add(new int[]{ item.id, qty });
        refreshCart();
    }

    void refreshCart() {
        cartModel.setRowCount(0);
        double sub = 0;
        for (int[] d : cartData) {
            Item i = Store.allItems().stream().filter(x -> x.id == d[0]).findFirst().orElse(null);
            if (i == null) continue;
            double st = i.price * d[1];
            cartModel.addRow(new Object[]{ i.name, d[1], String.format("$%.2f", st) });
            sub += st;
        }
        lblTotal.setText(String.format("Total: $%.2f (tax incl.)", sub * (1 + TAX)));
    }

    void checkout() {
        if (cartData.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty!"); return; }

        List<Item> items = Store.allItems();
        double sub = 0;
        for (int[] d : cartData) {
            Item i = items.stream().filter(x -> x.id == d[0]).findFirst().orElse(null);
            if (i != null) sub += i.price * d[1];
        }
        double tax = sub * TAX, total = sub + tax;

        if (JOptionPane.showConfirmDialog(this,
            String.format("Process $%.2f?", total), "Confirm", JOptionPane.YES_NO_OPTION)
            != JOptionPane.YES_OPTION) return;

        // Build receipt
        StringBuilder r = new StringBuilder();
        r.append("==============================\n");
        r.append("        SuperMart POS\n");
        r.append("==============================\n");
        r.append("Date: ").append(LocalDate.now()).append("\n");
        r.append("------------------------------\n");
        r.append(String.format("%-20s %4s %7s%n", "ITEM", "QTY", "TOTAL"));
        r.append("------------------------------\n");

        for (int[] d : cartData) {
            Item i = items.stream().filter(x -> x.id == d[0]).findFirst().orElse(null);
            if (i == null) continue;
            if (!Store.sell(i.id, d[1])) { JOptionPane.showMessageDialog(this, "Stock error: " + i.name); return; }
            Store.recordSale(i.name, d[1], i.price * d[1]);
            String name = i.name.length() > 18 ? i.name.substring(0, 17) + "~" : i.name;
            r.append(String.format("%-20s %4d %7.2f%n", name, d[1], i.price * d[1]));
        }

        r.append("------------------------------\n");
        r.append(String.format("Subtotal:        $%7.2f%n", sub));
        r.append(String.format("Tax (14%%):       $%7.2f%n", tax));
        r.append("==============================\n");
        r.append(String.format("TOTAL:           $%7.2f%n", total));
        r.append("==============================\n");
        r.append("   Thank you for shopping!\n");

        JTextArea ta = new JTextArea(r.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(new Color(0xFFFDE7));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Receipt", JOptionPane.PLAIN_MESSAGE);

        cartData.clear();
        refreshCart();
        dash.refresh();
    }
}
