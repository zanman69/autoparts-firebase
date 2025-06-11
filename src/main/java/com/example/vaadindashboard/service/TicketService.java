package com.example.vaadindashboard.service;

import com.example.vaadindashboard.model.Ticket;
import com.example.vaadindashboard.model.TicketPriority;
import com.example.vaadindashboard.model.TicketStatus;
import com.example.vaadindashboard.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    public Optional<Ticket> findById(String id) {
        return ticketRepository.findById(id);
    }

    @Transactional
    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            // createdDate is automatically set by the entity
        }
        return ticketRepository.save(ticket);
    }

    @Transactional
    public void delete(Ticket ticket) {
        ticketRepository.delete(ticket);
    }

    @Transactional
    public Ticket updateStatus(String ticketId, TicketStatus status) {
        return ticketRepository.findById(ticketId).map(ticket -> {
            ticket.setStatus(status);
            return ticketRepository.save(ticket);
        }).orElseThrow(() -> new IllegalArgumentException("Ticket not found with id: " + ticketId));
    }

    public List<Ticket> findByStatus(TicketStatus status) {
        return ticketRepository.findByStatusOrderByCreatedDateDesc(status);
    }

    public List<Ticket> findByPriority(TicketPriority priority) {
        return ticketRepository.findByPriorityOrderByCreatedDateDesc(priority);
    }

    public List<Ticket> findByBackorderId(Long backorderId) {
        return ticketRepository.findByRelatedBackorderIdOrderByCreatedDateDesc(backorderId);
    }
}
