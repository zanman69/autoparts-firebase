package com.example.vaadindashboard.repository;

import com.example.vaadindashboard.model.Ticket;
import com.example.vaadindashboard.model.TicketPriority;
import com.example.vaadindashboard.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, String>, JpaSpecificationExecutor<Ticket> {
    
    List<Ticket> findByStatusOrderByCreatedDateDesc(TicketStatus status);
    
    List<Ticket> findByPriorityOrderByCreatedDateDesc(TicketPriority priority);
    
    List<Ticket> findByRelatedBackorderIdOrderByCreatedDateDesc(Long backorderId);
}
