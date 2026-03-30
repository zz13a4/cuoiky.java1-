import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.HibernateUtil;

public class App extends Application {
    
    @Override
    public void start(Stage primaryStage) throws Exception {
      // Đường dẫn này sẽ tìm vào src/main/resources/view/login.fxml
Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
        primaryStage.setTitle("Phần mềm quản lý quán Cafe");
primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }
    
    @Override
    public void stop() throws Exception {
        HibernateUtil.shutdown();
        super.stop();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}