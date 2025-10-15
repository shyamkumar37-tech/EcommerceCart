package model;

import java.util.ArrayList;

public class Cart {
    private static Cart instance;
    private ArrayList<Product> cartItems;

    private Cart() {
        cartItems = new ArrayList<>();
    }

    public static Cart getInstance() {
        if (instance == null) {
            instance = new Cart();
        }
        return instance;
    }

    public void addProduct(Product product) {
        for (Product p : cartItems) {
            if (p.getId() == product.getId()) {
                p.setQuantity(p.getQuantity() + product.getQuantity());
                System.out.println("Updated quantity for: " + product.getName());
                return;
            }
        }
        cartItems.add(product);
        System.out.println("Added to cart: " + product.getName());
    }

    public void removeProduct(int productId) {
        cartItems.removeIf(p -> p.getId() == productId);
        System.out.println("Removed product with ID: " + productId);
    }

    public double getCartTotal() {
        double total = 0.0;
        for (Product p : cartItems) {
            total += p.getPrice() * p.getQuantity();
        }
        return total;
    }

    public void listCartItems() {
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        System.out.println("Cart Items:");
        for (Product p : cartItems) {
            System.out.println("- " + p.getName() + " | Quantity: " + p.getQuantity() + " | Price: ?" + (p.getPrice() * p.getQuantity()));
        }
        System.out.println("Total: ?" + getCartTotal());
    }

    public ArrayList<Product> getCartItems() {
        return cartItems;
    }

    public void clearCart() {
        cartItems.clear();
    }
}


