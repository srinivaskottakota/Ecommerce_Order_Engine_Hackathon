import java.util.*;
import java.util.concurrent.*;

class Product {
    int id;
    String name;
    int stock;
    double price;

    Product(int id, String name, int stock, double price) {
        this.id = id;
        this.name = name;
        this.stock = stock;
        this.price = price;
    }
}

class LoggerService {
    static List<String> logs = new ArrayList<>();

    static void log(String msg) {
        logs.add("[" + new Date() + "] " + msg);
    }

    static void showLogs() {
        if (logs.isEmpty()) System.out.println("No logs yet");
        logs.forEach(System.out::println);
    }
}

class InventoryManager {
    Map<Integer, Product> products = new ConcurrentHashMap<>();

    synchronized boolean reserve(int pid, int qty) {
        Product p = products.get(pid);
        if (p == null || p.stock < qty) return false;
        p.stock -= qty;
        return true;
    }

    synchronized void release(int pid, int qty) {
        Product p = products.get(pid);
        if (p != null) p.stock += qty;
    }
}

class CartService {
    Map<String, Map<Integer, Integer>> carts = new ConcurrentHashMap<>();
    InventoryManager inv;

    CartService(InventoryManager inv) {
        this.inv = inv;
    }

    void add(String user, int pid, int qty) {
        if (!inv.reserve(pid, qty)) {
            System.out.println("Stock not available");
            return;
        }

        carts.putIfAbsent(user, new HashMap<>());
        carts.get(user).put(pid,
                carts.get(user).getOrDefault(pid, 0) + qty);

        LoggerService.log(user + " added product " + pid + " qty=" + qty);
    }

    Map<Integer, Integer> getCart(String user) {
        return carts.getOrDefault(user, new HashMap<>());
    }

    void clear(String user) {
        carts.remove(user);
    }
}

class PaymentService {
    Random rand = new Random();
    boolean failMode = false;

    boolean pay(double amount) {
        if (failMode) return false;
        return rand.nextInt(100) > 30;
    }
}

class FraudService {
    Map<String, List<Long>> history = new HashMap<>();

    void check(String user, double amount) {
        history.putIfAbsent(user, new ArrayList<>());
        history.get(user).add(System.currentTimeMillis());

        if (history.get(user).size() > 3)
            System.out.println("⚠ Fraud Alert: Too many orders!");

        if (amount > 5000)
            System.out.println("⚠ High-value suspicious order!");
    }
}

class EventQueue {
    Queue<String> events = new LinkedList<>();

    void add(String e) {
        events.add(e);
    }

    void process() {
        if (events.isEmpty()) {
            System.out.println("No events");
            return;
        }
        while (!events.isEmpty()) {
            System.out.println("Event: " + events.poll());
        }
    }
}

class Order {
    int id;
    Map<Integer, Integer> items;
    double total;
    String state;

    Order(int id, Map<Integer, Integer> items, double total) {
        this.id = id;
        this.items = items;
        this.total = total;
        this.state = "CREATED";
    }
}

class OrderEngine {
    int idCounter = 1;
    Map<Integer, Order> orders = new HashMap<>();

    InventoryManager inv;
    PaymentService pay;
    FraudService fraud;
    EventQueue eq;

    Set<String> idempotency = new HashSet<>();

    OrderEngine(InventoryManager inv, PaymentService pay, FraudService fraud, EventQueue eq) {
        this.inv = inv;
        this.pay = pay;
        this.fraud = fraud;
        this.eq = eq;
    }

