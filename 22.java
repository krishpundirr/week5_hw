import java.time.LocalDateTime;
import java.util.*;

// ---------------- Immutable Product ----------------
final class Product {
    private final String productId, name, category, manufacturer;
    private final double basePrice, weight;
    private final String[] features;
    private final Map<String,String> specifications;

    private Product(String productId, String name, String category, String manufacturer,
                    double basePrice, double weight, String[] features, Map<String,String> specs) {
        if (basePrice < 0 || weight < 0) throw new IllegalArgumentException("Invalid values");
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.manufacturer = manufacturer;
        this.basePrice = basePrice;
        this.weight = weight;
        this.features = Arrays.copyOf(features, features.length);
        this.specifications = Collections.unmodifiableMap(new HashMap<>(specs));
    }

    public static Product createElectronics(String id, String name, double price, double weight) {
        return new Product(id, name, "Electronics", "Generic",
                price, weight, new String[]{"Warranty"}, Map.of("Voltage","220V"));
    }
    public static Product createClothing(String id, String name, double price, double weight) {
        return new Product(id, name, "Clothing", "BrandX",
                price, weight, new String[]{"Washable"}, Map.of("Size","M"));
    }
    public static Product createBooks(String id, String name, double price, double weight) {
        return new Product(id, name, "Books", "PublisherY",
                price, weight, new String[]{"Paperback"}, Map.of("Pages","300"));
    }

    public String getProductId() { return productId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getManufacturer() { return manufacturer; }
    public double getBasePrice() { return basePrice; }
    public double getWeight() { return weight; }
    public String[] getFeatures() { return Arrays.copyOf(features, features.length); }
    public Map<String,String> getSpecifications() { return specifications; }

    public final double calculateTax(String region) {
        return switch(region.toLowerCase()) {
            case "us" -> basePrice * 0.07;
            case "eu" -> basePrice * 0.20;
            default -> basePrice * 0.10;
        };
    }

    @Override
    public String toString() {
        return name + " ("+category+") - $" + basePrice;
    }
}

// ---------------- Customer ----------------
class Customer {
    private final String customerId, email, accountCreationDate;
    private String name, phoneNumber, preferredLanguage;

    public Customer(String id, String email, String name) {
        this.customerId = id;
        this.email = email;
        this.name = name;
        this.accountCreationDate = LocalDateTime.now().toString();
    }

    String getCreditRating() { return "Good"; } // package-private
    public String getPublicProfile() {
        return "Customer: " + name + " (" + preferredLanguage + ")";
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    @Override
    public String toString() {
        return "Customer[id=" + customerId + ", email=" + email + ", since=" + accountCreationDate + "]";
    }
}

// ---------------- Shopping Cart ----------------
class ShoppingCart {
    private final String cartId, customerId;
    private final List<Product> items = new ArrayList<>();
    private double totalAmount;
    private int itemCount;

    public ShoppingCart(String cartId, String customerId) {
        this.cartId = cartId;
        this.customerId = customerId;
    }

    public boolean addItem(Object product, int quantity) {
        if (product instanceof Product p) {
            for (int i=0;i<quantity;i++) items.add(p);
            recalc();
            return true;
        }
        return false;
    }

    private void recalc() {
        totalAmount = items.stream().mapToDouble(Product::getBasePrice).sum() - calculateDiscount();
        itemCount = items.size();
    }

    private double calculateDiscount() {
        return itemCount > 5 ? totalAmount * 0.10 : 0.0;
    }

    String getCartSummary() { return "Cart " + cartId + " with " + itemCount + " items"; }

    @Override
    public String toString() {
        return getCartSummary() + " Total: $" + totalAmount;
    }
}

// ---------------- Orders ----------------
class Order {
    private final String orderId;
    private final LocalDateTime orderTime;

    public Order() {
        this.orderId = UUID.randomUUID().toString();
        this.orderTime = LocalDateTime.now();
    }
    public String getOrderId() { return orderId; }
    public LocalDateTime getOrderTime() { return orderTime; }
}

class PaymentProcessor {
    private final String processorId, securityKey;
    public PaymentProcessor(String id, String key) { this.processorId=id; this.securityKey=key; }
    public boolean processPayment(double amount) { return amount > 0; }
}

class ShippingCalculator {
    private final Map<String, Double> shippingRates;
    public ShippingCalculator(Map<String, Double> rates) { this.shippingRates = new HashMap<>(rates); }
    public double calculate(String region, double weight) {
        return shippingRates.getOrDefault(region, 10.0) * weight;
    }
}

// ---------------- E-Commerce System ----------------
final class ECommerceSystem {
    private static final Map<String,Object> productCatalog = new HashMap<>();

    public static boolean processOrder(Object order, Object customer) {
        return order instanceof Order && customer instanceof Customer;
    }
    public static void addProduct(Product p) { productCatalog.put(p.getProductId(), p); }
    public static List<Object> getCatalog() { return new ArrayList<>(productCatalog.values()); }
}

// ---------------- Demo ----------------
class Demo {
    public static void main(String[] args) {
        Product phone = Product.createElectronics("P1","Smartphone",999,0.5);
        Customer c1 = new Customer("C1","alice@mail.com","Alice");
        c1.setPreferredLanguage("English");

        ShoppingCart cart = new ShoppingCart("CART1",c1.toString());
        cart.addItem(phone,2);

        Order order = new Order();
        PaymentProcessor pay = new PaymentProcessor("PAY1","secureKey");
        ShippingCalculator ship = new ShippingCalculator(Map.of("us",5.0,"eu",8.0));

        ECommerceSystem.addProduct(phone);
        boolean processed = ECommerceSystem.processOrder(order,c1);

        System.out.println(phone);
        System.out.println(c1.getPublicProfile());
        System.out.println(cart);
        System.out.println("Order processed: "+processed);
        System.out.println("Shipping: $"+ship.calculate("us",phone.getWeight()));
    }
}
