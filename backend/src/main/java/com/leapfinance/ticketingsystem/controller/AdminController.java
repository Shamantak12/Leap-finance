package com.leapfinance.ticketingsystem.controller;

import com.leapfinance.ticketingsystem.model.TicketStatus;
import com.leapfinance.ticketingsystem.service.TicketService;
import com.leapfinance.ticketingsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Ticket statistics
        stats.put("totalTickets", ticketService.getAllTickets().size());
        stats.put("openTickets", ticketService.getTicketCountByStatus(TicketStatus.OPEN));
        stats.put("inProgressTickets", ticketService.getTicketCountByStatus(TicketStatus.IN_PROGRESS));
        stats.put("resolvedTickets", ticketService.getTicketCountByStatus(TicketStatus.RESOLVED));
        stats.put("closedTickets", ticketService.getTicketCountByStatus(TicketStatus.CLOSED));
        
        // User statistics
        stats.put("totalUsers", userService.getAllUsers().size());
        stats.put("supportAgents", userService.getSupportAgents().size());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/tickets/overview")
    public ResponseEntity<?> getTicketsOverview() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }
    
    @GetMapping("/users/overview")
    public ResponseEntity<?> getUsersOverview() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
}
