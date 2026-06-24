public class Item {
    int id, quantity;
    String name, category;
    double price;

    Item(int id, String name, String category, double price, int quantity) {
        this.id = id; this.name = name; this.category = category;
        this.price = price; this.quantity = quantity;
    }

    public String toString() {
        return String.format("[%d] %s (%s) $%.2f  Qty:%d", id, name, category, price, quantity);
    }
}
