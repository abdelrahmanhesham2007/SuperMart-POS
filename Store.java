import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;

public class Store {
    static final String DIR  = System.getProperty("user.home") + "/.pos/";
    static final String ITEMS = DIR + "items.csv";
    static final String SALES = DIR + "sales.csv";
    static int nextId = 1;

    static void init() {
        new File(DIR).mkdirs();
        if (!new File(ITEMS).exists()) {
            write(ITEMS, "id,name,category,price,qty");
            String[][] seed = {{"Apple","Food","0.99","100"},{"Bread","Food","2.49","80"},
                {"Milk","Food","1.79","60"},{"Cola","Beverages","2.29","90"},
                {"Water","Beverages","0.99","200"},{"Juice","Beverages","3.49","50"},
                {"Laptop","Electronics","799.99","10"},{"USB Cable","Electronics","9.99","40"},
                {"Shampoo","Personal Care","5.99","70"},{"Toothpaste","Personal Care","3.29","85"},
                {"Notebook","Stationery","1.99","60"},{"Pen Pack","Stationery","3.49","45"}};
            for (String[] r : seed) append(ITEMS, (nextId++) + "," + r[0] + "," + r[1] + "," + r[2] + "," + r[3]);
        } else {
            List<String[]> rows = readRows(ITEMS);
            if (!rows.isEmpty()) nextId = rows.stream().mapToInt(r -> num(r[0])).max().getAsInt() + 1;
        }
        if (!new File(SALES).exists()) write(SALES, "date,item,qty,subtotal");
    }

    static List<Item> allItems() {
        return readRows(ITEMS).stream().map(r -> new Item(num(r[0]),r[1],r[2],dbl(r[3]),num(r[4]))).collect(Collectors.toList());
    }

    static List<Item> search(String q) {
        return allItems().stream().filter(i -> i.name.toLowerCase().contains(q.toLowerCase()) || (""+i.id).equals(q)).collect(Collectors.toList());
    }

    static void saveItem(Item item) {
        List<String[]> rows = readRows(ITEMS);
        boolean found = false;
        for (String[] r : rows) if (num(r[0]) == item.id) { r[1]=item.name; r[2]=item.category; r[3]=String.format("%.2f",item.price); r[4]=""+item.quantity; found=true; }
        if (!found) { item.id = nextId++; append(ITEMS, item.id+","+item.name+","+item.category+","+String.format("%.2f",item.price)+","+item.quantity); return; }
        rewrite(ITEMS, "id,name,category,price,qty", rows);
    }

    static void restock(int id, int qty) {
        List<String[]> rows = readRows(ITEMS);
        for (String[] r : rows) if (num(r[0]) == id) r[4] = "" + (num(r[4]) + qty);
        rewrite(ITEMS, "id,name,category,price,qty", rows);
    }

    static boolean sell(int id, int qty) {
        List<String[]> rows = readRows(ITEMS);
        for (String[] r : rows) { if (num(r[0])==id) { int cur=num(r[4]); if(cur<qty) return false; r[4]=""+(cur-qty); } }
        rewrite(ITEMS, "id,name,category,price,qty", rows);
        return true;
    }

    static void recordSale(String itemName, int qty, double subtotal) {
        append(SALES, LocalDate.now()+","+itemName+","+qty+","+String.format("%.2f",subtotal));
    }

    static double todayRevenue() { String t=LocalDate.now().toString(); return readRows(SALES).stream().filter(r->r[0].equals(t)).mapToDouble(r->dbl(r[3])).sum(); }
    static int todayTx()         { String t=LocalDate.now().toString(); return (int)readRows(SALES).stream().filter(r->r[0].equals(t)).count(); }
    static int todayItems()      { String t=LocalDate.now().toString(); return readRows(SALES).stream().filter(r->r[0].equals(t)).mapToInt(r->num(r[2])).sum(); }

    // --- file helpers ---
    static List<String[]> readRows(String f) {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) { br.readLine(); String l; while((l=br.readLine())!=null) if(!l.isBlank()) rows.add(l.split(",",-1)); } catch (IOException ignored) {}
        return rows;
    }
    static void write(String f, String header)  { try (PrintWriter pw=new PrintWriter(new FileWriter(f,false))) { pw.println(header); } catch(IOException e){e.printStackTrace();} }
    static void append(String f, String row)    { try (PrintWriter pw=new PrintWriter(new FileWriter(f,true)))  { pw.println(row); }    catch(IOException e){e.printStackTrace();} }
    static void rewrite(String f, String h, List<String[]> rows) { try(PrintWriter pw=new PrintWriter(new FileWriter(f,false))){ pw.println(h); for(String[] r:rows) pw.println(String.join(",",r)); } catch(IOException e){e.printStackTrace();} }
    static int    num(String s) { try{return Integer.parseInt(s.trim());}catch(Exception e){return 0;} }
    static double dbl(String s) { try{return Double.parseDouble(s.trim());}catch(Exception e){return 0;} }
}
