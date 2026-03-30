package dao;

import entity.Promotion;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import util.HibernateUtil;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PromotionDAO {
    
    public Promotion findById(int id) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.get(Promotion.class, id);
        } catch (Exception e) {
            System.err.println("Lỗi findById Promotion: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public Promotion findByCode(String code) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<Promotion> query = session.createQuery(
                "FROM Promotion WHERE code = :code", Promotion.class);
            query.setParameter("code", code);
            return query.uniqueResult();
        } catch (Exception e) {
            System.err.println("Lỗi findByCode: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public List<Promotion> findAll() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            List<Promotion> result = session.createQuery("FROM Promotion ORDER BY id", Promotion.class).list();
            if (result == null) {
                return new ArrayList<>();
            }
            return result;
        } catch (Exception e) {
            System.err.println("Lỗi findAll Promotion: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public List<Promotion> findValidPromotions() {
        Session session = null;
        Date now = new Date();
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<Promotion> query = session.createQuery(
                "FROM Promotion WHERE status = true AND startDate <= :now AND endDate >= :now " +
                "AND (quantity = -1 OR usedCount < quantity) ORDER BY id", Promotion.class);
            query.setParameter("now", now);
            List<Promotion> result = query.list();
            if (result == null) {
                return new ArrayList<>();
            }
            return result;
        } catch (Exception e) {
            System.err.println("Lỗi findValidPromotions: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void save(Promotion promotion) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Đang lưu khuyến mãi: " + promotion.getCode() + " - " + promotion.getName());
            session.persist(promotion);
            transaction.commit();
            System.out.println("✓ Đã lưu khuyến mãi thành công: " + promotion.getCode());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi lưu khuyến mãi: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Không thể lưu khuyến mãi: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
    
    public void update(Promotion promotion) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            session.merge(promotion);
            transaction.commit();
            System.out.println("✓ Đã cập nhật khuyến mãi: " + promotion.getCode());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi cập nhật khuyến mãi: " + e.getMessage());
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
            Promotion promotion = session.get(Promotion.class, id);
            if (promotion != null) {
                session.remove(promotion);
                System.out.println("✓ Đã xóa khuyến mãi: " + promotion.getCode());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("❌ Lỗi khi xóa khuyến mãi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}