package util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            System.out.println("=== ĐANG KHỞI TẠO SESSION FACTORY ===");
            Configuration cfg = new Configuration();
            cfg.configure();
            System.out.println("✓ Đã load file hibernate.cfg.xml");
            
            SessionFactory factory = cfg.buildSessionFactory();
            System.out.println("✓ KHỞI TẠO SESSION FACTORY THÀNH CÔNG!");
            return factory;
            
        } catch (Throwable ex) {
            System.err.println("=================================================================");
            System.err.println("KHỞI TẠO SESSION FACTORY THẤT BẠI!");
            System.err.println("Lỗi: " + ex.getMessage());
            System.err.println("Nguyên nhân có thể:");
            System.err.println("1. MySQL chưa được khởi động");
            System.err.println("2. Sai thông tin kết nối trong hibernate.cfg.xml");
            System.err.println("3. Database 'cafe_management' chưa được tạo");
            System.err.println("4. Thiếu driver MySQL trong dependencies");
            System.err.println("=================================================================");
            ex.printStackTrace();
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            System.err.println("CẢNH BÁO: SessionFactory bị null!");
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            System.out.println("✓ Đã đóng SessionFactory");
        }
    }
}