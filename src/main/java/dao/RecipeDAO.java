package dao;

import entity.Recipe;
import entity.Product;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.List;

public class RecipeDAO {
    
    public Recipe findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Recipe.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Recipe: " + e.getMessage());
            return null;
        }
    }
    
    public List<Recipe> findByProduct(Product product) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Recipe> query = session.createQuery(
                "FROM Recipe WHERE product = :product", Recipe.class);
            query.setParameter("product", product);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi findByProduct: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<Recipe> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Recipe", Recipe.class).list();
        } catch (Exception e) {
            System.err.println("Lỗi findAll Recipe: " + e.getMessage());
            return List.of();
        }
    }
    
    public void save(Recipe recipe) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu công thức: " + recipe.getProduct().getName() + " - " + recipe.getIngredient().getName());
            session.persist(recipe);
            transaction.commit();
            System.out.println("✓ Đã lưu công thức thành công");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu công thức: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Recipe recipe) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(recipe);
            transaction.commit();
            System.out.println("✓ Đã cập nhật công thức");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật công thức: " + e.getMessage());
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
            Recipe recipe = session.get(Recipe.class, id);
            if (recipe != null) {
                session.remove(recipe);
                System.out.println("✓ Đã xóa công thức");
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa công thức: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public List<Object[]> checkStockForProduct(Product product, int quantity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT i.id, i.name, i.unit, " +
                         "(r.quantity * :quantity) as required, " +
                         "i.quantity as available, " +
                         "(i.quantity - (r.quantity * :quantity)) as difference " +
                         "FROM recipes r " +
                         "JOIN ingredients i ON r.ingredient_id = i.id " +
                         "WHERE r.product_id = :productId " +
                         "HAVING difference < 0";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("productId", product.getId());
            query.setParameter("quantity", quantity);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi checkStockForProduct: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<Object[]> getRequiredIngredients(Product product, int quantity) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT i.id, i.name, i.unit, " +
                         "(r.quantity * :quantity) as required, " +
                         "i.quantity as available, " +
                         "(i.quantity - (r.quantity * :quantity)) as difference " +
                         "FROM recipes r " +
                         "JOIN ingredients i ON r.ingredient_id = i.id " +
                         "WHERE r.product_id = :productId";
            
            Query<Object[]> query = session.createNativeQuery(sql);
            query.setParameter("productId", product.getId());
            query.setParameter("quantity", quantity);
            return query.list();
        } catch (Exception e) {
            System.err.println("Lỗi getRequiredIngredients: " + e.getMessage());
            return List.of();
        }
    }
}