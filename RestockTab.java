import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class RestockTab extends JPanel {
    InventoryTab inv;
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Category","Price","Qty","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    JTable table = new JTable(model);
    JSpinner spQty = new JSpinner(new SpinnerNumberModel(10,1,9999,1));
    JLabel lblStatus = new JLabel(" ");

    RestockTab(InventoryTab inv) {
        this.inv = inv;
        setLayout(new BorderLayout(8,8)); setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(new JLabel("Select an item below, set quantity, then click Restock."), BorderLayout.NORTH);

        table.setRowHeight(24); table.setFont(new Font("SansSerif",Font.PLAIN,13)); table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));
        table.setGridColor(new Color(0xEEEEEE)); table.setSelectionBackground(new Color(0xBBDEFB));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col){
            Component c=super.getTableCellRendererComponent(t,v,sel,foc,row,col);if(!sel){int q=(int)t.getValueAt(row,4);c.setBackground(q==0?new Color(0xFFCDD2):q<10?new Color(0xFFF9C4):Color.WHITE);}return c;}});
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.LEFT,8,4)); bot.setOpaque(false);
        spQty.setPreferredSize(new Dimension(70,28));
        JButton btnR=InventoryTab.btn("Restock",new Color(0x2E7D32)), btnF=InventoryTab.btn("Refresh",new Color(0x1565C0));
        btnR.addActionListener(e->{int r=table.getSelectedRow();if(r<0){JOptionPane.showMessageDialog(this,"Select an item first");return;}int id=(int)table.getValueAt(r,0);int qty=(int)spQty.getValue();String name=(String)table.getValueAt(r,1);Store.restock(id,qty);lblStatus.setText("Restocked "+qty+" of "+name);refresh();inv.refresh();});
        btnF.addActionListener(e->refresh());
        lblStatus.setForeground(new Color(0x2E7D32));
        bot.add(new JLabel("Add Qty:")); bot.add(spQty); bot.add(btnR); bot.add(btnF); bot.add(lblStatus);
        add(bot, BorderLayout.SOUTH);
        refresh();
    }

    void refresh() {
        model.setRowCount(0);
        for(Item i:Store.allItems()){String s=i.quantity==0?"OUT":i.quantity<10?"LOW":"OK";model.addRow(new Object[]{i.id,i.name,i.category,String.format("%.2f",i.price),i.quantity,s});}
    }
}
