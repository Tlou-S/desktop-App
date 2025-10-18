package za.ac.cput.culture.main.model;

/**
 * Product model class representing clothing items
 */
public class Product {

    private int productId;
    private String name;
    private String description;
    private double price;
    private String brand;
    private String category; // Men, Women
    private String style; // casual, formal, athletic
    private String size;
    private String color;
    private String material;
    private int stockQuantity;
    private String imageUrl;
    private boolean isAvailable;

    private String imageName;
    
    

public String getImageName() {
    return imageName;
}

public void setImageName(String imageName) {
    this.imageName = imageName;
}

    
    
    // Constructors
    public Product() {
    }

    public Product(String name, String description, double price, String brand,
            String category, String style, String size, String color) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.brand = brand;
        this.category = category;
        this.style = style;
        this.size = size;
        this.color = color;
        this.isAvailable = true;
    }

    // Getters and Setters
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.isAvailable = stockQuantity > 0;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getFormattedPrice() {
        return String.format("R%.2f", price);
    }

    @Override
    public String toString() {
        return "Product{"
                + "productId=" + productId
                + ", name='" + name + '\''
                + ", brand='" + brand + '\''
                + ", price=" + price
                + ", style='" + style + '\''
                + ", size='" + size + '\''
                + ", color='" + color + '\''
                + '}';
    }
}
