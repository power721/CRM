package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByActiveTrue();
    List<Product> findByCategory(String category);
}
