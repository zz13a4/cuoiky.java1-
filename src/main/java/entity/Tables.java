package entity;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "tables")
public class Tables {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "table_number", unique = true, nullable = false)
    private int tableNumber;
    
    @Column(name = "capacity")
    private int capacity = 4;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TableStatus status;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;
    
    @OneToMany(mappedBy = "table")
    private List<Bill> bills;
    
    public enum TableStatus {
        TRONG, DANG_SU_DUNG, DA_DAT, BAO_TRI
    }
    
    public Tables() {
        this.status = TableStatus.TRONG;
        this.createdAt = new Date();
    }
    
    public Tables(int tableNumber, int capacity) {
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = TableStatus.TRONG;
        this.createdAt = new Date();
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    
    public TableStatus getStatus() { return status; }
    public void setStatus(TableStatus status) { this.status = status; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public List<Bill> getBills() { return bills; }
    public void setBills(List<Bill> bills) { this.bills = bills; }
    
    public String getStatusText() {
        switch(status) {
            case TRONG: return "Trống";
            case DANG_SU_DUNG: return "Đang sử dụng";
            case DA_DAT: return "Đã đặt";
            case BAO_TRI: return "Bảo trì";
            default: return "Không xác định";
        }
    }
    
    @Override
    public String toString() {
        return "Bàn " + tableNumber + " - " + getStatusText();
    }
}