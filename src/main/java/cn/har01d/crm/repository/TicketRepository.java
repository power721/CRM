package cn.har01d.crm.repository;

import cn.har01d.crm.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Page<Ticket> findByStatus(Ticket.TicketStatus status, Pageable pageable);
    Page<Ticket> findByPriority(Ticket.TicketPriority priority, Pageable pageable);
    Page<Ticket> findByCustomerId(Long customerId, Pageable pageable);
    Page<Ticket> findByAssigneeId(Long assigneeId, Pageable pageable);
    Page<Ticket> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    long countByStatus(Ticket.TicketStatus status);
}
