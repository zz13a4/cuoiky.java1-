package dao;

import entity.Bill;
import entity.Tables;
import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BillDAO {
    
    public Bill findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Bill.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Bill: " + e.getMessage());
            return null;
        }
    }
    
    public Bill findByCode(String billCode) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Bill> query = session.createQuery(
                "FROM Bill WHERE billCode = :billCode", Bill.class);
            query.setParameter("billCode", billCode);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByCode: " + e.getMessage());
            return null;
        }
    }
    
    public List<Bill> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Bill ORDER BY id DESC", Bill.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll Bill: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<Bill> findByTable(Tables table) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Bill> query = session.createQuery(
                "FROM Bill WHERE table = :table ORDER BY id DESC", Bill.class);
            query.setParameter("table", table);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByTable: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<Bill> findByUser(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Bill> query = session.createQuery(
                "FROM Bill WHERE user = :user ORDER BY id DESC", Bill.class);
            query.setParameter("user", user);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByUser: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<Bill> findByDateRange(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Bill> query = session.createQuery(
                "FROM Bill WHERE createdAt BETWEEN :startDate AND :endDate ORDER BY id DESC", 
                Bill.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByDateRange: " + e.getMessage());
            return List.of();
        }
    }
    
    public Bill findPendingBillByTable(Tables table) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Bill> query = session.createQuery(
                "FROM Bill WHERE table = :table AND status = :status ORDER BY id DESC", 
                Bill.class);
            query.setParameter("table", table);
            query.setParameter("status", Bill.BillStatus.PENDING);
            query.setMaxResults(1);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findPendingBillByTable: " + e.getMessage());
            return null;
        }
    }
    
    public void save(Bill bill) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu hóa đơn: " + bill.getBillCode());
            session.persist(bill);
            transaction.commit();
            System.out.println("✓ Đã lưu hóa đơn thành công: " + bill.getBillCode());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu hóa đơn: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu hóa đơn: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Bill bill) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(bill);
            transaction.commit();
            System.out.println("✓ Đã cập nhật hóa đơn: " + bill.getBillCode());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật hóa đơn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public double getTotalRevenue(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Sử dụng Native SQL để tránh lỗi
            String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE status = 'COMPLETED' AND created_at BETWEEN :startDate AND :endDate";
            Query<Double> query = session.createNativeQuery(sql, Double.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            Double result = query.uniqueResult();
            return result != null ? result : 0;
        } catch (Exception e) {
            System.err.println("Lỗi getTotalRevenue: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    public List<Object[]> getTopProducts(Date startDate, Date endDate, int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT p.name, SUM(bd.quantity) as totalQuantity, SUM(bd.price * bd.quantity) as totalRevenue " +
                        "FROM bill_details bd " +
                        "JOIN products p ON bd.product_id = p.id " +
                        "JOIN bills b ON bd.bill_id = b.id " +
                        "WHERE b.status = 'COMPLETED' AND b.created_at BETWEEN :startDate AND :endDate " +
                        "GROUP BY p.id, p.name " +
                        "ORDER BY totalQuantity DESC " +
                        "LIMIT :limit";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            query.setParameter("limit", limit);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi getTopProducts: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Lấy doanh thu theo từng ngày trong khoảng thời gian
     */
    public List<Object[]> getDailyRevenue(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT DATE(created_at) as date, COALESCE(SUM(total_amount), 0) as revenue " +
                         "FROM bills " +
                         "WHERE status = 'COMPLETED' AND created_at BETWEEN :startDate AND :endDate " +
                         "GROUP BY DATE(created_at) " +
                         "ORDER BY date ASC";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            
            List<Object[]> results = query.list();
            System.out.println("getDailyRevenue: Tìm thấy " + results.size() + " ngày có dữ liệu");
            
            for (Object[] row : results) {
                System.out.println("  Ngày: " + row[0] + ", Doanh thu: " + row[1]);
            }
            
            return results;
        } catch (Exception e) {
            System.err.println("Lỗi getDailyRevenue: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Lấy doanh thu theo danh mục sản phẩm
     */
    public List<Object[]> getRevenueByCategory(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT c.name, COALESCE(SUM(bd.price * bd.quantity), 0) as revenue " +
                         "FROM bill_details bd " +
                         "JOIN products p ON bd.product_id = p.id " +
                         "JOIN categories c ON p.category_id = c.id " +
                         "JOIN bills b ON bd.bill_id = b.id " +
                         "WHERE b.status = 'COMPLETED' AND b.created_at BETWEEN :startDate AND :endDate " +
                         "GROUP BY c.id, c.name " +
                         "ORDER BY revenue DESC";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            
            List<Object[]> results = query.list();
            System.out.println("getRevenueByCategory: Tìm thấy " + results.size() + " danh mục có doanh thu");
            
            for (Object[] row : results) {
                System.out.println("  Danh mục: " + row[0] + ", Doanh thu: " + row[1]);
            }
            
            return results;
        } catch (Exception e) {
            System.err.println("Lỗi getRevenueByCategory: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Lấy doanh thu theo từng tháng
     */
    public List<Object[]> getMonthlyRevenue(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT YEAR(created_at) as year, MONTH(created_at) as month, COALESCE(SUM(total_amount), 0) as revenue " +
                         "FROM bills " +
                         "WHERE status = 'COMPLETED' AND created_at BETWEEN :startDate AND :endDate " +
                         "GROUP BY YEAR(created_at), MONTH(created_at) " +
                         "ORDER BY year ASC, month ASC";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi getMonthlyRevenue: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}