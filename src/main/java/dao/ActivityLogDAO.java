package dao;

import entity.ActivityLog;
import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.Date;
import java.util.List;

public class ActivityLogDAO {
    
    public ActivityLog findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(ActivityLog.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById ActivityLog: " + e.getMessage());
            return null;
        }
    }
    
    public List<ActivityLog> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM ActivityLog ORDER BY id DESC", ActivityLog.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll ActivityLog: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<ActivityLog> findByUser(User user) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<ActivityLog> query = session.createQuery(
                "FROM ActivityLog WHERE user = :user ORDER BY id DESC", ActivityLog.class);
            query.setParameter("user", user);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByUser: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<ActivityLog> findByDateRange(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<ActivityLog> query = session.createQuery(
                "FROM ActivityLog WHERE createdAt BETWEEN :startDate AND :endDate ORDER BY id DESC", 
                ActivityLog.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByDateRange: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(ActivityLog log) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu log: " + log.getAction());
            session.persist(log);
            transaction.commit();
            System.out.println("✓ Đã lưu log thành công");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu log: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}