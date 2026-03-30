package dao;

import entity.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.List;

public class UserDAO {
    
    public User findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery(
                "FROM User WHERE username = :username", User.class);
            query.setParameter("username", username);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByUsername: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public User findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(User.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById: " + e.getMessage());
            return null;
        }
    }
    
    public List<User> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM User ORDER BY id", User.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<User> findByRole(User.UserRole role) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<User> query = session.createQuery(
                "FROM User WHERE role = :role ORDER BY id", User.class);
            query.setParameter("role", role);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByRole: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(User user) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu user: " + user.getUsername());
            session.persist(user);
            transaction.commit();
            System.out.println("✓ Đã lưu user thành công: " + user.getUsername());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu user: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu user: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(User user) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(user);
            transaction.commit();
            System.out.println("✓ Đã cập nhật user: " + user.getUsername());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật user: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể cập nhật user: " + e.getMessage(), e);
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
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
                System.out.println("✓ Đã xóa user: " + user.getUsername());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa user: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public boolean authenticate(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.isStatus()) {
            return org.mindrot.jbcrypt.BCrypt.checkpw(password, user.getPassword());
        }
        return false;
    }
}