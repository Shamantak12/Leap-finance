package com.leapfinance.ticketingsystem.service;

import com.leapfinance.ticketingsystem.model.*;
import com.leapfinance.ticketingsystem.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Ticket createTicket(Ticket ticket) {
        // Save the ticket first
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Send email notification
        try {
            emailService.sendTicketCreatedNotification(savedTicket);
        } catch (Exception e) {
            // Log error but don't fail the ticket creation
            System.err.println("Failed to send email notification: " + e.getMessage());
        }
        
        return savedTicket;
    }
    
    public Ticket updateTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }
    
    public void deleteTicket(Long ticketId) {
        ticketRepository.deleteById(ticketId);
    }
    
    public Optional<Ticket> getTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId);
    }
    
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
    
    public Page<Ticket> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }
    
    public List<Ticket> getTicketsByUser(User user) {
        return ticketRepository.findTicketsForUser(user);
    }
    
    public List<Ticket> getTicketsByCreatedBy(User user) {
        return ticketRepository.findByCreatedBy(user);
    }
    
    public List<Ticket> getTicketsByAssignedTo(User user) {
        return ticketRepository.findByAssignedTo(user);
    }
    
    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }
    
    public List<Ticket> getTicketsByPriority(Priority priority) {
        return ticketRepository.findByPriority(priority);
    }
    
    public List<Ticket> searchTickets(String searchTerm) {
        return ticketRepository.searchTickets(searchTerm);
    }
    
    public Page<Ticket> getTicketsWithFilters(TicketStatus status, Priority priority, User assignedTo, Pageable pageable) {
        return ticketRepository.findTicketsWithFilters(status, priority, assignedTo, pageable);
    }
    
    public Ticket assignTicket(Long ticketId, User assignee) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        ticket.setAssignedTo(assignee);
        ticket.setStatus(TicketStatus.IN_PROGRESS);
        
        Ticket updatedTicket = ticketRepository.save(ticket);
        emailService.sendTicketAssignedNotification(updatedTicket);
        
        return updatedTicket;
    }
    
    public Ticket updateTicketStatus(Long ticketId, TicketStatus status) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(status);
        
        Ticket updatedTicket = ticketRepository.save(ticket);
        
        if (oldStatus != status) {
            emailService.sendTicketStatusChangeNotification(updatedTicket, oldStatus);
        }
        
        return updatedTicket;
    }
    
    public Ticket updateTicketPriority(Long ticketId, Priority priority) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        
        ticket.setPriority(priority);
        return ticketRepository.save(ticket);
    }
    
    public Long getTicketCountByStatus(TicketStatus status) {
        return ticketRepository.countByStatus(status);
    }
    
    public Long getTicketCountByAssignedToAndStatus(User user, TicketStatus status) {
        return ticketRepository.countByAssignedToAndStatus(user, status);
    }
}
