package entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "ingredients")
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "code", unique = true, nullable = false, length = 50)
    private String code;
    
    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "unit", nullable = false, length = 20)
    private String unit;
    
    @Column(name = "quantity")
    private double quantity;
    
    @Column(name = "min_quantity")
    private double minQuantity;
    
    @Column(name = "price")
    private double price;
    
    @Column(name = "supplier", length = 100)
    private String supplier;
    
    @Column(name = "status")
    private boolean status = true;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;
    
    public Ingredient() {
        this.createdAt = new Date();
    }
    
    public boolean isLowStock() {
        return quantity <= minQuantity;
    }
    
    // ========== PHẦN THÊM MỚI ==========
    
    /**
     * Tính phần trăm tồn kho so với ngưỡng tối thiểu
     * @return phần trăm (0-100)
     */
    public double getStockPercent() {
        if (minQuantity <= 0) return 100;
        double percent = (quantity / minQuantity) * 100;
        return Math.min(100, Math.max(0, percent));
    }
    
    /**
     * Lấy trạng thái hiển thị
     */
    public String getStockStatusText() {
        double percent = getStockPercent();
        if (percent <= 0) return "HẾT HÀNG";
        if (percent < 30) return "SẮP HẾT";
        if (percent < 70) return "BÌNH THƯỜNG";
        return "TỐT";
    }
    
    /**
     * Lấy màu sắc cho trạng thái
     */
    public String getStockStatusColor() {
        double percent = getStockPercent();
        if (percent <= 0) return "#e74c3c";
        if (percent < 30) return "#f39c12";
        if (percent < 70) return "#3498db";
        return "#27ae60";
    }
    
    // ========== KẾT THÚC PHẦN THÊM MỚI ==========
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    
    public double getMinQuantity() { return minQuantity; }
    public void setMinQuantity(double minQuantity) { this.minQuantity = minQuantity; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}