package controller;

import dao.CategoryDAO;
import dao.ProductDAO;
import entity.Category;
import entity.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

public class ProductController {
    
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colCode;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, Boolean> colStatus;
    
    @FXML private TextField txtSearch;
    @FXML private ComboBox<Category> cbCategory;
    @FXML private TextField txtCode;
    @FXML private TextField txtName;
    @FXML private TextField txtPrice;
    @FXML private TextField txtCostPrice;
    @FXML private TextArea txtDescription;
    @FXML private ImageView productImage;
    @FXML private Button btnChooseImage;
    @FXML private CheckBox chkStatus;
    
    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private ObservableList<Product> productList = FXCollections.observableArrayList();
    private Product selectedProduct;
    private String imagePath;
    
    @FXML
    private void initialize() {
        try {
            System.out.println("=== ProductController Initializing ===");
            setupTable();
            setupCategoryComboBox();
            loadCategories();
            loadProducts();
            setupSearch();
            System.out.println("=== ProductController Initialized Successfully ===");
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo ProductController: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Khởi tạo thất bại: " + e.getMessage());
        }
    }
    
    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        
        colCategory.setCellValueFactory(cellData -> {
            Product product = cellData.getValue();
            if (product != null && product.getCategory() != null) {
                return new javafx.beans.property.SimpleStringProperty(product.getCategory().getName());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        colStatus.setCellFactory(column -> new TableCell<Product, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item ? "Đang bán" : "Ngừng bán");
                    setStyle(item ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
                }
            }
        });
        
        productTable.setItems(productList);
        
        productTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    selectedProduct = newVal;
                    showProductDetails(newVal);
                }
            });
    }
    
    private void setupCategoryComboBox() {
        cbCategory.setConverter(new StringConverter<Category>() {
            @Override
            public String toString(Category category) {
                if (category == null) return "";
                return category.getName();
            }
            @Override
            public Category fromString(String string) {
                return null;
            }
        });
        cbCategory.setPromptText("Chọn danh mục");
    }
    
    private void loadCategories() {
        try {
            System.out.println("Đang load danh mục...");
            List<Category> categories = categoryDAO.findAll();
            
            if (categories == null || categories.isEmpty()) {
                System.out.println("Không có danh mục, thêm mặc định...");
                addDefaultCategories();
                categories = categoryDAO.findAll();
            }
            
            ObservableList<Category> categoryItems = FXCollections.observableArrayList(categories);
            cbCategory.setItems(categoryItems);
            System.out.println("Đã load " + categoryItems.size() + " danh mục");
            
        } catch (Exception e) {
            System.err.println("Lỗi load danh mục: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải danh mục: " + e.getMessage());
        }
    }
    
    private void addDefaultCategories() {
        try {
            System.out.println("Thêm danh mục mặc định...");
            
            Category coffee = new Category();
            coffee.setName("Cà phê");
            coffee.setDescription("Các loại cà phê");
            coffee.setStatus(true);
            categoryDAO.save(coffee);
            
            Category tea = new Category();
            tea.setName("Trà");
            tea.setDescription("Các loại trà");
            tea.setStatus(true);
            categoryDAO.save(tea);
            
            Category softDrink = new Category();
            softDrink.setName("Nước ngọt");
            softDrink.setDescription("Nước có ga");
            softDrink.setStatus(true);
            categoryDAO.save(softDrink);
            
            Category smoothie = new Category();
            smoothie.setName("Sinh tố");
            smoothie.setDescription("Sinh tố trái cây");
            smoothie.setStatus(true);
            categoryDAO.save(smoothie);
            
            Category cake = new Category();
            cake.setName("Bánh ngọt");
            cake.setDescription("Các loại bánh");
            cake.setStatus(true);
            categoryDAO.save(cake);
            
            Category topping = new Category();
            topping.setName("Topping");
            topping.setDescription("Topping đồ uống");
            topping.setStatus(true);
            categoryDAO.save(topping);
            
            System.out.println("Đã thêm 6 danh mục mặc định");
        } catch (Exception e) {
            System.err.println("Lỗi thêm danh mục mặc định: " + e.getMessage());
        }
    }
    
    private void loadProducts() {
        try {
            System.out.println("Đang load sản phẩm...");
            productList.clear();
            List<Product> products = productDAO.findAll();
            
            if (products != null && !products.isEmpty()) {
                productList.addAll(products);
                System.out.println("Đã load " + products.size() + " sản phẩm");
            } else {
                System.out.println("Không có sản phẩm, thêm mẫu...");
                addSampleProducts();
                loadProducts();
            }
        } catch (Exception e) {
            System.err.println("Lỗi load sản phẩm: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể tải sản phẩm: " + e.getMessage());
        }
    }
    
    private void addSampleProducts() {
        try {
            System.out.println("Thêm sản phẩm mẫu...");
            List<Category> categories = categoryDAO.findAll();
            if (categories == null || categories.isEmpty()) return;
            
            Category coffeeCat = findCategoryByName(categories, "Cà phê");
            Category teaCat = findCategoryByName(categories, "Trà");
            Category softDrinkCat = findCategoryByName(categories, "Nước ngọt");
            
            if (coffeeCat != null) {
                Product coffee = new Product();
                coffee.setCode("SP001");
                coffee.setName("Cà phê đen");
                coffee.setPrice(25000);
                coffee.setCostPrice(15000);
                coffee.setCategory(coffeeCat);
                coffee.setStatus(true);
                productDAO.save(coffee);
                System.out.println("Đã thêm: Cà phê đen");
            }
            
            if (teaCat != null) {
                Product tea = new Product();
                tea.setCode("SP002");
                tea.setName("Trà đào");
                tea.setPrice(35000);
                tea.setCostPrice(20000);
                tea.setCategory(teaCat);
                tea.setStatus(true);
                productDAO.save(tea);
                System.out.println("Đã thêm: Trà đào");
            }
            
            if (softDrinkCat != null) {
                Product coke = new Product();
                coke.setCode("SP003");
                coke.setName("Coca Cola");
                coke.setPrice(15000);
                coke.setCostPrice(8000);
                coke.setCategory(softDrinkCat);
                coke.setStatus(true);
                productDAO.save(coke);
                System.out.println("Đã thêm: Coca Cola");
            }
        } catch (Exception e) {
            System.err.println("Lỗi thêm sản phẩm mẫu: " + e.getMessage());
        }
    }
    
    private Category findCategoryByName(List<Category> categories, String name) {
        for (Category cat : categories) {
            if (cat.getName().equals(name)) return cat;
        }
        return null;
    }
    
    private void setupSearch() {
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                if (newVal == null || newVal.trim().isEmpty()) {
                    productList.setAll(productDAO.findAll());
                } else {
                    productList.setAll(productDAO.searchByName(newVal.trim()));
                }
            } catch (Exception e) {
                System.err.println("Lỗi tìm kiếm: " + e.getMessage());
            }
        });
    }
    
    private void showProductDetails(Product product) {
        if (product == null) return;
        
        txtCode.setText(product.getCode() != null ? product.getCode() : "");
        txtName.setText(product.getName() != null ? product.getName() : "");
        txtPrice.setText(String.valueOf(product.getPrice()));
        txtCostPrice.setText(String.valueOf(product.getCostPrice()));
        txtDescription.setText(product.getDescription() != null ? product.getDescription() : "");
        chkStatus.setSelected(product.isStatus());
        
        if (product.getCategory() != null) {
            cbCategory.setValue(product.getCategory());
        } else {
            cbCategory.setValue(null);
        }
        
        loadProductImage(product);
        imagePath = product.getImage();
    }
    
    private void loadProductImage(Product product) {
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            try {
                String imagePath = product.getImage();
                Image image;
                if (imagePath.startsWith("/")) {
                    image = new Image(getClass().getResourceAsStream(imagePath));
                } else {
                    image = new Image("file:" + imagePath);
                }
                productImage.setImage(image);
            } catch (Exception e) {
                setDefaultImage();
            }
        } else {
            setDefaultImage();
        }
    }
    
    private void setDefaultImage() {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/images/default-product.png"));
            productImage.setImage(defaultImage);
        } catch (Exception e) {
            productImage.setImage(null);
        }
    }
    
    @FXML
    private void handleAdd() {
        clearForm();
        selectedProduct = null;
        txtCode.setText(generateProductCode());
        txtCode.setDisable(false);
        txtName.requestFocus();
    }
    
    @FXML
    private void handleEdit() {
        if (selectedProduct == null) {
            showAlert("Lỗi", "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }
        txtCode.setDisable(true);
    }
    
    @FXML
    private void handleDelete() {
        if (selectedProduct == null) {
            showAlert("Lỗi", "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa sản phẩm: " + selectedProduct.getName());
        confirm.setContentText("Bạn có chắc chắn muốn xóa sản phẩm này không?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                productDAO.delete(selectedProduct.getId());
                loadProducts();
                clearForm();
                showAlert("Thông báo", "Xóa sản phẩm thành công!");
            } catch (Exception e) {
                showAlert("Lỗi", "Không thể xóa sản phẩm: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            System.out.println("=== BẮT ĐẦU LƯU SẢN PHẨM ===");
            
            Product product = selectedProduct != null ? selectedProduct : new Product();
            product.setCode(txtCode.getText().trim());
            product.setName(txtName.getText().trim());
            product.setPrice(Double.parseDouble(txtPrice.getText().trim()));
            
            if (!txtCostPrice.getText().trim().isEmpty()) {
                product.setCostPrice(Double.parseDouble(txtCostPrice.getText().trim()));
            } else {
                product.setCostPrice(0);
            }
            
            Category selectedCategory = cbCategory.getValue();
            if (selectedCategory == null) {
                showAlert("Lỗi", "Vui lòng chọn danh mục!");
                return;
            }
            product.setCategory(selectedCategory);
            product.setDescription(txtDescription.getText());
            product.setStatus(chkStatus.isSelected());
            product.setImage(imagePath);
            
            if (selectedProduct == null) {
                System.out.println("Thêm mới sản phẩm: " + product.getName());
                Product existing = productDAO.findByCode(product.getCode());
                if (existing != null) {
                    showAlert("Lỗi", "Mã sản phẩm đã tồn tại!");
                    return;
                }
                productDAO.save(product);
                showAlert("Thông báo", "Thêm sản phẩm thành công!");
            } else {
                System.out.println("Cập nhật sản phẩm: " + product.getName());
                productDAO.update(product);
                showAlert("Thông báo", "Cập nhật sản phẩm thành công!");
            }
            
            loadProducts();
            clearForm();
            System.out.println("=== LƯU SẢN PHẨM THÀNH CÔNG ===");
            
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Giá tiền không hợp lệ!");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Lưu sản phẩm thất bại: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleClear() {
        clearForm();
        txtCode.setDisable(false);
    }
    
    @FXML
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn ảnh sản phẩm");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File selectedFile = fileChooser.showOpenDialog(btnChooseImage.getScene().getWindow());
        if (selectedFile != null) {
            imagePath = selectedFile.getAbsolutePath();
            Image image = new Image("file:" + imagePath);
            productImage.setImage(image);
            copyImageToResources(selectedFile);
        }
    }
    
    private void copyImageToResources(File sourceFile) {
        try {
            String fileName = sourceFile.getName();
            String projectPath = System.getProperty("user.dir");
            String destPath = projectPath + "/src/main/resources/images/products/" + fileName;
            File destFile = new File(destPath);
            destFile.getParentFile().mkdirs();
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            imagePath = "/images/products/" + fileName;
            System.out.println("Đã copy ảnh vào: " + destPath);
        } catch (Exception e) {
            System.err.println("Không thể copy ảnh: " + e.getMessage());
        }
    }
    
    private String generateProductCode() {
        return "SP" + System.currentTimeMillis();
    }
    
    private boolean validateInput() {
        if (txtCode.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Mã sản phẩm không được để trống!");
            return false;
        }
        if (txtName.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Tên sản phẩm không được để trống!");
            return false;
        }
        if (txtPrice.getText().trim().isEmpty()) {
            showAlert("Lỗi", "Giá bán không được để trống!");
            return false;
        }
        try {
            double price = Double.parseDouble(txtPrice.getText().trim());
            if (price <= 0) {
                showAlert("Lỗi", "Giá bán phải lớn hơn 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Lỗi", "Giá bán không hợp lệ!");
            return false;
        }
        if (cbCategory.getValue() == null) {
            showAlert("Lỗi", "Vui lòng chọn danh mục!");
            return false;
        }
        return true;
    }
    
    private void clearForm() {
        txtCode.clear();
        txtName.clear();
        txtPrice.clear();
        txtCostPrice.clear();
        txtDescription.clear();
        cbCategory.setValue(null);
        chkStatus.setSelected(true);
        productImage.setImage(null);
        imagePath = null;
        selectedProduct = null;
        productTable.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}