import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

// Dashboard: shows today's stats + a simple 7-day sales table
public class DashboardTab extends JPanel {

    JLabel lblRev = stat("$0.00", new Color(0x1565C0));
    JLabel lblTx  = stat("0",     new Color(0x2E7D32));
    JLabel lblSld = stat("0",     new Color(0x6A1B9A));
    JLabel lblLow = stat("0",     new Color(0xC62828));

    DefaultTableModel salesModel = new DefaultTableModel(new String[]{"Date", "Revenue"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    JTable salesTable = new JTable(salesModel);

    DashboardTab() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // --- KPI cards (top row) ---
        JPanel kpis = new JPanel(new GridLayout(1, 4, 10, 0));
        kpis.add(card("Today Revenue",    lblRev));
        kpis.add(card("Transactions",     lblTx));
        kpis.add(card("Items Sold",       lblSld));
        kpis.add(card("Low Stock (<10)",  lblLow));
        JPanel kWrap = new JPanel(new BorderLayout());
        kWrap.setPreferredSize(new Dimension(0, 90));
        kWrap.add(kpis);
        add(kWrap, BorderLayout.NORTH);

        // --- 7-day sales table (center) ---
        salesTable.setRowHeight(26);
        salesTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        salesTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        salesTable.setGridColor(new Color(0xEEEEEE));
        salesTable.setSelectionBackground(new Color(0xBBDEFB));

        JPanel center = new JPanel(new BorderLayout(4, 4));
        center.setBackground(Color.WHITE);
        center.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        JLabel title = new JLabel("  Revenue - Last 7 Days");
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(new Color(0x1565C0));
        title.setPreferredSize(new Dimension(0, 28));
        center.add(title, BorderLayout.NORTH);
        center.add(new JScrollPane(salesTable), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    void refresh() {
        // Update KPI labels
        lblRev.setText(String.format("$%.2f", Store.todayRevenue()));
        lblTx.setText("" + Store.todayTx());
        lblSld.setText("" + Store.todayItems());
        lblLow.setText("" + Store.allItems().stream().filter(i -> i.quantity < 10).count());

        // Build 7-day revenue map
        java.time.LocalDate today = java.time.LocalDate.now();
        Map<String, Double> agg = new HashMap<>();
        Store.readRows(Store.SALES).forEach(r -> agg.merge(r[0], Store.dbl(r[3]), Double::sum));

        salesModel.setRowCount(0);
        for (int i = 6; i >= 0; i--) {
            String date = today.minusDays(i).toString();
            double rev = agg.getOrDefault(date, 0.0);
            salesModel.addRow(new Object[]{ date, String.format("$%.2f", rev) });
        }

        repaint();
    }

    // A coloured value label
    static JLabel stat(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 20));
        l.setForeground(color);
        return l;
    }

    // A white card panel with a title and value
    static JPanel card(String title, JLabel val) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        GridBagConstraints g = new GridBagConstraints();
        JLabel t = new JLabel(title);
        t.setForeground(Color.GRAY);
        t.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.gridx = 0; g.gridy = 0; p.add(t, g);
        g.gridy = 1; p.add(val, g);
        return p;
    }
}
