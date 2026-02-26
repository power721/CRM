package cn.har01d.crm.service;

import cn.har01d.crm.entity.*;
import cn.har01d.crm.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImportExportService {

    private final CustomerRepository customerRepository;
    private final ContactRepository contactRepository;
    private final DealRepository dealRepository;
    private final ProductRepository productRepository;

    public ImportExportService(CustomerRepository customerRepository,
                               ContactRepository contactRepository,
                               DealRepository dealRepository,
                               ProductRepository productRepository) {
        this.customerRepository = customerRepository;
        this.contactRepository = contactRepository;
        this.dealRepository = dealRepository;
        this.productRepository = productRepository;
    }

    // ==================== CSV EXPORT ====================

    public byte[] exportCustomersCsv() {
        List<Customer> list = customerRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,Email,Phone,Company,Status,Industry,Address,Notes\n");
        for (Customer c : list) {
            sb.append(csvRow(c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                    c.getCompany(), c.getStatus(), c.getIndustry(), c.getAddress(), c.getNotes()));
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public byte[] exportContactsCsv() {
        List<Contact> list = contactRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,Email,Phone,Position,CustomerName,Notes\n");
        for (Contact c : list) {
            sb.append(csvRow(c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                    c.getPosition(), c.getCustomer() != null ? c.getCustomer().getName() : "", c.getNotes()));
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public byte[] exportDealsCsv() {
        List<Deal> list = dealRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Title,Amount,Stage,CustomerName,ExpectedCloseDate,Description\n");
        for (Deal d : list) {
            sb.append(csvRow(d.getId(), d.getTitle(), d.getAmount(), d.getStage(),
                    d.getCustomer() != null ? d.getCustomer().getName() : "",
                    d.getExpectedCloseDate(), d.getDescription()));
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public byte[] exportProductsCsv() {
        List<Product> list = productRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,Description,Price,Category,SKU,Active\n");
        for (Product p : list) {
            sb.append(csvRow(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                    p.getCategory(), p.getSku(), p.isActive()));
        }
        return sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    // ==================== EXCEL EXPORT ====================

    public byte[] exportCustomersExcel() throws IOException {
        List<Customer> list = customerRepository.findAll();
        String[] headers = {"ID", "Name", "Email", "Phone", "Company", "Status", "Industry", "Address", "Notes"};
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = createSheet(wb, "Customers", headers);
            int row = 1;
            for (Customer c : list) {
                Row r = sheet.createRow(row++);
                setCells(r, c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                        c.getCompany(), str(c.getStatus()), c.getIndustry(), c.getAddress(), c.getNotes());
            }
            return toBytes(wb);
        }
    }

    public byte[] exportContactsExcel() throws IOException {
        List<Contact> list = contactRepository.findAll();
        String[] headers = {"ID", "Name", "Email", "Phone", "Position", "CustomerName", "Notes"};
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = createSheet(wb, "Contacts", headers);
            int row = 1;
            for (Contact c : list) {
                Row r = sheet.createRow(row++);
                setCells(r, c.getId(), c.getName(), c.getEmail(), c.getPhone(),
                        c.getPosition(), c.getCustomer() != null ? c.getCustomer().getName() : "", c.getNotes());
            }
            return toBytes(wb);
        }
    }

    public byte[] exportDealsExcel() throws IOException {
        List<Deal> list = dealRepository.findAll();
        String[] headers = {"ID", "Title", "Amount", "Stage", "CustomerName", "ExpectedCloseDate", "Description"};
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = createSheet(wb, "Deals", headers);
            int row = 1;
            for (Deal d : list) {
                Row r = sheet.createRow(row++);
                setCells(r, d.getId(), d.getTitle(), str(d.getAmount()), str(d.getStage()),
                        d.getCustomer() != null ? d.getCustomer().getName() : "",
                        str(d.getExpectedCloseDate()), d.getDescription());
            }
            return toBytes(wb);
        }
    }

    public byte[] exportProductsExcel() throws IOException {
        List<Product> list = productRepository.findAll();
        String[] headers = {"ID", "Name", "Description", "Price", "Category", "SKU", "Active"};
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = createSheet(wb, "Products", headers);
            int row = 1;
            for (Product p : list) {
                Row r = sheet.createRow(row++);
                setCells(r, p.getId(), p.getName(), p.getDescription(), str(p.getPrice()),
                        p.getCategory(), p.getSku(), String.valueOf(p.isActive()));
            }
            return toBytes(wb);
        }
    }

    // ==================== CSV IMPORT ====================

    public int importCustomersCsv(MultipartFile file) throws IOException {
        List<String[]> rows = parseCsv(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2) continue;
            Customer c = new Customer();
            c.setName(col(cols, 1));
            c.setEmail(col(cols, 2));
            c.setPhone(col(cols, 3));
            c.setCompany(col(cols, 4));
            c.setStatus(parseEnum(Customer.CustomerStatus.class, col(cols, 5), Customer.CustomerStatus.LEAD));
            c.setIndustry(col(cols, 6));
            c.setAddress(col(cols, 7));
            c.setNotes(col(cols, 8));
            customerRepository.save(c);
            count++;
        }
        return count;
    }

    public int importContactsCsv(MultipartFile file) throws IOException {
        List<String[]> rows = parseCsv(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2) continue;
            Contact c = new Contact();
            c.setName(col(cols, 1));
            c.setEmail(col(cols, 2));
            c.setPhone(col(cols, 3));
            c.setPosition(col(cols, 4));
            String custName = col(cols, 5);
            if (!custName.isBlank()) {
                customerRepository.findByNameContainingIgnoreCase(custName).stream().findFirst().ifPresent(c::setCustomer);
            }
            c.setNotes(col(cols, 6));
            contactRepository.save(c);
            count++;
        }
        return count;
    }

    public int importDealsCsv(MultipartFile file) throws IOException {
        List<String[]> rows = parseCsv(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2) continue;
            Deal d = new Deal();
            d.setTitle(col(cols, 1));
            d.setAmount(parseBigDecimal(col(cols, 2)));
            d.setStage(parseEnum(Deal.DealStage.class, col(cols, 3), Deal.DealStage.QUALIFICATION));
            String custName = col(cols, 4);
            if (!custName.isBlank()) {
                customerRepository.findByNameContainingIgnoreCase(custName).stream().findFirst().ifPresent(d::setCustomer);
            }
            String dateStr = col(cols, 5);
            if (!dateStr.isBlank()) {
                try { d.setExpectedCloseDate(LocalDate.parse(dateStr)); } catch (Exception ignored) {}
            }
            d.setDescription(col(cols, 6));
            dealRepository.save(d);
            count++;
        }
        return count;
    }

    public int importProductsCsv(MultipartFile file) throws IOException {
        List<String[]> rows = parseCsv(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2) continue;
            Product p = new Product();
            p.setName(col(cols, 1));
            p.setDescription(col(cols, 2));
            p.setPrice(parseBigDecimal(col(cols, 3)));
            p.setCategory(col(cols, 4));
            p.setSku(col(cols, 5));
            p.setActive(!"false".equalsIgnoreCase(col(cols, 6)));
            productRepository.save(p);
            count++;
        }
        return count;
    }

    // ==================== EXCEL IMPORT ====================

    public int importCustomersExcel(MultipartFile file) throws IOException {
        List<String[]> rows = parseExcel(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2 || col(cols, 1).isBlank()) continue;
            Customer c = new Customer();
            c.setName(col(cols, 1));
            c.setEmail(col(cols, 2));
            c.setPhone(col(cols, 3));
            c.setCompany(col(cols, 4));
            c.setStatus(parseEnum(Customer.CustomerStatus.class, col(cols, 5), Customer.CustomerStatus.LEAD));
            c.setIndustry(col(cols, 6));
            c.setAddress(col(cols, 7));
            c.setNotes(col(cols, 8));
            customerRepository.save(c);
            count++;
        }
        return count;
    }

    public int importContactsExcel(MultipartFile file) throws IOException {
        List<String[]> rows = parseExcel(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2 || col(cols, 1).isBlank()) continue;
            Contact c = new Contact();
            c.setName(col(cols, 1));
            c.setEmail(col(cols, 2));
            c.setPhone(col(cols, 3));
            c.setPosition(col(cols, 4));
            String custName = col(cols, 5);
            if (!custName.isBlank()) {
                customerRepository.findByNameContainingIgnoreCase(custName).stream().findFirst().ifPresent(c::setCustomer);
            }
            c.setNotes(col(cols, 6));
            contactRepository.save(c);
            count++;
        }
        return count;
    }

    public int importDealsExcel(MultipartFile file) throws IOException {
        List<String[]> rows = parseExcel(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2 || col(cols, 1).isBlank()) continue;
            Deal d = new Deal();
            d.setTitle(col(cols, 1));
            d.setAmount(parseBigDecimal(col(cols, 2)));
            d.setStage(parseEnum(Deal.DealStage.class, col(cols, 3), Deal.DealStage.QUALIFICATION));
            String custName = col(cols, 4);
            if (!custName.isBlank()) {
                customerRepository.findByNameContainingIgnoreCase(custName).stream().findFirst().ifPresent(d::setCustomer);
            }
            String dateStr = col(cols, 5);
            if (!dateStr.isBlank()) {
                try { d.setExpectedCloseDate(LocalDate.parse(dateStr)); } catch (Exception ignored) {}
            }
            d.setDescription(col(cols, 6));
            dealRepository.save(d);
            count++;
        }
        return count;
    }

    public int importProductsExcel(MultipartFile file) throws IOException {
        List<String[]> rows = parseExcel(file);
        int count = 0;
        for (String[] cols : rows) {
            if (cols.length < 2 || col(cols, 1).isBlank()) continue;
            Product p = new Product();
            p.setName(col(cols, 1));
            p.setDescription(col(cols, 2));
            p.setPrice(parseBigDecimal(col(cols, 3)));
            p.setCategory(col(cols, 4));
            p.setSku(col(cols, 5));
            p.setActive(!"false".equalsIgnoreCase(col(cols, 6)));
            productRepository.save(p);
            count++;
        }
        return count;
    }

    // ==================== HELPERS ====================

    private String csvRow(Object... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(csvEscape(str(values[i])));
        }
        sb.append('\n');
        return sb.toString();
    }

    private String csvEscape(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private List<String[]> parseCsv(MultipartFile file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; }
                if (line.isBlank()) continue;
                rows.add(parseCsvLine(line));
            }
        }
        return rows;
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString().trim());
                    current = new StringBuilder();
                } else {
                    current.append(ch);
                }
            }
        }
        fields.add(current.toString().trim());
        return fields.toArray(new String[0]);
    }

    private List<String[]> parseExcel(MultipartFile file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = wb.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();
            boolean first = true;
            for (Row row : sheet) {
                if (first) { first = false; continue; }
                int lastCell = row.getLastCellNum();
                String[] cols = new String[lastCell];
                for (int i = 0; i < lastCell; i++) {
                    Cell cell = row.getCell(i);
                    cols[i] = cell != null ? fmt.formatCellValue(cell).trim() : "";
                }
                rows.add(cols);
            }
        }
        return rows;
    }

    private Sheet createSheet(Workbook wb, String name, String[] headers) {
        Sheet sheet = wb.createSheet(name);
        CellStyle headerStyle = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        return sheet;
    }

    private void setCells(Row row, Object... values) {
        for (int i = 0; i < values.length; i++) {
            row.createCell(i).setCellValue(str(values[i]));
        }
    }

    private byte[] toBytes(Workbook wb) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        return out.toByteArray();
    }

    private String str(Object val) {
        return val != null ? val.toString() : "";
    }

    private String col(String[] cols, int index) {
        return index < cols.length ? (cols[index] != null ? cols[index].trim() : "") : "";
    }

    private BigDecimal parseBigDecimal(String val) {
        if (val == null || val.isBlank()) return BigDecimal.ZERO;
        try { return new BigDecimal(val); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private <T extends Enum<T>> T parseEnum(Class<T> clazz, String val, T defaultVal) {
        if (val == null || val.isBlank()) return defaultVal;
        try { return Enum.valueOf(clazz, val.toUpperCase()); } catch (Exception e) { return defaultVal; }
    }
}