    void place(String user, Map<Integer, Integer> cart, CartService cs) {
        if (cart.isEmpty()) {
            System.out.println("Cart empty!");
            return;
        }

        String key = user + cart.hashCode();
        if (idempotency.contains(key)) {
            System.out.println("Duplicate order prevented!");
            return;
        }

        double total = 0;

        for (int pid : cart.keySet()) {
            Product p = inv.products.get(pid);
            total += p.price * cart.get(pid);

            if (cart.get(pid) > 3) total *= 0.95;
        }

        if (total > 1000) total *= 0.9;

        fraud.check(user, total);

        Order o = new Order(idCounter++, new HashMap<>(cart), total);
        orders.put(o.id, o);
        eq.add("ORDER_CREATED");

        if (!pay.pay(total)) {
            rollback(cart);
            o.state = "FAILED";
            System.out.println("Payment failed → rollback done");
            return;
        }

        o.state = "PAID";
        cs.clear(user);
        eq.add("PAYMENT_SUCCESS");
        idempotency.add(key);

        System.out.println("Order SUCCESS ID: " + o.id);
    }

    void rollback(Map<Integer, Integer> cart) {
        for (int pid : cart.keySet()) {
            inv.release(pid, cart.get(pid));
        }
    }

    void cancel(int id) {
        Order o = orders.get(id);

        if (o == null) {
            System.out.println("Order not found!");
            return;
        }

        if (o.state.equals("CANCELLED")) {
            System.out.println("Already cancelled!");
            return;
        }

        rollback(o.items);
        o.state = "CANCELLED";
        System.out.println("Order cancelled");
    }

    void view() {
        if (orders.isEmpty()) {
            System.out.println("No orders yet");
            return;
        }

        orders.values().forEach(o ->
                System.out.println("ID:" + o.id + " Status:" + o.state + " Total:" + o.total));
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        InventoryManager inv = new InventoryManager();
        CartService cs = new CartService(inv);
        PaymentService pay = new PaymentService();
        FraudService fraud = new FraudService();
        EventQueue eq = new EventQueue();
        OrderEngine oe = new OrderEngine(inv, pay, fraud, eq);

        System.out.println("🚀 System Ready");

        while (true) {
            try {
                System.out.println("\n1.Add Product\n2.View Products\n3.Add Cart\n4.Place Order\n5.View Orders\n6.Cancel Order\n7.Logs\n8.Events\n9.Toggle Failure Mode\n0.Exit");

                int ch = sc.nextInt();

                switch (ch) {

                    case 1:
                        try {
                            int pid = sc.nextInt();
                            String name = sc.next();
                            int stock = sc.nextInt();
                            double price = sc.nextDouble();

                            if (stock < 0 || price < 0) {
                                System.out.println("Invalid values!");
                                break;
                            }

                            inv.products.put(pid, new Product(pid, name, stock, price));
                            System.out.println("Product added");
                        } catch (Exception e) {
                            System.out.println("Invalid product input!");
                            sc.nextLine();
                        }
                        break;

                    case 2:
                        inv.products.values().forEach(p ->
                                System.out.println(p.id + " " + p.name + " Stock:" + p.stock + " Price:" + p.price));
                        break;

                    case 3:
                        try {
                            String user = sc.next();
                            int pid = sc.nextInt();
                            int qty = sc.nextInt();

                            if (qty <= 0) {
                                System.out.println("Invalid quantity!");
                                break;
                            }

                            cs.add(user, pid, qty);
                        } catch (Exception e) {
                            System.out.println("Invalid cart input!");
                            sc.nextLine();
                        }
                        break;

                    case 4:
                        try {
                            String user = sc.next();
                            oe.place(user, cs.getCart(user), cs);
                        } catch (Exception e) {
                            System.out.println("Error placing order!");
                        }
                        break;

                    case 5:
                        oe.view();
                        break;

                    case 6:
                        try {
                            int id = sc.nextInt();
                            oe.cancel(id);
                        } catch (Exception e) {
                            System.out.println("Invalid order ID!");
                            sc.nextLine();
                        }
                        break;

                    case 7:
                        LoggerService.showLogs();
                        break;

                    case 8:
                        eq.process();
                        break;

                    case 9:
                        pay.failMode = !pay.failMode;
                        System.out.println("Failure Mode: " + pay.failMode);
                        break;

                    case 0:
                        System.out.println("Exiting...");
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (Exception e) {
                System.out.println("⚠ System recovered from error!");
                sc.nextLine();
            }
        }
    }
}