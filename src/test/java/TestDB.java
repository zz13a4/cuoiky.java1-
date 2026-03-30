
import util.HibernateUtil;
import org.hibernate.Session;
import entity.Category;
import java.util.List;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("=== TEST KẾT NỐI DATABASE ===");
        
        try {
            // Test 1: Kiểm tra SessionFactory
            System.out.println("1. Kiểm tra SessionFactory...");
            var sessionFactory = HibernateUtil.getSessionFactory();
            if (sessionFactory == null) {
                System.err.println("❌ SessionFactory NULL!");
                return;
            }
            System.out.println("✓ SessionFactory OK");
            
            // Test 2: Mở session
            System.out.println("\n2. Mở session...");
            Session session = sessionFactory.openSession();
            System.out.println("✓ Mở session thành công");
            
            // Test 3: Query thử
            System.out.println("\n3. Query thử...");
            List<Category> list = session.createQuery("FROM Category", Category.class).list();
            System.out.println("✓ Query thành công, số danh mục: " + list.size());
            
            // Test 4: Thử thêm mới Category
            System.out.println("\n4. Thử thêm mới Category...");
            org.hibernate.Transaction tx = session.beginTransaction();
            
            Category newCat = new Category();
            newCat.setName("Test Category " + System.currentTimeMillis());
            newCat.setDescription("Test thêm mới");
            newCat.setStatus(true);
            
            session.persist(newCat);
            tx.commit();
            System.out.println("✓ Thêm thành công! ID: " + newCat.getId());
            
            // Test 5: Xóa category vừa thêm
            System.out.println("\n5. Xóa category test...");
            tx = session.beginTransaction();
            session.remove(newCat);
            tx.commit();
            System.out.println("✓ Xóa thành công!");
            
            session.close();
            System.out.println("\n=== TẤT CẢ TEST ĐỀU THÀNH CÔNG ===");
            System.out.println("Kết luận: Database và Hibernate hoạt động tốt!");
            
        } catch (Exception e) {
            System.err.println("\n❌ LỖI: " + e.getMessage());
            e.printStackTrace();
            System.err.println("\nKiểm tra lại:");
            System.err.println("1. MySQL đã chạy chưa?");
            System.err.println("2. Database 'cafe_management' đã tạo chưa?");
            System.err.println("3. Username/password trong hibernate.cfg.xml đúng không?");
        } finally {
            HibernateUtil.shutdown();
        }
    }
}