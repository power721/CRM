package cn.har01d.crm.controller;

import cn.har01d.crm.service.ImportExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/import-export")
public class ImportExportController {

    private final ImportExportService service;

    public ImportExportController(ImportExportService service) {
        this.service = service;
    }

    // ==================== CSV EXPORT ====================

    @GetMapping("/export/{entity}/csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable String entity) {
        byte[] data = switch (entity) {
            case "customers" -> service.exportCustomersCsv();
            case "contacts" -> service.exportContactsCsv();
            case "deals" -> service.exportDealsCsv();
            case "products" -> service.exportProductsCsv();
            default -> null;
        };
        if (data == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + entity + ".csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(data);
    }

    // ==================== EXCEL EXPORT ====================

    @GetMapping("/export/{entity}/excel")
    public ResponseEntity<byte[]> exportExcel(@PathVariable String entity) throws IOException {
        byte[] data = switch (entity) {
            case "customers" -> service.exportCustomersExcel();
            case "contacts" -> service.exportContactsExcel();
            case "deals" -> service.exportDealsExcel();
            case "products" -> service.exportProductsExcel();
            default -> null;
        };
        if (data == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + entity + ".xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    // ==================== IMPORT ====================

    @PostMapping("/import/{entity}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> importData(@PathVariable String entity, @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }
        try {
            String filename = file.getOriginalFilename();
            boolean isExcel = filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"));
            int count = switch (entity) {
                case "customers" -> isExcel ? service.importCustomersExcel(file) : service.importCustomersCsv(file);
                case "contacts" -> isExcel ? service.importContactsExcel(file) : service.importContactsCsv(file);
                case "deals" -> isExcel ? service.importDealsExcel(file) : service.importDealsCsv(file);
                case "products" -> isExcel ? service.importProductsExcel(file) : service.importProductsCsv(file);
                default -> -1;
            };
            if (count < 0) return ResponseEntity.notFound().build();
            return ResponseEntity.ok(Map.of("imported", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Import failed: " + e.getMessage()));
        }
    }
}
