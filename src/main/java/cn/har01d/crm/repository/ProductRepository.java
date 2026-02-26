package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    List<Product> findByActiveTrue();
    Page<Product> findByActiveTrue(Pageable pageable);
    List<Product> findByCategory(String category);
    Page<Product> findByCategory(String category, Pageable pageable);
}
