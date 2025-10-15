import dao.OrderDAO;
import dao.ProductDAO;
import model.Cart;
import model.Product;
import payment.*;
import utils.InvoiceGenerator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Main {
    private static ProductDAO productDAO = new ProductDAO();
    private static OrderDAO orderDAO = new OrderDAO();
    private static Cart cart = Cart.getInstance();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Welcome to E-Commerce Cart Simulator");
        System.out.println("Promoting SDG 12: Responsible Consumption and Production\n");
        boolean running = true;
        while (running) {
            displayMenu();
            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        listProducts();
                        break;
                    case 2:
                        addToCart();
                        break;
                    case 3:
                        removeFromCart();
                        break;
                    case 4:
                        viewCart();
                        break;
                    case 5:
                        makePayment();
                        break;
                    case 6:
                        viewOrderHistory();
                        break;
                    case 7:
                        running = false;
                        System.out.println("Thank you for using our service. Shop responsibly!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("1. List Products");
        System.out.println("2. Add to Cart");
        System.out.println("3. Remove from Cart");
        System.out.println("4. View Cart");
        System.out.println("5. Make Payment");
        System.out.println("6. View Order History");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void listProducts() {
        ArrayList<Product> products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products available");
            return;
        }
        System.out.println("\nAvailable Products:");
        System.out.println("===================");
        for (Product p : products) {
            System.out.println("\nID: " + p.getId());
            System.out.println("Name: " + p.getName());
            System.out.println("Category: " + p.getCategory());
            System.out.println("Price: ?" + p.getPrice());
            System.out.println("Stock: " + p.getQuantity());
            System.out.println("-------------------");
        }
    }

    private static void addToCart() {
        System.out.print("Enter Product ID: ");
        try {
            int productId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine());
            if (quantity <= 0) {
                System.out.println("Quantity must be positive");
                return;
            }
            Product product = productDAO.getProductById(productId);
            if (product == null) {
                System.out.println("Product not found");
                return;
            }
            if (product.getQuantity() < quantity) {
                System.out.println("Insufficient stock. Available: " + product.getQuantity());
                return;
            }
            Product cartProduct;
            if (product.getCategory().equalsIgnoreCase("Electronics")) {
                cartProduct = new model.Electronics(product.getId(), product.getName(), 
                    product.getCategory(), product.getPrice(), quantity);
            } else {
                cartProduct = new model.Grocery(product.getId(), product.getName(), 
                    product.getCategory(), product.getPrice(), quantity);
            }
            cart.addProduct(cartProduct);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
        }
    }

    private static void removeFromCart() {
        System.out.print("Enter Product ID to remove: ");
        try {
            int productId = Integer.parseInt(scanner.nextLine());
            cart.removeProduct(productId);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
        }
    }

    private static void viewCart() {
        cart.listCartItems();
    }

    private static void makePayment() {
        if (cart.getCartItems().isEmpty()) {
            System.out.println("Cart is empty. Add products before payment.");
            return;
        }
        double total = cart.getCartTotal();
        System.out.println("Total Amount: ?" + total);
        System.out.println("\nSelect Payment Method:");
        System.out.println("1. UPI");
        System.out.println("2. Card");
        System.out.println("3. Cash on Delivery");
        System.out.print("Enter choice: ");
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            Payment payment = null;
            switch (choice) {
                case 1:
                    System.out.print("Enter UPI ID: ");
                    String upiId = scanner.nextLine();
                    payment = new UPIPayment(upiId);
                    break;
                case 2:
                    System.out.print("Enter Card Number: ");
                    String cardNumber = scanner.nextLine();
                    payment = new CardPayment(cardNumber);
                    break;
                case 3:
                    payment = new CashOnDelivery();
                    break;
                default:
                    System.out.println("Invalid payment method");
                    return;
            }
            boolean success = payment.processPayment(total);
            if (success) {
                int orderId = orderDAO.saveOrder(total, payment.getPaymentMethod());
                if (orderId > 0) {
                    InvoiceGenerator.generateInvoice(orderId, total, payment.getPaymentMethod());
                    for (Product p : cart.getCartItems()) {
                        Product dbProduct = productDAO.getProductById(p.getId());
                        if (dbProduct != null) {
                            int newStock = dbProduct.getQuantity() - p.getQuantity();
                            productDAO.updateProductStock(p.getId(), newStock);
                        }
                    }
                    cart.clearCart();
                    System.out.println("Order placed successfully! Order ID: " + orderId);
                } else {
                    System.out.println("Failed to save order");
                }
            } else {
                System.out.println("Payment failed. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input");
        }
    }

    private static void viewOrderHistory() {
        ArrayList<HashMap<String, Object>> orders = orderDAO.getOrderHistory();
        if (orders.isEmpty()) {
            System.out.println("No order history found");
            return;
        }
        System.out.println("\nOrder History:");
        System.out.println("==============");
        for (HashMap<String, Object> order : orders) {
            System.out.println("Order ID: " + order.get("id"));
            System.out.println("Amount: ?" + order.get("total_amount"));
            System.out.println("Payment Method: " + order.get("payment_method"));
            System.out.println("Date: " + order.get("date"));
            System.out.println("-------------------");
        }
    }
}


