package dao;

import entity.Ingredient;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.List;

public class IngredientDAO {
    
    public Ingredient findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Ingredient.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Ingredient: " + e.getMessage());
            return null;
        }
    }
    
    public Ingredient findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ingredient> query = session.createQuery(
                "FROM Ingredient WHERE code = :code", Ingredient.class);
            query.setParameter("code", code);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByCode: " + e.getMessage());
            return null;
        }
    }
    
    public List<Ingredient> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Ingredient ORDER BY name", Ingredient.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll Ingredient: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<Ingredient> findLowStock() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Ingredient> query = session.createQuery(
                "FROM Ingredient WHERE quantity <= minQuantity ORDER BY name", Ingredient.class);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findLowStock: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(Ingredient ingredient) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu nguyên liệu: " + ingredient.getCode() + " - " + ingredient.getName());
            session.persist(ingredient);
            transaction.commit();
            System.out.println("✓ Đã lưu nguyên liệu thành công: " + ingredient.getCode() + " - " + ingredient.getName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu nguyên liệu: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu nguyên liệu: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Ingredient ingredient) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(ingredient);
            transaction.commit();
            System.out.println("✓ Đã cập nhật nguyên liệu: " + ingredient.getCode() + " - " + ingredient.getName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật nguyên liệu: " + e.getMessage());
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
            Ingredient ingredient = session.get(Ingredient.class, id);
            if (ingredient != null) {
                session.remove(ingredient);
                System.out.println("✓ Đã xóa nguyên liệu: " + ingredient.getCode() + " - " + ingredient.getName());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa nguyên liệu: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}