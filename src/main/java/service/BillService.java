package service;

import dao.*;
import entity.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BillService {
    private BillDAO billDAO = new BillDAO();
    private TableDAO tableDAO = new TableDAO();
    private ProductDAO productDAO = new ProductDAO();
    private PromotionDAO promotionDAO = new PromotionDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();
    private RecipeDAO recipeDAO = new RecipeDAO();
    private IngredientDAO ingredientDAO = new IngredientDAO();
    
    private Bill currentBill;
    private List<BillDetail> tempDetails = new ArrayList<>();
    
    // ========== PHẦN THÊM MỚI - CƠ CHẾ CẢNH BÁO ==========
    
    public boolean isProductAvailable(Product product) {
        List<Object[]> insufficientIngredients = recipeDAO.checkStockForProduct(product, 1);
        return insufficientIngredients.isEmpty();
    }
    
    public List<Product> getProductsOutOfStock() {
        List<Product> outOfStockProducts = new ArrayList<>();
        List<Product> allProducts = productDAO.findAll();
        
        for (Product product : allProducts) {
            if (product.isStatus() && !isProductAvailable(product)) {
                outOfStockProducts.add(product);
            }
        }
        return outOfStockProducts;
    }
    
    public List<Ingredient> getLowStockIngredients() {
        return ingredientDAO.findLowStock();
    }
    
    public boolean hasLowStockWarning() {
        return !ingredientDAO.findLowStock().isEmpty();
    }
    
    // ========== KẾT THÚC PHẦN THÊM MỚI ==========
    
    public String generateBillCode() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return "HD" + sdf.format(new Date());
    }
    
    public Bill createNewBill(Tables table, User user) {
        Bill bill = new Bill();
        bill.setBillCode(generateBillCode());
        bill.setTable(table);
        bill.setUser(user);
        bill.setStatus(Bill.BillStatus.PENDING);
        
        currentBill = bill;
        tempDetails.clear();
        
        tableDAO.updateStatus(table.getId(), Tables.TableStatus.DANG_SU_DUNG);
        
        return bill;
    }
    
    public String checkStockForAddProduct(Product product, int quantity) {
        List<Object[]> insufficientIngredients = recipeDAO.checkStockForProduct(product, quantity);
        
        if (!insufficientIngredients.isEmpty()) {
            StringBuilder errorMsg = new StringBuilder();
            errorMsg.append("❌ KHÔNG ĐỦ NGUYÊN LIỆU để pha chế ")
                    .append(quantity).append(" ").append(product.getName()).append("!\n\n");
            errorMsg.append("📦 Nguyên liệu thiếu:\n");
            
            for (Object[] ing : insufficientIngredients) {
                String name = (String) ing[1];
                String unit = (String) ing[2];
                double required = (double) ing[3];
                double available = (double) ing[4];
                double shortage = - (double) ing[5];
                
                errorMsg.append(String.format("• %s: cần %.2f %s, chỉ còn %.2f %s (thiếu %.2f %s)\n", 
                    name, required, unit, available, unit, shortage, unit));
            }
            return errorMsg.toString();
        }
        return null;
    }
    
    public void deductIngredientsForProduct(Product product, int quantity) {
        List<Recipe> recipes = recipeDAO.findByProduct(product);
        
        for (Recipe recipe : recipes) {
            Ingredient ingredient = recipe.getIngredient();
            double requiredAmount = recipe.getQuantity() * quantity;
            double newQuantity = ingredient.getQuantity() - requiredAmount;
            ingredient.setQuantity(newQuantity);
            ingredientDAO.update(ingredient);
            
            System.out.println("Đã trừ " + requiredAmount + " " + ingredient.getUnit() + 
                               " " + ingredient.getName() + " (còn: " + newQuantity + ")");
        }
    }
    
    public void restoreIngredientsForProduct(Product product, int quantity) {
        List<Recipe> recipes = recipeDAO.findByProduct(product);
        
        for (Recipe recipe : recipes) {
            Ingredient ingredient = recipe.getIngredient();
            double restoreAmount = recipe.getQuantity() * quantity;
            double newQuantity = ingredient.getQuantity() + restoreAmount;
            ingredient.setQuantity(newQuantity);
            ingredientDAO.update(ingredient);
            
            System.out.println("Đã hoàn trả " + restoreAmount + " " + ingredient.getUnit() + 
                               " " + ingredient.getName() + " (hiện: " + newQuantity + ")");
        }
    }
    
    public boolean addProductWithStockCheck(Product product, int quantity) {
        String stockError = checkStockForAddProduct(product, quantity);
        if (stockError != null) {
            return false;
        }
        
        for (BillDetail detail : tempDetails) {
            if (detail.getProduct().getId() == product.getId()) {
                detail.setQuantity(detail.getQuantity() + quantity);
                deductIngredientsForProduct(product, quantity);
                return true;
            }
        }
        
        BillDetail detail = new BillDetail(currentBill, product, quantity, product.getPrice());
        tempDetails.add(detail);
        deductIngredientsForProduct(product, quantity);
        
        return true;
    }
    
    public void addProduct(Product product, int quantity) {
        for (BillDetail detail : tempDetails) {
            if (detail.getProduct().getId() == product.getId()) {
                detail.setQuantity(detail.getQuantity() + quantity);
                return;
            }
        }
        
        BillDetail detail = new BillDetail(currentBill, product, quantity, product.getPrice());
        tempDetails.add(detail);
    }
    
    public boolean updateQuantityWithStockCheck(int index, int newQuantity, int oldQuantity) {
        if (index < 0 || index >= tempDetails.size()) {
            return false;
        }
        
        BillDetail detail = tempDetails.get(index);
        Product product = detail.getProduct();
        int quantityChange = newQuantity - oldQuantity;
        
        if (quantityChange > 0) {
            String stockError = checkStockForAddProduct(product, quantityChange);
            if (stockError != null) {
                return false;
            }
            deductIngredientsForProduct(product, quantityChange);
        } else if (quantityChange < 0) {
            restoreIngredientsForProduct(product, -quantityChange);
        }
        
        if (newQuantity <= 0) {
            tempDetails.remove(index);
        } else {
            detail.setQuantity(newQuantity);
        }
        return true;
    }
    
    public void updateQuantity(int index, int quantity) {
        if (index >= 0 && index < tempDetails.size()) {
            if (quantity <= 0) {
                tempDetails.remove(index);
            } else {
                tempDetails.get(index).setQuantity(quantity);
            }
        }
    }
    
    public void removeProductWithStockRestore(int index) {
        if (index >= 0 && index < tempDetails.size()) {
            BillDetail detail = tempDetails.get(index);
            restoreIngredientsForProduct(detail.getProduct(), detail.getQuantity());
            tempDetails.remove(index);
        }
    }
    
    public void removeProduct(int index) {
        if (index >= 0 && index < tempDetails.size()) {
            tempDetails.remove(index);
        }
    }
    
    public double calculateSubtotal() {
        double total = 0;
        for (BillDetail detail : tempDetails) {
            total += detail.getPrice() * detail.getQuantity();
        }
        return total;
    }
    
    public double applyPromotion(String promotionCode) {
        Promotion promotion = promotionDAO.findByCode(promotionCode);
        if (promotion != null && promotion.isValid()) {
            double subtotal = calculateSubtotal();
            double discount = promotion.calculateDiscount(subtotal);
            
            currentBill.setPromotion(promotion);
            currentBill.setDiscountAmount(discount);
            
            return discount;
        }
        return 0;
    }
    
    public Bill checkout(Bill.PaymentMethod paymentMethod, String customerName, 
                        String customerPhone, String note, User user) {
        if (currentBill == null || tempDetails.isEmpty()) {
            return null;
        }
        
        currentBill.setCustomerName(customerName);
        currentBill.setCustomerPhone(customerPhone);
        currentBill.setNote(note);
        currentBill.setPaymentMethod(paymentMethod);
        currentBill.setDetails(new ArrayList<>(tempDetails));
        currentBill.calculateTotal();
        currentBill.setStatus(Bill.BillStatus.COMPLETED);
        currentBill.setCompletedAt(new Date());
        
        billDAO.save(currentBill);
        tableDAO.updateStatus(currentBill.getTable().getId(), Tables.TableStatus.TRONG);
        
        ActivityLog log = new ActivityLog(user, "PAYMENT", 
            "Thanh toán hóa đơn " + currentBill.getBillCode() + 
            " - Tổng tiền: " + currentBill.getTotalAmount());
        logDAO.save(log);
        
        Bill completedBill = currentBill;
        currentBill = null;
        tempDetails.clear();
        
        return completedBill;
    }
    
    public void cancelBill(User user) {
        if (currentBill != null) {
            for (BillDetail detail : tempDetails) {
                restoreIngredientsForProduct(detail.getProduct(), detail.getQuantity());
            }
            
            currentBill.setStatus(Bill.BillStatus.CANCELLED);
            tableDAO.updateStatus(currentBill.getTable().getId(), Tables.TableStatus.TRONG);
            
            ActivityLog log = new ActivityLog(user, "CANCEL", 
                "Hủy hóa đơn " + currentBill.getBillCode());
            logDAO.save(log);
            
            currentBill = null;
            tempDetails.clear();
        }
    }
    
    public boolean transferTable(Tables newTable, User user) {
        if (currentBill != null) {
            Tables oldTable = currentBill.getTable();
            
            tableDAO.updateStatus(oldTable.getId(), Tables.TableStatus.TRONG);
            currentBill.setTable(newTable);
            tableDAO.updateStatus(newTable.getId(), Tables.TableStatus.DANG_SU_DUNG);
            
            ActivityLog log = new ActivityLog(user, "UPDATE", 
                "Chuyển bàn từ " + oldTable.getTableNumber() + " sang " + newTable.getTableNumber());
            logDAO.save(log);
            
            return true;
        }
        return false;
    }
    
    public List<BillDetail> getTempDetails() {
        return tempDetails;
    }
    
    public Bill getCurrentBill() {
        return currentBill;
    }
}