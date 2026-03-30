package service;

import dao.BillDAO;
import entity.Bill;
import util.DateUtil;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportService {
    private BillDAO billDAO = new BillDAO();
    
    public Map<String, Object> getRevenueReport(Date startDate, Date endDate) {
        Map<String, Object> report = new HashMap<>();
        
        List<Bill> bills = billDAO.findByDateRange(startDate, endDate);
        double totalRevenue = billDAO.getTotalRevenue(startDate, endDate);
        
        long totalBills = bills.stream()
            .filter(b -> b.getStatus() == Bill.BillStatus.COMPLETED)
            .count();
        
        double averageBill = totalBills > 0 ? totalRevenue / totalBills : 0;
        
        List<Object[]> topProducts = billDAO.getTopProducts(startDate, endDate, 10);
        
        report.put("bills", bills);
        report.put("totalRevenue", totalRevenue);
        report.put("totalBills", totalBills);
        report.put("averageBill", averageBill);
        report.put("topProducts", topProducts);
        
        return report;
    }
    
    public Map<String, Object> getDailyReport(Date date) {
        Date startOfDay = DateUtil.atStartOfDay(date);
        Date endOfDay = DateUtil.atEndOfDay(date);
        return getRevenueReport(startOfDay, endOfDay);
    }
    
    public Map<String, Object> getMonthlyReport(int month, int year) {
        Date startOfMonth = DateUtil.atStartOfMonth(month, year);
        Date endOfMonth = DateUtil.atEndOfMonth(month, year);
        return getRevenueReport(startOfMonth, endOfMonth);
    }
    
    public Map<String, Object> getYearlyReport(int year) {
        Date startOfYear = DateUtil.atStartOfYear(year);
        Date endOfYear = DateUtil.atEndOfYear(year);
        return getRevenueReport(startOfYear, endOfYear);
    }
}