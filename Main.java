import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        Store.init();
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}

            JFrame frame = new JFrame("SuperMart POS");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1050, 680);
            frame.setLocationRelativeTo(null);

            // Header
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(new Color(0x1565C0));
            header.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));
            JLabel title = new JLabel("SuperMart POS System");
            title.setFont(new Font("SansSerif",Font.BOLD,22)); title.setForeground(Color.WHITE);
            JLabel sub = new JLabel("Inventory | Checkout | Restock | Analytics");
            sub.setFont(new Font("SansSerif",Font.PLAIN,12)); sub.setForeground(new Color(0xBBDEFB));
            header.add(title,BorderLayout.WEST); header.add(sub,BorderLayout.EAST);
            frame.add(header, BorderLayout.NORTH);

            // Tabs
            DashboardTab dash = new DashboardTab();
            InventoryTab inv  = new InventoryTab();
            JTabbedPane tabs  = new JTabbedPane();
            tabs.setFont(new Font("SansSerif",Font.BOLD,13));
            tabs.addTab("Dashboard",  dash);
            tabs.addTab("Inventory",  inv);
            tabs.addTab("Checkout",   new CheckoutTab(dash));
            tabs.addTab("Restock",    new RestockTab(inv));
            tabs.addChangeListener(e -> { if(tabs.getSelectedComponent()==dash) dash.refresh(); if(tabs.getSelectedComponent()==inv) inv.refresh(); });
            frame.add(tabs, BorderLayout.CENTER);

            JLabel footer = new JLabel("Data saved to ~/.pos/  |  Red = out of stock  |  Yellow = low stock (<10)", SwingConstants.CENTER);
            footer.setFont(new Font("SansSerif",Font.ITALIC,11)); footer.setForeground(Color.GRAY);
            footer.setPreferredSize(new Dimension(0,22));
            frame.add(footer, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }
}
