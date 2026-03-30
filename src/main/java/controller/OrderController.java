package controller;

import dao.*;
import entity.*;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.util.Duration;
import service.AuthService;
import service.BillService;
import util.PrintUtil;
import util.HibernateUtil;

import java.util.*;
import java.util.stream.Collectors;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class OrderController {

    @FXML
    private GridPane tableGrid;
    @FXML
    private FlowPane categoryPanel;
    @FXML
    private GridPane productGrid;
    @FXML
    private TableView<BillDetail> billTable;
    @FXML
    private TableColumn<BillDetail, String> colProduct;
    @FXML
    private TableColumn<BillDetail, Integer> colQuantity;
    @FXML
    private TableColumn<BillDetail, Double> colPrice;
    @FXML
    private TableColumn<BillDetail, Double> colTotal;
    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblDiscount;
    @FXML
    private Label lblTotal;
    @FXML
    private ComboBox<Promotion> cbPromotion;
    @FXML
    private Label lblPromotionInfo;
    @FXML
    private ComboBox<Bill.PaymentMethod> cbPaymentMethod;
    @FXML
    private TextField txtCustomerName;
    @FXML
    private TextField txtCustomerPhone;
    @FXML
    private TextArea txtNote;

    @FXML
    private Label lblWarningMessage;
    @FXML
    private Label lblInventoryStatus;
    private Timeline inventoryCheckTimer;
    private Set<Integer> outOfStockProductIds = new HashSet<>();

    private TableDAO tableDAO;
    private CategoryDAO categoryDAO;
    private ProductDAO productDAO;
    private PromotionDAO promotionDAO;
    private RecipeDAO recipeDAO;
    private BillService billService;
    private AuthService authService;

    private Tables selectedTable;
    private ObservableList<BillDetail> billDetails = FXCollections.observableArrayList();
    private List<Product> toppingList = new ArrayList<>();
    private ObservableList<Promotion> availablePromotions = FXCollections.observableArrayList();

    private BorderPane mainPane;

    public OrderController() {
        System.out.println("OrderController constructor được gọi");
    }

    @FXML
    private void initialize() {
        System.out.println("=== OrderController.initialize() BẮT ĐẦU ===");

        try {
            testDatabaseConnection();
            initializeServices();
            checkFXMLFields();
            setupBillTable();
            System.out.println("✓ setupBillTable() OK");

            loadTables();
            System.out.println("✓ loadTables() OK");

            loadCategories();
            System.out.println("✓ loadCategories() OK");

            loadToppings();
            System.out.println("✓ loadToppings() OK");

            setupPaymentMethods();
            System.out.println("✓ setupPaymentMethods() OK");

            setupPromotionComboBox();
            System.out.println("✓ setupPromotionComboBox() OK");

            setupInventoryWarning();
            startInventoryCheckTimer();

            if (tableGrid.getChildren().isEmpty()) {
                Label noDataLabel = new Label("Chưa có dữ liệu bàn. Vui lòng thêm bàn trước!");
                noDataLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
                tableGrid.add(noDataLabel, 0, 0, 4, 1);
            }

            if (categoryPanel.getChildren().isEmpty()) {
                Label noCategoryLabel = new Label("Chưa có danh mục sản phẩm!");
                noCategoryLabel.setStyle("-fx-text-fill: orange;");
                categoryPanel.getChildren().add(noCategoryLabel);
            }

            System.out.println("=== OrderController.initialize() KẾT THÚC ===");

        } catch (Exception e) {
            System.err.println("!!! LỖI NGHIÊM TRỌNG TRONG initialize:");
            e.printStackTrace();
            showErrorOnUI("Lỗi khởi tạo: " + e.getMessage());
        }
    }

    private void setupInventoryWarning() {
        if (lblWarningMessage != null) {
            lblWarningMessage.setVisible(false);
            lblWarningMessage.setManaged(false);
        }
        if (lblInventoryStatus != null) {
            lblInventoryStatus.setVisible(false);
            lblInventoryStatus.setManaged(false);
        }
    }

    private void startInventoryCheckTimer() {
        inventoryCheckTimer = new Timeline(new KeyFrame(Duration.seconds(30), event -> {
            checkAndShowInventoryWarning();
        }));
        inventoryCheckTimer.setCycleCount(Animation.INDEFINITE);
        inventoryCheckTimer.play();

        checkAndShowInventoryWarning();
    }

    private void checkAndShowInventoryWarning() {
        try {
            List<Product> outOfStockProducts = billService.getProductsOutOfStock();
            outOfStockProductIds = outOfStockProducts.stream()
                    .map(Product::getId)
                    .collect(Collectors.toSet());

            refreshProductDisplay();

        } catch (Exception e) {
            System.err.println("Lỗi kiểm tra tồn kho: " + e.getMessage());
        }
    }

    private boolean isProductAvailableForSale(Product product) {
        return !outOfStockProductIds.contains(product.getId());
    }

    private void refreshProductDisplay() {
        // Có thể refresh lại grid sản phẩm nếu cần
    }

    private void initializeServices() {
        try {
            tableDAO = new TableDAO();
            categoryDAO = new CategoryDAO();
            productDAO = new ProductDAO();
            promotionDAO = new PromotionDAO();
            recipeDAO = new RecipeDAO();
            billService = new BillService();
            authService = new AuthService();
            System.out.println("✓ Khởi tạo services thành công");
        } catch (Exception e) {
            System.err.println("Lỗi khởi tạo services: " + e.getMessage());
            throw e;
        }
    }

    private void testDatabaseConnection() {
        try {
            System.out.println("Kiểm tra kết nối database...");
            var session = HibernateUtil.getSessionFactory().openSession();
            System.out.println("✓ Kết nối database thành công");
            session.close();
        } catch (Exception e) {
            System.err.println("LỖI KẾT NỐI DATABASE:");
            e.printStackTrace();
            throw new RuntimeException("Không thể kết nối đến database", e);
        }
    }

    private void checkFXMLFields() {
        System.out.println("Kiểm tra FXML fields:");
        System.out.println("  tableGrid: " + (tableGrid != null ? "✓" : "✗ NULL"));
        System.out.println("  categoryPanel: " + (categoryPanel != null ? "✓" : "✗ NULL"));
        System.out.println("  productGrid: " + (productGrid != null ? "✓" : "✗ NULL"));
        System.out.println("  billTable: " + (billTable != null ? "✓" : "✗ NULL"));

        if (tableGrid == null || categoryPanel == null || productGrid == null || billTable == null) {
            throw new RuntimeException("Các FXML fields quan trọng bị null!");
        }
    }

    private void setupBillTable() {
        try {
            colProduct.setCellValueFactory(cellData
                    -> new javafx.beans.property.SimpleStringProperty(
                            cellData.getValue().getProduct().getName()));
            colQuantity.setCellValueFactory(cellData
                    -> new javafx.beans.property.SimpleIntegerProperty(
                            cellData.getValue().getQuantity()).asObject());
            colPrice.setCellValueFactory(cellData
                    -> new javafx.beans.property.SimpleDoubleProperty(
                            cellData.getValue().getPrice()).asObject());
            colTotal.setCellValueFactory(cellData
                    -> new javafx.beans.property.SimpleDoubleProperty(
                            cellData.getValue().getPrice() * cellData.getValue().getQuantity()).asObject());

            billTable.setItems(billDetails);
            System.out.println("✓ Đã setup bill table");
        } catch (Exception e) {
            System.err.println("Lỗi setupBillTable: " + e.getMessage());
            throw e;
        }
    }

    private void loadTables() {
        try {
            System.out.println("loadTables() - bắt đầu");
            tableGrid.getChildren().clear();

            List<Tables> tables = tableDAO.findAll();
            System.out.println("Số bàn lấy được: " + (tables != null ? tables.size() : "null"));

            if (tables == null || tables.isEmpty()) {
                System.out.println("KHÔNG CÓ DỮ LIỆU BÀN!");
                return;
            }

            int row = 0, col = 0;
            for (Tables table : tables) {
                Button btnTable = createTableButton(table);
                tableGrid.add(btnTable, col, row);

                col++;
                if (col >= 4) {
                    col = 0;
                    row++;
                }
            }
            System.out.println("loadTables() - thành công, đã thêm " + tables.size() + " bàn");

        } catch (Exception e) {
            System.err.println("LỖI TRONG loadTables:");
            e.printStackTrace();
            throw e;
        }
    }

    private Button createTableButton(Tables table) {
        Button btn = new Button("Bàn " + table.getTableNumber());
        btn.setPrefSize(100, 80);

        String style = "-fx-font-size: 14px; -fx-text-fill: white; ";
        switch (table.getStatus()) {
            case TRONG:
                style += "-fx-background-color: #27ae60;";
                break;
            case DANG_SU_DUNG:
                style += "-fx-background-color: #e67e22;";
                break;
            case DA_DAT:
                style += "-fx-background-color: #3498db;";
                break;
            case BAO_TRI:
                style += "-fx-background-color: #95a5a6;";
                break;
        }
        btn.setStyle(style);

        btn.setOnAction(e -> selectTable(table));
        return btn;
    }

    private void selectTable(Tables table) {
        this.selectedTable = table;

        Bill pendingBill = billService.getCurrentBill();
        if (pendingBill != null && pendingBill.getTable().getId() != table.getId()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Xác nhận");
            alert.setHeaderText("Bạn đang có hóa đơn tại bàn " + pendingBill.getTable().getTableNumber());
            alert.setContentText("Bạn có muốn chuyển sang bàn mới không?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                billService.cancelBill(authService.getCurrentUser());
                createNewBillForTable(table);
            }
        } else {
            createNewBillForTable(table);
        }

        showAlert("Thông báo", "Đã chọn " + table.getStatusText());
    }

    private void createNewBillForTable(Tables table) {
        billService.createNewBill(table, authService.getCurrentUser());
        billDetails.clear();
        updateTotalDisplay();
        refreshAvailablePromotions();
    }

    private void loadCategories() {
        try {
            System.out.println("loadCategories() - bắt đầu");
            categoryPanel.getChildren().clear();

            List<Category> categories = categoryDAO.findAll();
            System.out.println("Số danh mục lấy được: " + (categories != null ? categories.size() : "null"));

            if (categories == null || categories.isEmpty()) {
                System.out.println("KHÔNG CÓ DỮ LIỆU DANH MỤC!");
                return;
            }

            categoryPanel.setHgap(10);
            categoryPanel.setVgap(10);
            categoryPanel.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            for (Category category : categories) {
                if (category.getId() == 6) {
                    System.out.println("Bỏ qua danh mục Topping (ID=6) khỏi giao diện");
                    continue;
                }

                Button btnCategory = new Button(category.getName());
                btnCategory.setPrefWidth(120);
                btnCategory.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 5 10; -fx-background-radius: 5;");
                btnCategory.setOnAction(e -> loadProductsByCategory(category));
                categoryPanel.getChildren().add(btnCategory);
            }

            System.out.println("loadCategories() - thành công, đã thêm " + categoryPanel.getChildren().size() + " danh mục");

        } catch (Exception e) {
            System.err.println("LỖI TRONG loadCategories:");
            e.printStackTrace();
            throw e;
        }
    }

    private void loadToppings() {
        try {
            Category toppingCategory = categoryDAO.findById(6);
            if (toppingCategory != null) {
                toppingList = productDAO.findByCategory(toppingCategory);
                System.out.println("Đã load " + toppingList.size() + " topping");
            }
        } catch (Exception e) {
            System.err.println("Lỗi load topping: " + e.getMessage());
        }
    }

    private void loadProductsByCategory(Category category) {
        try {
            System.out.println("loadProductsByCategory: " + category.getName());
            productGrid.getChildren().clear();

            List<Product> products = productDAO.findByCategory(category);
            System.out.println("Số sản phẩm: " + products.size());

            if (products.isEmpty()) {
                Label noProductLabel = new Label("Danh mục này chưa có sản phẩm");
                productGrid.add(noProductLabel, 0, 0);
                return;
            }

            int row = 0, col = 0;
            int maxCols = 2;

            for (Product product : products) {
                if (product.isStatus()) {
                    boolean isAvailable = isProductAvailableForSale(product);
                    Button btnProduct = createProductButton(product, isAvailable);
                    productGrid.add(btnProduct, col, row);

                    col++;
                    if (col >= maxCols) {
                        col = 0;
                        row++;
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Lỗi loadProductsByCategory: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Button createProductButton(Product product, boolean isAvailable) {
        VBox vbox = new VBox(5);
        vbox.setAlignment(javafx.geometry.Pos.CENTER);
        vbox.setPrefSize(130, 160);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(70);
        imageView.setFitWidth(70);
        imageView.setPreserveRatio(true);

        loadProductImage(product, imageView);

        Label nameLabel = new Label(product.getName());
        nameLabel.setWrapText(true);
        nameLabel.setMaxWidth(120);
        nameLabel.setAlignment(javafx.geometry.Pos.CENTER);
        nameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-alignment: center;");
        nameLabel.setEllipsisString("");

        Label priceLabel = new Label(String.format("%,.0fđ", product.getPrice()));
        priceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c; -fx-font-size: 12px;");

        vbox.getChildren().addAll(imageView, nameLabel, priceLabel);

        if (!isAvailable) {
            Label outOfStockLabel = new Label("TẠM HẾT");
            outOfStockLabel.setStyle("-fx-text-fill: white; -fx-background-color: #e74c3c; -fx-padding: 2 5; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 3;");
            vbox.getChildren().add(outOfStockLabel);
        }

        Button btn = new Button();
        btn.setGraphic(vbox);
        btn.setPrefSize(140, 170);

        if (isAvailable) {
            btn.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        } else {
            btn.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #e74c3c; -fx-border-radius: 5; -fx-background-radius: 5; -fx-opacity: 0.7;");
        }
        btn.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

        btn.setOnMouseEntered(e -> {
            if (isAvailable) {
                btn.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #3498db; -fx-border-radius: 5; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 0);");
            }
        });
        btn.setOnMouseExited(e -> {
            if (isAvailable) {
                btn.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 0);");
            }
        });

        if (isAvailable) {
            btn.setOnAction(e -> addProductToBill(product));
        } else {
            btn.setOnAction(e -> showAlert("Thông báo", "Sản phẩm " + product.getName() + " tạm thời hết nguyên liệu!"));
        }

        return btn;
    }

    private void loadProductImage(Product product, ImageView imageView) {
        if (product.getImage() != null && !product.getImage().isEmpty()) {
            try {
                String imagePath = product.getImage();
                Image image;
                if (imagePath.startsWith("/")) {
                    image = new Image(getClass().getResourceAsStream(imagePath));
                } else {
                    image = new Image("file:" + imagePath);
                }
                imageView.setImage(image);
            } catch (Exception e) {
                setDefaultImage(imageView);
            }
        } else {
            setDefaultImage(imageView);
        }
    }

    private void setDefaultImage(ImageView imageView) {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/images/default-product.png"));
            imageView.setImage(defaultImage);
        } catch (Exception e) {
            // Không có ảnh mặc định
        }
    }

    private boolean isToppingProduct(Product product) {
        return product.getCategory() != null && product.getCategory().getId() == 6;
    }

    private boolean isTeaProduct(Product product) {
        return product.getCategory() != null && product.getCategory().getId() == 2;
    }

    private void addProductToBill(Product product) {
        if (selectedTable == null) {
            showAlert("Lỗi", "Vui lòng chọn bàn trước!");
            return;
        }

        if (isToppingProduct(product)) {
            showAlert("Thông báo", "Topping chỉ có thể thêm khi chọn đồ uống (Trà, Cà phê)!");
            return;
        }

        if (!isProductAvailableForSale(product)) {
            showAlert("Thông báo", "Sản phẩm " + product.getName() + " hiện đang tạm ngừng bán do thiếu nguyên liệu!");
            return;
        }

        if (billService.getCurrentBill() == null) {
            billService.createNewBill(selectedTable, authService.getCurrentUser());
            refreshAvailablePromotions();
        }

        if (isTeaProduct(product)) {
            showToppingDialog(product);
        } else {
            showQuantityDialog(product);
        }
    }

    private void showToppingDialog(Product teaProduct) {
        Dialog<List<Product>> dialog = new Dialog<>();
        dialog.setTitle("Chọn Topping");
        dialog.setHeaderText("Thêm topping cho " + teaProduct.getName());

        ListView<Product> listView = new ListView<>();
        listView.getItems().addAll(toppingList);
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        listView.setCellFactory(param -> new ListCell<Product>() {
            @Override
            protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String text = item.getName() + " - " + String.format("%,.0fđ", item.getPrice());
                    if (!isProductAvailableForSale(item)) {
                        text += " (TẠM HẾT)";
                        setStyle("-fx-text-fill: #e74c3c;");
                    } else {
                        setStyle("");
                    }
                    setText(text);
                }
            }
        });

        dialog.getDialogPane().setContent(listView);
        dialog.getDialogPane().setPrefWidth(350);
        dialog.getDialogPane().setPrefHeight(250);

        ButtonType addButtonType = new ButtonType("Thêm vào hóa đơn", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                return new ArrayList<>(listView.getSelectionModel().getSelectedItems());
            }
            return null;
        });

        Optional<List<Product>> result = dialog.showAndWait();
        result.ifPresent(selectedToppings -> {
            TextInputDialog quantityDialog = new TextInputDialog("1");
            quantityDialog.setTitle("Nhập số lượng");
            quantityDialog.setHeaderText("Số lượng " + teaProduct.getName());
            quantityDialog.setContentText("Số lượng:");

            Optional<String> quantityResult = quantityDialog.showAndWait();
            if (quantityResult.isPresent()) {
                try {
                    int teaQuantity = Integer.parseInt(quantityResult.get());
                    if (teaQuantity > 0) {
                        String teaStockError = billService.checkStockForAddProduct(teaProduct, teaQuantity);
                        if (teaStockError != null) {
                            showAlert("Cảnh báo", teaStockError);
                            return;
                        }

                        StringBuilder stockErrors = new StringBuilder();
                        for (Product topping : selectedToppings) {
                            if (!isProductAvailableForSale(topping)) {
                                stockErrors.append("Topping ").append(topping.getName()).append(" hiện đang tạm hết!\n");
                            } else {
                                String toppingStockError = billService.checkStockForAddProduct(topping, teaQuantity);
                                if (toppingStockError != null) {
                                    stockErrors.append(toppingStockError).append("\n");
                                }
                            }
                        }

                        if (stockErrors.length() > 0) {
                            showAlert("Cảnh báo", stockErrors.toString());
                            return;
                        }

                        billService.addProduct(teaProduct, teaQuantity);
                        billService.deductIngredientsForProduct(teaProduct, teaQuantity);

                        for (Product topping : selectedToppings) {
                            billService.addProduct(topping, teaQuantity);
                            billService.deductIngredientsForProduct(topping, teaQuantity);
                        }

                        refreshBillDetails();
                        refreshAvailablePromotions();
                        checkAndShowInventoryWarning();

                        String toppingNames = selectedToppings.stream()
                                .map(Product::getName)
                                .reduce((a, b) -> a + ", " + b)
                                .orElse("không có topping");

                        showAlert("Thông báo", "Đã thêm " + teaQuantity + " " + teaProduct.getName()
                                + " với topping: " + toppingNames);
                    }
                } catch (NumberFormatException e) {
                    showAlert("Lỗi", "Số lượng không hợp lệ!");
                }
            }
        });
    }

    private void showQuantityDialog(Product product) {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Nhập số lượng");
        dialog.setHeaderText("Sản phẩm: " + product.getName());
        dialog.setContentText("Số lượng:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int quantity = Integer.parseInt(result.get());
                if (quantity > 0) {
                    String stockError = billService.checkStockForAddProduct(product, quantity);
                    if (stockError != null) {
                        showAlert("Cảnh báo", stockError);
                        return;
                    }

                    billService.addProduct(product, quantity);
                    billService.deductIngredientsForProduct(product, quantity);
                    refreshBillDetails();
                    refreshAvailablePromotions();
                    checkAndShowInventoryWarning();

                    showAlert("Thông báo", "Đã thêm " + quantity + " " + product.getName());
                }
            } catch (NumberFormatException e) {
                showAlert("Lỗi", "Số lượng không hợp lệ!");
            }
        }
    }

    private void refreshBillDetails() {
        billDetails.clear();
        billDetails.addAll(billService.getTempDetails());
        updateTotalDisplay();
    }

    private void updateTotalDisplay() {
        double subtotal = 0;
        for (BillDetail detail : billDetails) {
            subtotal += detail.getPrice() * detail.getQuantity();
        }

        double discount = 0;
        if (billService.getCurrentBill() != null) {
            discount = billService.getCurrentBill().getDiscountAmount();
        }
        double total = subtotal - discount;

        lblSubtotal.setText(String.format("%,.0fđ", subtotal));
        lblDiscount.setText(String.format("%,.0fđ", discount));
        lblTotal.setText(String.format("%,.0fđ", total));
    }

    private void setupPaymentMethods() {
        cbPaymentMethod.getItems().setAll(Bill.PaymentMethod.values());
        cbPaymentMethod.setValue(Bill.PaymentMethod.CASH);
    }

    private void setupPromotionComboBox() {
        cbPromotion.setCellFactory(param -> new ListCell<Promotion>() {
            @Override
            protected void updateItem(Promotion item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String discountText = item.getDiscountType() == Promotion.DiscountType.PERCENT
                            ? String.format(" - Giảm %.0f%%", item.getDiscountValue())
                            : String.format(" - Giảm %,.0fđ", item.getDiscountValue());
                    setText(item.getCode() + " - " + item.getName() + discountText);
                }
            }
        });

        cbPromotion.setButtonCell(new ListCell<Promotion>() {
            @Override
            protected void updateItem(Promotion item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Chọn mã khuyến mãi");
                } else {
                    String discountText = item.getDiscountType() == Promotion.DiscountType.PERCENT
                            ? String.format(" - Giảm %.0f%%", item.getDiscountValue())
                            : String.format(" - Giảm %,.0fđ", item.getDiscountValue());
                    setText(item.getCode() + " - " + item.getName() + discountText);
                }
            }
        });

        cbPromotion.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                applyPromotion(newVal);
            } else {
                clearPromotion();
            }
        });
    }

    private void refreshAvailablePromotions() {
        try {
            double subtotal = 0;
            for (BillDetail detail : billDetails) {
                subtotal += detail.getPrice() * detail.getQuantity();
            }

            List<Promotion> promotions = promotionDAO.findValidPromotions();

            availablePromotions.clear();
            for (Promotion promo : promotions) {
                if (subtotal >= promo.getMinOrderAmount()) {
                    availablePromotions.add(promo);
                }
            }

            cbPromotion.setItems(availablePromotions);

            if (availablePromotions.isEmpty()) {
                lblPromotionInfo.setText("📢 Hiện không có mã khuyến mãi phù hợp");
                lblPromotionInfo.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
            } else {
                lblPromotionInfo.setText("✨ Có " + availablePromotions.size() + " mã khuyến mãi có thể áp dụng");
                lblPromotionInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12px;");
            }

        } catch (Exception e) {
            System.err.println("Lỗi refresh promotions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void applyPromotion(Promotion promotion) {
        if (promotion == null) {
            return;
        }

        try {
            double subtotal = 0;
            for (BillDetail detail : billDetails) {
                subtotal += detail.getPrice() * detail.getQuantity();
            }

            if (subtotal < promotion.getMinOrderAmount()) {
                showAlert("Thông báo",
                        "Đơn hàng tối thiểu để áp dụng mã này là "
                        + String.format("%,.0fđ", promotion.getMinOrderAmount()));
                cbPromotion.setValue(null);
                return;
            }

            double discount = promotion.calculateDiscount(subtotal);

            Bill currentBill = billService.getCurrentBill();
            if (currentBill != null) {
                currentBill.setPromotion(promotion);
                currentBill.setDiscountAmount(discount);
            }

            updateTotalDisplay();

            String discountText = promotion.getDiscountType() == Promotion.DiscountType.PERCENT
                    ? String.format("giảm %.0f%% (%,.0fđ)", promotion.getDiscountValue(), discount)
                    : String.format("giảm %,.0fđ", discount);

            lblPromotionInfo.setText("✓ Đã áp dụng: " + promotion.getCode() + " - " + discountText);
            lblPromotionInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 12px;");

        } catch (Exception e) {
            System.err.println("Lỗi áp dụng khuyến mãi: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể áp dụng mã khuyến mãi: " + e.getMessage());
        }
    }

    private void clearPromotion() {
        Bill currentBill = billService.getCurrentBill();
        if (currentBill != null) {
            currentBill.setPromotion(null);
            currentBill.setDiscountAmount(0);
            updateTotalDisplay();
        }
        lblPromotionInfo.setText("✨ Có " + availablePromotions.size() + " mã khuyến mãi có thể áp dụng");
        lblPromotionInfo.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12px;");
    }

    @FXML
    private void handleCheckout() {
        System.out.println("=== BẮT ĐẦU THANH TOÁN ===");

        if (billService.getCurrentBill() == null) {
            showAlert("Lỗi", "Không có hóa đơn nào để thanh toán!");
            return;
        }

        if (billDetails.isEmpty()) {
            showAlert("Lỗi", "Không có sản phẩm nào để thanh toán!");
            return;
        }

        Bill.PaymentMethod paymentMethod = cbPaymentMethod.getValue();
        String customerName = txtCustomerName.getText().trim();
        String customerPhone = txtCustomerPhone.getText().trim();
        String note = txtNote.getText().trim();

        if (customerName.isEmpty()) {
            customerName = "Khách lẻ";
        }

        Bill currentBill = billService.getCurrentBill();

        double subtotal = 0;
        for (BillDetail detail : billDetails) {
            subtotal += detail.getPrice() * detail.getQuantity();
        }

        double discount = 0;
        Promotion selectedPromo = cbPromotion.getValue();
        if (selectedPromo != null && subtotal >= selectedPromo.getMinOrderAmount()) {
            discount = selectedPromo.calculateDiscount(subtotal);
            currentBill.setPromotion(selectedPromo);
        } else {
            currentBill.setPromotion(null);
        }

        double total = subtotal - discount;

        currentBill.setCustomerName(customerName);
        currentBill.setCustomerPhone(customerPhone);
        currentBill.setNote(note);
        currentBill.setSubtotal(subtotal);
        currentBill.setDiscountAmount(discount);
        currentBill.setTotalAmount(total);

        if (total <= 0) {
            showAlert("Lỗi", "Số tiền thanh toán không hợp lệ!");
            return;
        }

        if (paymentMethod == Bill.PaymentMethod.CARD) {
            handleCardPayment(currentBill);
        } else {
            processPayment(paymentMethod, customerName, customerPhone, note);
        }
    }

    private void handleCardPayment(Bill bill) {
        try {
            System.out.println("=== KIỂM TRA SỐ TIỀN TRƯỚC KHI THANH TOÁN CARD ===");
            System.out.println("Bill Code: " + bill.getBillCode());
            System.out.println("Total Amount: " + bill.getTotalAmount());

            if (bill.getTotalAmount() <= 0) {
                showAlert("Lỗi", "Số tiền thanh toán không hợp lệ!");
                return;
            }

            Stage qrStage = new Stage();
            qrStage.initModality(Modality.APPLICATION_MODAL);
            qrStage.setTitle("Thanh toán bằng QR Code");
            qrStage.setResizable(false);

            VBox content = new VBox(15);
            content.setAlignment(javafx.geometry.Pos.CENTER);
            content.setPadding(new Insets(20));
            content.setStyle("-fx-background-color: white;");

            Label titleLabel = new Label("THANH TOÁN QR CODE");
            titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            Label billInfoLabel = new Label("Hóa đơn: " + bill.getBillCode());
            billInfoLabel.setStyle("-fx-font-size: 14px;");

            Label tableLabel = new Label("Bàn: " + bill.getTable().getTableNumber());
            tableLabel.setStyle("-fx-font-size: 14px;");

            Label customerLabel = new Label("Khách: " + (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty() ? bill.getCustomerName() : "Khách lẻ"));
            customerLabel.setStyle("-fx-font-size: 14px;");

            Label amountTitleLabel = new Label("SỐ TIỀN CẦN THANH TOÁN:");
            amountTitleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

            Label amountLabel = new Label(String.format("%,.0f VNĐ", bill.getTotalAmount()));
            amountLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");

            ImageView qrView = new ImageView();
            qrView.setFitWidth(200);
            qrView.setFitHeight(200);
            qrView.setPreserveRatio(true);

            try {
                java.io.InputStream inputStream = getClass().getResourceAsStream("/images/products/maqr.jpg");
                if (inputStream != null) {
                    Image qrImage = new Image(inputStream);
                    qrView.setImage(qrImage);
                    System.out.println("✅ Đã tải QR code thành công");
                } else {
                    System.out.println("⚠️ Không tìm thấy file QR code");
                    Label noQR = new Label("📱 Vui lòng quét mã QR tại quầy");
                    noQR.setStyle("-fx-font-size: 14px; -fx-text-fill: #3498db;");
                    content.getChildren().add(noQR);
                }
            } catch (Exception e) {
                System.err.println("Lỗi tải QR: " + e.getMessage());
                Label errorQR = new Label("⚠️ Lỗi tải mã QR");
                errorQR.setStyle("-fx-font-size: 14px; -fx-text-fill: #e74c3c;");
                content.getChildren().add(errorQR);
            }

            Label timerLabel = new Label("Thời gian còn lại: 05:00");
            timerLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #3498db;");

            Label statusLabel = new Label("✅ QR Code đã sẵn sàng, vui lòng quét mã");
            statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 12px;");

            Button confirmButton = new Button("XÁC NHẬN THANH TOÁN");
            confirmButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-cursor: hand;");
            confirmButton.setPrefWidth(200);

            Button cancelButton = new Button("HỦY");
            cancelButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-cursor: hand;");
            cancelButton.setPrefWidth(200);

            HBox buttonBox = new HBox(15, confirmButton, cancelButton);
            buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

            content.getChildren().addAll(titleLabel, billInfoLabel, tableLabel, customerLabel,
                    amountTitleLabel, amountLabel, qrView, timerLabel, statusLabel, buttonBox);

            Scene scene = new Scene(content);
            qrStage.setScene(scene);

            final Timeline[] countdownTimer = new Timeline[1];
            countdownTimer[0] = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
                String timeText = timerLabel.getText();
                try {
                    String[] parts = timeText.replace("Thời gian còn lại: ", "").split(":");
                    int minutes = Integer.parseInt(parts[0]);
                    int seconds = Integer.parseInt(parts[1]);

                    if (minutes == 0 && seconds == 0) {
                        countdownTimer[0].stop();
                        statusLabel.setText("⏰ Hết thời gian thanh toán!");
                        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        confirmButton.setDisable(true);
                        confirmButton.setText("HẾT HẠN");
                        confirmButton.setStyle("-fx-background-color: #95a5a6;");
                        cancelButton.setText("ĐÓNG");
                    } else {
                        seconds--;
                        if (seconds < 0) {
                            seconds = 59;
                            minutes--;
                        }
                        String newTime = String.format("Thời gian còn lại: %02d:%02d", minutes, seconds);
                        timerLabel.setText(newTime);

                        if (minutes == 0 && seconds <= 60) {
                            timerLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Lỗi timer: " + e.getMessage());
                }
            }));
            countdownTimer[0].setCycleCount(Animation.INDEFINITE);
            countdownTimer[0].play();

            confirmButton.setOnAction(e -> {
                countdownTimer[0].stop();
                System.out.println("=== XÁC NHẬN THANH TOÁN ===");
                System.out.println("Số tiền: " + bill.getTotalAmount());

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Xác nhận");
                confirm.setHeaderText("Xác nhận thanh toán");
                confirm.setContentText("Khách hàng đã thanh toán " + String.format("%,.0f VNĐ", bill.getTotalAmount()) + "?");

                Optional<ButtonType> result = confirm.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    System.out.println("Đóng stage...");
                    qrStage.close();
                    System.out.println("Stage đã đóng, gọi completeCheckout...");
                    completeCheckout(Bill.PaymentMethod.CARD,
                            bill.getCustomerName(),
                            bill.getCustomerPhone(),
                            bill.getNote());
                    System.out.println("completeCheckout đã được gọi xong");
                } else {
                    countdownTimer[0].play();
                }
            });

            cancelButton.setOnAction(e -> {
                countdownTimer[0].stop();
                System.out.println("Hủy thanh toán");

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Xác nhận hủy");
                confirm.setHeaderText("Hủy thanh toán");
                confirm.setContentText("Bạn có chắc muốn hủy thanh toán?");

                Optional<ButtonType> result = confirm.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    qrStage.close();
                } else {
                    countdownTimer[0].play();
                }
            });

            qrStage.setOnHidden(event -> {
                System.out.println("Stage đã đóng hoàn toàn");
                countdownTimer[0].stop();
            });

            qrStage.showAndWait();
            System.out.println("Stage đã kết thúc");

        } catch (Exception e) {
            System.err.println("Lỗi hiển thị thanh toán: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể hiển thị thanh toán: " + e.getMessage());
        }
    }

    private void completeCheckout(Bill.PaymentMethod paymentMethod, String customerName,
            String customerPhone, String note) {
        try {
            System.out.println("=== HOÀN TẤT THANH TOÁN ===");

            Bill currentBill = billService.getCurrentBill();
            if (currentBill == null) {
                showAlert("Lỗi", "Không tìm thấy hóa đơn!");
                return;
            }

            Bill completedBill = billService.checkout(paymentMethod, customerName, customerPhone, note,
                    authService.getCurrentUser());

            if (completedBill != null) {
                System.out.println("Thanh toán thành công!");
                System.out.println("Bill Code: " + completedBill.getBillCode());
                System.out.println("Total: " + completedBill.getTotalAmount());

                billDetails.clear();
                cbPromotion.setValue(null);
                txtCustomerName.clear();
                txtCustomerPhone.clear();
                txtNote.clear();
                updateTotalDisplay();
                loadTables();
                refreshAvailablePromotions();
                checkAndShowInventoryWarning();

                // SỬA: Hiển thị dialog hỏi in hóa đơn
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Thanh toán thành công");
                alert.setHeaderText("Thanh toán thành công!");
                alert.setContentText("Bạn có muốn xem hóa đơn không?");

                ButtonType btnXem = new ButtonType("Xem hóa đơn");
                ButtonType btnKhong = new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(btnXem, btnKhong);

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == btnXem) {
                    System.out.println("Người dùng chọn xem hóa đơn");
                    PrintUtil.printBill(completedBill);
                } else {
                    System.out.println("Người dùng chọn đóng");
                    showAlert("Thông báo", "Thanh toán thành công!");
                }

            } else {
                showAlert("Lỗi", "Thanh toán thất bại!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Thanh toán thất bại: " + e.getMessage());
        }
    }

    private void processPayment(Bill.PaymentMethod paymentMethod, String customerName,
            String customerPhone, String note) {
        try {
            Bill completedBill = billService.checkout(paymentMethod, customerName, customerPhone, note,
                    authService.getCurrentUser());

            if (completedBill != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("In hóa đơn");
                alert.setHeaderText("Thanh toán thành công!");
                alert.setContentText("Bạn có muốn in hóa đơn không?");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    PrintUtil.printBill(completedBill);
                }

                billDetails.clear();
                cbPromotion.setValue(null);
                txtCustomerName.clear();
                txtCustomerPhone.clear();
                txtNote.clear();
                updateTotalDisplay();
                loadTables();
                refreshAvailablePromotions();
                checkAndShowInventoryWarning();

                showAlert("Thành công", "Thanh toán thành công!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Thanh toán thất bại: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditQuantity() {
        BillDetail selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(selected.getQuantity()));
        dialog.setTitle("Sửa số lượng");
        dialog.setHeaderText("Sản phẩm: " + selected.getProduct().getName());
        dialog.setContentText("Số lượng mới:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int newQuantity = Integer.parseInt(result.get());
                int oldQuantity = selected.getQuantity();

                if (newQuantity > 0) {
                    int quantityChange = newQuantity - oldQuantity;

                    if (quantityChange > 0) {
                        String stockError = billService.checkStockForAddProduct(selected.getProduct(), quantityChange);
                        if (stockError != null) {
                            showAlert("Cảnh báo", stockError);
                            return;
                        }
                        billService.deductIngredientsForProduct(selected.getProduct(), quantityChange);
                    } else if (quantityChange < 0) {
                        billService.restoreIngredientsForProduct(selected.getProduct(), -quantityChange);
                    }

                    int index = billDetails.indexOf(selected);
                    billService.updateQuantity(index, newQuantity);
                    refreshBillDetails();
                    refreshAvailablePromotions();
                    checkAndShowInventoryWarning();
                } else {
                    handleDeleteProduct();
                }
            } catch (NumberFormatException e) {
                showAlert("Lỗi", "Số lượng không hợp lệ!");
            }
        }
    }

    @FXML
    private void handleDeleteProduct() {
        BillDetail selected = billTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn sản phẩm cần xóa!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Xóa sản phẩm");
        confirm.setContentText("Bạn có chắc muốn xóa " + selected.getProduct().getName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            billService.restoreIngredientsForProduct(selected.getProduct(), selected.getQuantity());

            int index = billDetails.indexOf(selected);
            billService.removeProduct(index);
            refreshBillDetails();
            refreshAvailablePromotions();
            checkAndShowInventoryWarning();
        }
    }

    @FXML
    private void handleTransferTable() {
        if (selectedTable == null || billService.getCurrentBill() == null) {
            showAlert("Lỗi", "Không có hóa đơn để chuyển bàn!");
            return;
        }

        Dialog<Tables> dialog = new Dialog<>();
        dialog.setTitle("Chuyển bàn");
        dialog.setHeaderText("Chọn bàn muốn chuyển đến");

        ListView<Tables> listView = new ListView<>();
        listView.getItems().addAll(tableDAO.findByStatus(Tables.TableStatus.TRONG));
        listView.setCellFactory(param -> new ListCell<Tables>() {
            @Override
            protected void updateItem(Tables item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("Bàn " + item.getTableNumber() + " - " + item.getStatusText());
                }
            }
        });

        dialog.getDialogPane().setContent(listView);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return listView.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        Optional<Tables> result = dialog.showAndWait();
        result.ifPresent(newTable -> {
            if (billService.transferTable(newTable, authService.getCurrentUser())) {
                selectedTable = newTable;
                loadTables();
                showAlert("Thông báo", "Chuyển bàn thành công!");
            }
        });
    }

    @FXML
    private void handleMergeTables() {
        showAlert("Thông báo", "Chức năng đang phát triển!");
    }

    @FXML
    private void handleCancelBill() {
        if (billService.getCurrentBill() == null) {
            showAlert("Lỗi", "Không có hóa đơn nào để hủy!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận");
        confirm.setHeaderText("Hủy hóa đơn");
        confirm.setContentText("Bạn có chắc muốn hủy hóa đơn này không?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                billService.cancelBill(authService.getCurrentUser());
                billDetails.clear();
                cbPromotion.setValue(null);
                updateTotalDisplay();
                loadTables();
                refreshAvailablePromotions();
                checkAndShowInventoryWarning();

                showAlert("Thông báo", "Đã hủy hóa đơn và hoàn trả nguyên liệu!");
            } catch (Exception e) {
                showAlert("Lỗi", "Hủy hóa đơn thất bại: " + e.getMessage());
            }
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showErrorOnUI(String message) {
        Label errorLabel = new Label(message);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 16px; -fx-font-weight: bold;");
        VBox vbox = new VBox(errorLabel);
        vbox.setAlignment(javafx.geometry.Pos.CENTER);
        vbox.setPadding(new Insets(20));
        if (mainPane != null) {
            mainPane.setCenter(vbox);
        }
    }

    public void setMainPane(BorderPane mainPane) {
        this.mainPane = mainPane;
    }
}
