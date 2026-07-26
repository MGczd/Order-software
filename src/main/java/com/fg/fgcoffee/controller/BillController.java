package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.Bill;
import com.fg.fgcoffee.service.BillService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bill")
public class BillController {

    @Autowired
    private BillService billService;

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer seatid = body.get("seatid") != null ? Integer.valueOf(body.get("seatid").toString()) : null;
            Object receivableObj = body.get("accountsReceivable");
            Object revenueObj = body.get("actualRevenue");

            if (seatid == null || receivableObj == null || revenueObj == null) {
                response.put("code", 400);
                response.put("message", "座位ID、应收金额和实收金额不能为空");
                return response;
            }

            Bill bill = billService.save(seatid,
                    new java.math.BigDecimal(receivableObj.toString()),
                    new java.math.BigDecimal(revenueObj.toString()));

            response.put("code", 200);
            response.put("data", bill.getId());
            response.put("message", "账单保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "账单保存失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> list = billService.listWithRoomNames();
            response.put("code", 200);
            response.put("data", list);
            response.put("message", "success");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/{id}/detail")
    public Map<String, Object> detail(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> detail = billService.getBillDetail(id);
            if (detail != null) {
                response.put("code", 200);
                response.put("data", detail);
                response.put("message", "success");
            } else {
                response.put("code", 404);
                response.put("message", "账单不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/export")
    public void export(@RequestParam(defaultValue = "all") String range, HttpServletResponse response) throws IOException {
        List<Bill> bills = billService.listByDateRange(range);
        String sheetName = billService.getExportSheetName(range);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(sheetName);

        // 表头
        Row header = sheet.createRow(0);
        String[] headers = {"序号", "座位ID", "应收", "实收", "日期"};
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 数据行
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowIndex = 1;
        for (Bill bill : bills) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(bill.getId() != null ? bill.getId() : 0);
            row.createCell(1).setCellValue(bill.getSeatid() != null ? bill.getSeatid() : 0);
            row.createCell(2).setCellValue(bill.getAccountsReceivable() != null ? bill.getAccountsReceivable().doubleValue() : 0);
            row.createCell(3).setCellValue(bill.getActualRevenue() != null ? bill.getActualRevenue().doubleValue() : 0);
            String dateStr = bill.getDate() != null ? bill.getDate().format(formatter) : "";
            row.createCell(4).setCellValue(dateStr);
        }

        // 设置列宽
        sheet.setColumnWidth(0, 10 * 256);
        sheet.setColumnWidth(1, 12 * 256);
        sheet.setColumnWidth(2, 16 * 256);
        sheet.setColumnWidth(3, 16 * 256);
        sheet.setColumnWidth(4, 22 * 256);

        String fileNameStr = "账单导出.xlsx";
        if (!"all".equals(range)) {
            fileNameStr = sheetName + ".xlsx";
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode(fileNameStr, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
