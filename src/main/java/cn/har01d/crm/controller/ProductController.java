package cn.har01d.crm.controller;

import cn.har01d.crm.dto.ProductDTO;
import cn.har01d.crm.entity.Product;
import cn.har01d.crm.repository.ProductRepository;
import cn.har01d.crm.vo.ProductVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<ProductVO> list(@RequestParam(required = false) String search,
                                @RequestParam(required = false) String category,
                                @RequestParam(required = false) Boolean activeOnly,
                                Pageable pageable) {
        Page<Product> products;
        if (search != null && !search.isBlank()) {
            products = repository.findByNameContainingIgnoreCase(search, pageable);
        } else if (category != null && !category.isBlank()) {
            products = repository.findByCategory(category, pageable);
        } else if (Boolean.TRUE.equals(activeOnly)) {
            products = repository.findByActiveTrue(pageable);
        } else {
            products = repository.findAll(pageable);
        }
        return products.map(ProductVO::from);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductVO> get(@PathVariable Long id) {
        return repository.findById(id)
                .map(p -> ResponseEntity.ok(ProductVO.from(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ProductVO create(@Valid @RequestBody ProductDTO dto) {
        Product product = new Product();
        product.setName(dto.name());
        product.setDescription(dto.description());
        product.setPrice(dto.price());
        product.setCategory(dto.category());
        product.setSku(dto.sku());
        product.setActive(dto.active());
        return ProductVO.from(repository.save(product));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProductVO> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        return repository.findById(id).map(existing -> {
            existing.setName(dto.name());
            existing.setDescription(dto.description());
            existing.setPrice(dto.price());
            existing.setCategory(dto.category());
            existing.setSku(dto.sku());
            existing.setActive(dto.active());
            return ResponseEntity.ok(ProductVO.from(repository.save(existing)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
