package dao;

import entity.Category;
import entity.Product;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.List;

public class ProductDAO {
    
    public Product findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Product.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Product: " + e.getMessage());
            return null;
        }
    }
    
    public Product findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Product> query = session.createQuery(
                "FROM Product WHERE code = :code", Product.class);
            query.setParameter("code", code);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByCode: " + e.getMessage());
            return null;
        }
    }
    
    public List<Product> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Product ORDER BY id", Product.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll Product: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<Product> findByCategory(Category category) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Product> query = session.createQuery(
                "FROM Product WHERE category = :category ORDER BY name", Product.class);
            query.setParameter("category", category);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByCategory: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<Product> searchByName(String keyword) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Product> query = session.createQuery(
                "FROM Product WHERE name LIKE :keyword ORDER BY name", Product.class);
            query.setParameter("keyword", "%" + keyword + "%");
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi searchByName: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(Product product) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu sản phẩm: " + product.getCode() + " - " + product.getName());
            session.persist(product);
            transaction.commit();
            System.out.println("✓ Đã lưu sản phẩm thành công: " + product.getCode() + " - " + product.getName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu sản phẩm: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu sản phẩm: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Product product) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(product);
            transaction.commit();
            System.out.println("✓ Đã cập nhật sản phẩm: " + product.getCode() + " - " + product.getName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật sản phẩm: " + e.getMessage());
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
            Product product = session.get(Product.class, id);
            if (product != null) {
                session.remove(product);
                System.out.println("✓ Đã xóa sản phẩm: " + product.getCode() + " - " + product.getName());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa sản phẩm: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}