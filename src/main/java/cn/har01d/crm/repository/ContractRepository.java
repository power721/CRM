package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Contract;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    Page<Contract> findByCustomerId(Long customerId, Pageable pageable);
    Page<Contract> findByStatus(Contract.ContractStatus status, Pageable pageable);
    Page<Contract> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    long countByStatus(Contract.ContractStatus status);
    List<Contract> findByStatusAndEndDateBefore(Contract.ContractStatus status, LocalDate date);
    List<Contract> findByStatusAndEndDateBetween(Contract.ContractStatus status, LocalDate from, LocalDate to);
}
