import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class InventoryTab extends JPanel {
    DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Category","Price","Qty","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    JTable table = new JTable(model);
    JTextField tfSearch=new JTextField(14), tfName=new JTextField(), tfPrice=new JTextField(), tfQty=new JTextField();
    JComboBox<String> cbCat = new JComboBox<>(new String[]{"Food","Beverages","Electronics","Personal Care","Stationery","Other"});
    JLabel lblStatus = new JLabel(" ");

    InventoryTab() {
        setLayout(new BorderLayout(8,8)); setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // Toolbar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,6,2));
        JButton btnS=btn("Search",new Color(0x1565C0)), btnA=btn("Show All",new Color(0x388E3C));
        btnS.addActionListener(e->populate(Store.search(tfSearch.getText().trim())));
        btnA.addActionListener(e->refresh()); tfSearch.addActionListener(e->populate(Store.search(tfSearch.getText().trim())));
        top.add(new JLabel("Search:")); top.add(tfSearch); top.add(btnS); top.add(btnA);
        add(top, BorderLayout.NORTH);

        // Table with colour-coded stock
        table.setRowHeight(24); table.setFont(new Font("SansSerif",Font.PLAIN,13)); table.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));
        table.setGridColor(new Color(0xEEEEEE)); table.setSelectionBackground(new Color(0xBBDEFB));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col){
            Component c=super.getTableCellRendererComponent(t,v,sel,foc,row,col); if(!sel){int q=(int)t.getValueAt(row,4); c.setBackground(q==0?new Color(0xFFCDD2):q<10?new Color(0xFFF9C4):Color.WHITE);} return c;}});
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){int r=table.getSelectedRow();tfName.setText((String)table.getValueAt(r,1));cbCat.setSelectedItem(table.getValueAt(r,2));tfPrice.setText(String.valueOf(table.getValueAt(r,3)));tfQty.setText(String.valueOf(table.getValueAt(r,4)));}});
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Side form
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS)); form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY),BorderFactory.createEmptyBorder(12,12,12,12))); form.setPreferredSize(new Dimension(200,0));
        JLabel t=new JLabel("Add / Edit Item"); t.setFont(new Font("SansSerif",Font.BOLD,14)); t.setAlignmentX(CENTER_ALIGNMENT);
        JButton btnSave=btn("Save Item",new Color(0x1565C0)), btnClear=btn("Clear",Color.GRAY);
        btnSave.setAlignmentX(CENTER_ALIGNMENT); btnClear.setAlignmentX(CENTER_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE,32)); btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE,32));
        cbCat.setMaximumSize(new Dimension(Integer.MAX_VALUE,28)); tfName.setMaximumSize(new Dimension(Integer.MAX_VALUE,28)); tfPrice.setMaximumSize(new Dimension(Integer.MAX_VALUE,28)); tfQty.setMaximumSize(new Dimension(Integer.MAX_VALUE,28));
        btnSave.addActionListener(e->save()); btnClear.addActionListener(e->clearForm());
        form.add(t);form.add(Box.createVerticalStrut(8));form.add(frow("Name",tfName));form.add(Box.createVerticalStrut(4));form.add(frow("Category",cbCat));form.add(Box.createVerticalStrut(4));form.add(frow("Price",tfPrice));form.add(Box.createVerticalStrut(4));form.add(frow("Quantity",tfQty));form.add(Box.createVerticalStrut(10));form.add(btnSave);form.add(Box.createVerticalStrut(4));form.add(btnClear);
        add(form, BorderLayout.EAST);

        lblStatus.setForeground(Color.GRAY); lblStatus.setFont(new Font("SansSerif",Font.ITALIC,12));
        add(lblStatus, BorderLayout.SOUTH); refresh();
    }

    void refresh() { populate(Store.allItems()); }
    void populate(java.util.List<Item> items) { model.setRowCount(0); for(Item i:items){String s=i.quantity==0?"OUT":i.quantity<10?"LOW":"OK"; model.addRow(new Object[]{i.id,i.name,i.category,String.format("%.2f",i.price),i.quantity,s});} lblStatus.setText("  Items: "+model.getRowCount()); }
    void save() { try { String n=tfName.getText().trim(); if(n.isEmpty()){err("Name required");return;} double p=Double.parseDouble(tfPrice.getText().trim()); int q=Integer.parseInt(tfQty.getText().trim()); if(p<0||q<0){err("Price/Qty must be >= 0");return;} int r=table.getSelectedRow(); Item item=new Item(r>=0?(int)table.getValueAt(r,0):0,n,(String)cbCat.getSelectedItem(),p,q); Store.saveItem(item); clearForm(); refresh(); } catch(NumberFormatException ex){err("Invalid price or quantity");} }
    void clearForm() { tfName.setText("");tfPrice.setText("");tfQty.setText("");table.clearSelection(); }
    void err(String m) { JOptionPane.showMessageDialog(this,m,"Error",JOptionPane.ERROR_MESSAGE); }
    JPanel frow(String label, JComponent field) { JPanel p=new JPanel(new BorderLayout(2,2));p.setOpaque(false);JLabel l=new JLabel(label);l.setForeground(Color.GRAY);l.setFont(new Font("SansSerif",Font.PLAIN,11));p.add(l,BorderLayout.NORTH);p.add(field,BorderLayout.CENTER);return p; }
    static JButton btn(String t, Color bg) { JButton b=new JButton(t);b.setBackground(bg);b.setForeground(Color.WHITE);b.setFont(new Font("SansSerif",Font.BOLD,12));b.setFocusPainted(false);b.setBorderPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b; }
}
