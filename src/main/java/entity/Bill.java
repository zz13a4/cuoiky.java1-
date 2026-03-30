package entity;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "bills")
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "bill_code", unique = true, nullable = false, length = 50)
    private String billCode;
    
    @ManyToOne
    @JoinColumn(name = "table_id")
    private Tables table;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(name = "customer_name", length = 100)
    private String customerName;
    
    @Column(name = "customer_phone", length = 15)
    private String customerPhone;
    
    @Column(name = "subtotal")
    private double subtotal;
    
    @Column(name = "discount_amount")
    private double discountAmount;
    
    @ManyToOne
    @JoinColumn(name = "promotion_id")
    private Promotion promotion;
    
    @Column(name = "total_amount")
    private double totalAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private BillStatus status;
    
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "completed_at")
    private Date completedAt;
    
    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<BillDetail> details;
    
    public enum PaymentMethod {
        CASH, CARD, TRANSFER
    }
    
    public enum BillStatus {
        PENDING, COMPLETED, CANCELLED
    }
    
    public Bill() {
        this.createdAt = new Date();
        this.status = BillStatus.PENDING;
    }
    
    public void calculateTotal() {
        this.subtotal = 0;
        if (details != null) {
            for (BillDetail detail : details) {
                this.subtotal += detail.getPrice() * detail.getQuantity();
            }
        }
        this.totalAmount = this.subtotal - this.discountAmount;
    }
    
    public String getPaymentMethodText() {
        switch(paymentMethod) {
            case CASH: return "Tiền mặt";
            case CARD: return "Thẻ";
            case TRANSFER: return "Chuyển khoản";
            default: return "Không xác định";
        }
    }
    
    public String getStatusText() {
        switch(status) {
            case PENDING: return "Chờ thanh toán";
            case COMPLETED: return "Đã thanh toán";
            case CANCELLED: return "Đã hủy";
            default: return "Không xác định";
        }
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getBillCode() { return billCode; }
    public void setBillCode(String billCode) { this.billCode = billCode; }
    
    public Tables getTable() { return table; }
    public void setTable(Tables table) { this.table = table; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    
    public Promotion getPromotion() { return promotion; }
    public void setPromotion(Promotion promotion) { this.promotion = promotion; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public BillStatus getStatus() { return status; }
    public void setStatus(BillStatus status) { this.status = status; }
    
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getCompletedAt() { return completedAt; }
    public void setCompletedAt(Date completedAt) { this.completedAt = completedAt; }
    
    public List<BillDetail> getDetails() { return details; }
    public void setDetails(List<BillDetail> details) { this.details = details; }
}