package service;

import entity.Bill;
import entity.BillDetail;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

public class ExcelService {
    
    public void exportRevenueReport(Map<String, Object> report, String filePath) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Báo cáo doanh thu");
        
        // Tạo style cho header
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        
        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("BÁO CÁO DOANH THU");
        titleCell.setCellStyle(headerStyle);
        
        // Thông tin tổng quan
        Row totalRow = sheet.createRow(2);
        totalRow.createCell(0).setCellValue("Tổng doanh thu:");
        Cell totalCell = totalRow.createCell(1);
        totalCell.setCellValue((Double) report.get("totalRevenue"));
        
        Row countRow = sheet.createRow(3);
        countRow.createCell(0).setCellValue("Số hóa đơn:");
        Cell countCell = countRow.createCell(1);
        countCell.setCellValue((Long) report.get("totalBills"));
        
        Row avgRow = sheet.createRow(4);
        avgRow.createCell(0).setCellValue("Trung bình / hóa đơn:");
        Cell avgCell = avgRow.createCell(1);
        avgCell.setCellValue((Double) report.get("averageBill"));
        
        // Danh sách hóa đơn
        Row headerRow = sheet.createRow(6);
        String[] columns = {"Mã HD", "Bàn", "Nhân viên", "Ngày", "Tổng tiền", "PTTT", "Trạng thái"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
        }
        
        List<Bill> bills = (List<Bill>) report.get("bills");
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        int rowNum = 7;
        
        for (Bill bill : bills) {
            if (bill.getStatus() == Bill.BillStatus.COMPLETED) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(bill.getBillCode());
                row.createCell(1).setCellValue(bill.getTable().getTableNumber());
                row.createCell(2).setCellValue(bill.getUser().getFullName());
                row.createCell(3).setCellValue(sdf.format(bill.getCreatedAt()));
                row.createCell(4).setCellValue(bill.getTotalAmount());
                row.createCell(5).setCellValue(bill.getPaymentMethodText());
                row.createCell(6).setCellValue(bill.getStatusText());
            }
        }
        
        // Top sản phẩm
        int topRowStart = rowNum + 2;
        Row topHeaderRow = sheet.createRow(topRowStart);
        topHeaderRow.createCell(0).setCellValue("TOP SẢN PHẨM BÁN CHẠY");
        topHeaderRow.getCell(0).setCellStyle(headerStyle);
        
        Row topColRow = sheet.createRow(topRowStart + 1);
        topColRow.createCell(0).setCellValue("Sản phẩm");
        topColRow.createCell(1).setCellValue("Số lượng");
        topColRow.createCell(2).setCellValue("Doanh thu");
        
        List<Object[]> topProducts = (List<Object[]>) report.get("topProducts");
        int topRowNum = topRowStart + 2;
        if (topProducts != null) {
            for (Object[] product : topProducts) {
                Row row = sheet.createRow(topRowNum++);
                row.createCell(0).setCellValue((String) product[0]);
                if (product[1] instanceof Long) {
                    row.createCell(1).setCellValue((Long) product[1]);
                } else if (product[1] instanceof Integer) {
                    row.createCell(1).setCellValue((Integer) product[1]);
                }
                row.createCell(2).setCellValue((Double) product[2]);
            }
        }
        
        // Auto-size columns
        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // Ghi file
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
        }
        workbook.close();
    }
    
    public void exportBill(Bill bill, String filePath) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Hóa đơn");
        
        // Thông tin hóa đơn
        int rowNum = 0;
        Row titleRow = sheet.createRow(rowNum++);
        titleRow.createCell(0).setCellValue("HÓA ĐƠN THANH TOÁN");
        
        rowNum++;
        Row codeRow = sheet.createRow(rowNum++);
        codeRow.createCell(0).setCellValue("Mã HD: " + bill.getBillCode());
        
        Row tableRow = sheet.createRow(rowNum++);
        tableRow.createCell(0).setCellValue("Bàn: " + bill.getTable().getTableNumber());
        
        Row dateRow = sheet.createRow(rowNum++);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        dateRow.createCell(0).setCellValue("Ngày: " + sdf.format(bill.getCreatedAt()));
        
        Row staffRow = sheet.createRow(rowNum++);
        staffRow.createCell(0).setCellValue("Nhân viên: " + bill.getUser().getFullName());
        
        if (bill.getCustomerName() != null && !bill.getCustomerName().isEmpty()) {
            Row customerRow = sheet.createRow(rowNum++);
            customerRow.createCell(0).setCellValue("Khách hàng: " + bill.getCustomerName());
        }
        
        rowNum++;
        // Header chi tiết
        Row headerRow = sheet.createRow(rowNum++);
        headerRow.createCell(0).setCellValue("STT");
        headerRow.createCell(1).setCellValue("Sản phẩm");
        headerRow.createCell(2).setCellValue("SL");
        headerRow.createCell(3).setCellValue("Đơn giá");
        headerRow.createCell(4).setCellValue("Thành tiền");
        
        // Chi tiết
        int stt = 1;
        for (BillDetail detail : bill.getDetails()) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(stt++);
            row.createCell(1).setCellValue(detail.getProduct().getName());
            row.createCell(2).setCellValue(detail.getQuantity());
            row.createCell(3).setCellValue(detail.getPrice());
            row.createCell(4).setCellValue(detail.getPrice() * detail.getQuantity());
        }
        
        rowNum++;
        Row subtotalRow = sheet.createRow(rowNum++);
        subtotalRow.createCell(3).setCellValue("Tạm tính:");
        subtotalRow.createCell(4).setCellValue(bill.getSubtotal());
        
        if (bill.getDiscountAmount() > 0) {
            Row discountRow = sheet.createRow(rowNum++);
            discountRow.createCell(3).setCellValue("Giảm giá:");
            discountRow.createCell(4).setCellValue(bill.getDiscountAmount());
        }
        
        Row totalRow = sheet.createRow(rowNum++);
        totalRow.createCell(3).setCellValue("Tổng cộng:");
        totalRow.createCell(4).setCellValue(bill.getTotalAmount());
        
        Row paymentRow = sheet.createRow(rowNum++);
        paymentRow.createCell(3).setCellValue("PTTT:");
        paymentRow.createCell(4).setCellValue(bill.getPaymentMethodText());
        
        // Auto-size columns
        for (int i = 0; i <= 4; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // Ghi file
        try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
            workbook.write(fileOut);
        }
        workbook.close();
    }
}