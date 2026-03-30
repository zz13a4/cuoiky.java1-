package dao;

import entity.Tables;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.List;

public class TableDAO {
    
    public Tables findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Tables.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Table: " + e.getMessage());
            return null;
        }
    }
    
    public Tables findByNumber(int tableNumber) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tables> query = session.createQuery(
                "FROM Tables WHERE tableNumber = :tableNumber", Tables.class);
            query.setParameter("tableNumber", tableNumber);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByNumber: " + e.getMessage());
            return null;
        }
    }
    
    public List<Tables> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Tables ORDER BY tableNumber", Tables.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll Table: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<Tables> findByStatus(Tables.TableStatus status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Tables> query = session.createQuery(
                "FROM Tables WHERE status = :status ORDER BY tableNumber", Tables.class);
            query.setParameter("status", status);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByStatus: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(Tables table) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu bàn: " + table.getTableNumber());
            session.persist(table);
            transaction.commit();
            System.out.println("✓ Đã lưu bàn thành công: " + table.getTableNumber());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu bàn: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu bàn: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Tables table) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(table);
            transaction.commit();
            System.out.println("✓ Đã cập nhật bàn: " + table.getTableNumber());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật bàn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void delete(int id) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            Tables table = session.get(Tables.class, id);
            if (table != null) {
                session.remove(table);
                System.out.println("✓ Đã xóa bàn: " + table.getTableNumber());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa bàn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void updateStatus(int tableId, Tables.TableStatus status) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            Tables table = session.get(Tables.class, tableId);
            if (table != null) {
                table.setStatus(status);
                session.merge(table);
                System.out.println("✓ Đã cập nhật trạng thái bàn " + table.getTableNumber() + " thành: " + status);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật trạng thái bàn: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}