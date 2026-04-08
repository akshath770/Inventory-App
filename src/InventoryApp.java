import java.util.Scanner;
public class InventoryApp {
    // ── Storage (parallel arrays) ──────────────────────────────────────────────
    static int[]    ids        = new int[100];
    static String[] names      = new String[100];
    static double[] prices     = new double[100];
    static int[]    quantities = new int[100];
    static String[] categories = new String[100];
    static int count  = 0;  // total products stored
    static int nextId = 1;  // auto-increment ID
    static final int LOW_STOCK_LIMIT = 5;
    static Scanner sc = new Scanner(System.in);
    // ── Main Menu ──────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        int choice;
        do {
            System.out.println("\n====== INVENTORY MANAGEMENT ======");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product");
            System.out.println("3. Delete Product");
            System.out.println("4. View All Products");
            System.out.println("5. Search Product");
            System.out.println("6. Manage Stock (IN / OUT)");
            System.out.println("7. Check Low Stock");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine());
            if      (choice == 1) addProduct();
            else if (choice == 2) updateProduct();
            else if (choice == 3) deleteProduct();
            else if (choice == 4) viewProducts();
            else if (choice == 5) searchProduct();
            else if (choice == 6) manageStock();
            else if (choice == 7) checkLowStock();
            else if (choice == 0) System.out.println("Goodbye!");
            else                  System.out.println("Invalid choice!");
        } while (choice != 0);
    }
    // ── 1. Add Product ─────────────────────────────────────────────────────────
    static void addProduct() {
        if (count == 100) { System.out.println("Storage full!"); return; }
        System.out.print("Name     : "); String name  = sc.nextLine();
        System.out.print("Category : "); String cat   = sc.nextLine();
        System.out.print("Price    : "); double price = Double.parseDouble(sc.nextLine());
        System.out.print("Quantity : "); int qty      = Integer.parseInt(sc.nextLine());
        ids[count]        = nextId;
        names[count]      = name;
        categories[count] = cat;
        prices[count]     = price;
        quantities[count] = qty;
        count++;
        nextId++;
        System.out.println("Product added! ID = " + (nextId - 1));
    }
    // ── 2. Update Product ──────────────────────────────────────────────────────
    static void updateProduct() {
        System.out.print("Enter product ID to update: ");
        int id = Integer.parseInt(sc.nextLine());
        int i  = findIndex(id);
        if (i == -1) { System.out.println("Product not found!"); return; }
        System.out.println("Current: " + getRow(i));
        System.out.println("(Press Enter to keep current value)");
        System.out.print("New Name     (" + names[i]      + "): "); String name     = sc.nextLine();
        System.out.print("New Category (" + categories[i] + "): "); String cat      = sc.nextLine();
        System.out.print("New Price    (" + prices[i]     + "): "); String priceStr = sc.nextLine();
        System.out.print("New Quantity (" + quantities[i] + "): "); String qtyStr   = sc.nextLine();
        if (!name.isEmpty())     names[i]      = name;
        if (!cat.isEmpty())      categories[i] = cat;
        if (!priceStr.isEmpty()) prices[i]     = Double.parseDouble(priceStr);
        if (!qtyStr.isEmpty())   quantities[i] = Integer.parseInt(qtyStr);
        System.out.println("Product updated!");
    }
    // ── 3. Delete Product ──────────────────────────────────────────────────────
    static void deleteProduct() {
        System.out.print("Enter product ID to delete: ");
        int id = Integer.parseInt(sc.nextLine());
        int i  = findIndex(id);
        if (i == -1) { System.out.println("Product not found!"); return; }
        // Shift everything left to fill the gap
        for (int j = i; j < count - 1; j++) {
            ids[j]        = ids[j + 1];
            names[j]      = names[j + 1];
            categories[j] = categories[j + 1];
            prices[j]     = prices[j + 1];
            quantities[j] = quantities[j + 1];
        }
        count--;
        System.out.println("Product deleted!");
    }
    // ── 4. View All Products ───────────────────────────────────────────────────
    static void viewProducts() {
        if (count == 0) { System.out.println("No products found."); return; }
        System.out.println("\n-- All Products --");
        for (int i = 0; i < count; i++) {
            System.out.println(getRow(i));
        }
        System.out.println("Total: " + count);
    }
    // ── 5. Search Product ──────────────────────────────────────────────────────
    static void searchProduct() {
        System.out.print("Enter name or ID: ");
        String query = sc.nextLine().toLowerCase();
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (names[i].toLowerCase().contains(query) || String.valueOf(ids[i]).equals(query)) {
                System.out.println(getRow(i));
                found = true;
            }
        }
        if (!found) System.out.println("No product found.");
    }
    // ── 6. Manage Stock ────────────────────────────────────────────────────────
    static void manageStock() {
        System.out.print("Enter product ID: ");
        int id = Integer.parseInt(sc.nextLine());
        int i  = findIndex(id);
        if (i == -1) { System.out.println("Product not found!"); return; }
        System.out.println("Current stock of '" + names[i] + "': " + quantities[i]);
        System.out.print("Operation (IN / OUT): "); String op  = sc.nextLine().toUpperCase();
        System.out.print("Quantity            : "); int    qty = Integer.parseInt(sc.nextLine());
        if (op.equals("IN")) {
            quantities[i] += qty;
            System.out.println("Stock added. New quantity: " + quantities[i]);
        } else if (op.equals("OUT")) {
            if (qty > quantities[i]) {
                System.out.println("Not enough stock! Available: " + quantities[i]);
            } else {
                quantities[i] -= qty;
                System.out.println("Stock removed. New quantity: " + quantities[i]);
                if (quantities[i] < LOW_STOCK_LIMIT)
                    System.out.println("** LOW STOCK ALERT for '" + names[i] + "'! **");
            }
        } else {
            System.out.println("Invalid! Use IN or OUT.");
        }
    }
    // ── 7. Check Low Stock ─────────────────────────────────────────────────────
    static void checkLowStock() {
        System.out.println("\n-- Low Stock (quantity < " + LOW_STOCK_LIMIT + ") --");
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (quantities[i] < LOW_STOCK_LIMIT) {
                System.out.println(getRow(i));
                found = true;
            }
        }
        if (!found) System.out.println("All products are well stocked.");
    }
    // ── Helpers ────────────────────────────────────────────────────────────────
    static int findIndex(int id) {
        for (int i = 0; i < count; i++) {
            if (ids[i] == id) return i;
        }
        return -1; // not found
    }
    static String getRow(int i) {
        return "ID:" + ids[i] + " | " + names[i] + " | Rs." + prices[i]
             + " | Qty:" + quantities[i] + " | " + categories[i];
    }
}