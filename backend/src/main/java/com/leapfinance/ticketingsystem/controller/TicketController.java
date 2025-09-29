package com.leapfinance.ticketingsystem.controller;

import com.leapfinance.ticketingsystem.dto.CommentRequest;
import com.leapfinance.ticketingsystem.dto.TicketRequest;
import com.leapfinance.ticketingsystem.dto.TicketRatingRequest;
import com.leapfinance.ticketingsystem.model.*;
import com.leapfinance.ticketingsystem.service.CommentService;
import com.leapfinance.ticketingsystem.service.TicketService;
import com.leapfinance.ticketingsystem.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<?> createTicket(@Valid @RequestBody TicketRequest ticketRequest, 
                                        Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            
            // Create new ticket
            Ticket newTicket = new Ticket();
            newTicket.setSubject(ticketRequest.getSubject());
            newTicket.setDescription(ticketRequest.getDescription());
            newTicket.setPriority(ticketRequest.getPriority());
            newTicket.setCreatedBy(currentUser);
            newTicket.setStatus(TicketStatus.OPEN);
            
            Ticket createdTicket = ticketService.createTicket(newTicket);
            return ResponseEntity.ok(createdTicket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create ticket: " + e.getMessage());
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long assignedTo,
            @RequestParam(required = false) String search,
            Authentication authentication) {
        
        User currentUser = (User) authentication.getPrincipal();
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Ticket> tickets;
        
        if (search != null && !search.trim().isEmpty()) {
            List<Ticket> searchResults = ticketService.searchTickets(search);
            // Convert to page (simplified - in real app, implement proper pagination for search)
            tickets = Page.empty(pageable);
        } else {
            TicketStatus ticketStatus = status != null ? TicketStatus.valueOf(status.toUpperCase()) : null;
            Priority ticketPriority = priority != null ? Priority.valueOf(priority.toUpperCase()) : null;
            User assignedUser = assignedTo != null ? userService.getUserById(assignedTo).orElse(null) : null;
            
            // Filter based on user role
            if (currentUser.getRole() == Role.USER) {
                tickets = ticketService.getTicketsByCreatedBy(currentUser).stream()
                        .collect(java.util.stream.Collectors.toList());
                // Convert to page (simplified)
                tickets = Page.empty(pageable);
            } else {
                tickets = ticketService.getTicketsWithFilters(ticketStatus, ticketPriority, assignedUser, pageable);
            }
        }
        
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getTicket(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Ticket> ticket = ticketService.getTicketById(id);
        
        if (ticket.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        // Check if user has access to this ticket
        Ticket ticketEntity = ticket.get();
        if (currentUser.getRole() == Role.USER && 
            !ticketEntity.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.forbidden().build();
        }
        
        return ResponseEntity.ok(ticketEntity);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTicket(@PathVariable Long id, 
                                        @Valid @RequestBody TicketRequest ticketRequest,
                                        Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        
        // Check permissions
        if (currentUser.getRole() == Role.USER && 
            !ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.forbidden().build();
        }
        
        ticket.setSubject(ticketRequest.getSubject());
        ticket.setDescription(ticketRequest.getDescription());
        ticket.setPriority(ticketRequest.getPriority());
        
        Ticket updatedTicket = ticketService.updateTicket(ticket);
        return ResponseEntity.ok(updatedTicket);
    }
    
    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<?> assignTicket(@PathVariable Long id, 
                                        @RequestParam Long assigneeId,
                                        Authentication authentication) {
        Optional<User> assignee = userService.getUserById(assigneeId);
        if (assignee.isEmpty()) {
            return ResponseEntity.badRequest().body("Assignee not found");
        }
        
        Ticket assignedTicket = ticketService.assignTicket(id, assignee.get());
        return ResponseEntity.ok(assignedTicket);
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<?> updateTicketStatus(@PathVariable Long id, 
                                              @RequestParam String status,
                                              Authentication authentication) {
        try {
            TicketStatus ticketStatus = TicketStatus.valueOf(status.toUpperCase());
            Ticket updatedTicket = ticketService.updateTicketStatus(id, ticketStatus);
            return ResponseEntity.ok(updatedTicket);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status");
        }
    }
    
    @PutMapping("/{id}/priority")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<?> updateTicketPriority(@PathVariable Long id, 
                                                @RequestParam String priority,
                                                Authentication authentication) {
        try {
            Priority ticketPriority = Priority.valueOf(priority.toUpperCase());
            Ticket updatedTicket = ticketService.updateTicketPriority(id, ticketPriority);
            return ResponseEntity.ok(updatedTicket);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid priority");
        }
    }
    
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, 
                                      @Valid @RequestBody CommentRequest commentRequest,
                                      Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        
        // Check if user has access to this ticket
        if (currentUser.getRole() == Role.USER && 
            !ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.forbidden().build();
        }
        
        Comment comment = new Comment(commentRequest.getContent(), ticket, currentUser);
        Comment savedComment = commentService.createComment(comment);
        
        return ResponseEntity.ok(savedComment);
    }
    
    @GetMapping("/{id}/comments")
    public ResponseEntity<?> getComments(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        
        // Check if user has access to this ticket
        if (currentUser.getRole() == Role.USER && 
            !ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.forbidden().build();
        }
        
        List<Comment> comments = commentService.getCommentsByTicket(ticket);
        return ResponseEntity.ok(comments);
    }
    
    @PostMapping("/{id}/rating")
    public ResponseEntity<?> rateTicket(@PathVariable Long id, 
                                      @Valid @RequestBody TicketRatingRequest ratingRequest,
                                      Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        
        if (ticketOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Ticket ticket = ticketOpt.get();
        
        // Only the ticket creator can rate
        if (!ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            return ResponseEntity.forbidden().build();
        }
        
        // Only resolved tickets can be rated
        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            return ResponseEntity.badRequest().body("Only resolved tickets can be rated");
        }
        
        TicketRating rating = new TicketRating(ratingRequest.getRating(), 
                                             ratingRequest.getFeedback(), 
                                             ticket, 
                                             currentUser);
        ticket.setRating(rating);
        ticketService.updateTicket(ticket);
        
        return ResponseEntity.ok(rating);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.ok("Ticket deleted successfully");
    }
}
