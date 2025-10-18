package za.ac.cput.culture.main.model;

/**
 * CartItem model class representing items in shopping cart
 */
public class CartItem {

    private int cartItemId;
    private int userId;
    private Product product;
    private int quantity;
    private double subtotal;

    // Constructors
    public CartItem() {
    }

    public CartItem(int userId, Product product, int quantity) {
        this.userId = userId;
        this.product = product;
        this.quantity = quantity;
        calculateSubtotal();
    }

    // Getters and Setters
    public int getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId) {
        this.cartItemId = cartItemId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
        calculateSubtotal();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    private void calculateSubtotal() {
        if (product != null) {
            this.subtotal = product.getPrice() * quantity;
        }
    }

    public void increaseQuantity() {
        this.quantity++;
        calculateSubtotal();
    }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            calculateSubtotal();
        }
    }

    public String getFormattedSubtotal() {
        return String.format("R%.2f", subtotal);
    }

    @Override
    public String toString() {
        return "CartItem{"
                + "product=" + (product != null ? product.getName() : "null")
                + ", quantity=" + quantity
                + ", subtotal=" + subtotal
                + '}';
    }
}
