package cn.har01d.crm.repository;

import cn.har01d.crm.entity.SlaPolicy;
import cn.har01d.crm.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {
    List<SlaPolicy> findByActiveTrue();
    Optional<SlaPolicy> findByPriorityAndActiveTrue(Ticket.TicketPriority priority);
}
