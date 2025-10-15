package dao;

import model.Electronics;
import model.Grocery;
import model.Product;
import utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;

public class ProductDAO {

    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                Product product;
                if (category.equalsIgnoreCase("Electronics")) {
                    product = new Electronics(id, name, category, price, quantity);
                } else {
                    product = new Grocery(id, name, category, price, quantity);
                }
                products.add(product);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return products;
    }

    public Product getProductById(int productId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM products WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                if (category.equalsIgnoreCase("Electronics")) {
                    return new Electronics(productId, name, category, price, quantity);
                } else {
                    return new Grocery(productId, name, category, price, quantity);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching product: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return null;
    }

    public void updateProductStock(int productId, int newQuantity) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "UPDATE products SET quantity = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, productId);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Stock updated for product ID: " + productId);
            }
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
}


