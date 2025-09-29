package com.leapfinance.ticketingsystem.repository;

import com.leapfinance.ticketingsystem.model.Priority;
import com.leapfinance.ticketingsystem.model.Ticket;
import com.leapfinance.ticketingsystem.model.TicketStatus;
import com.leapfinance.ticketingsystem.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByCreatedBy(User createdBy);
    
    List<Ticket> findByAssignedTo(User assignedTo);
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByPriority(Priority priority);
    
    List<Ticket> findByCreatedByAndStatus(User createdBy, TicketStatus status);
    
    List<Ticket> findByAssignedToAndStatus(User assignedTo, TicketStatus status);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "LOWER(t.subject) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Ticket> searchTickets(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:assignedTo IS NULL OR t.assignedTo = :assignedTo)")
    Page<Ticket> findTicketsWithFilters(@Param("status") TicketStatus status,
                                       @Param("priority") Priority priority,
                                       @Param("assignedTo") User assignedTo,
                                       Pageable pageable);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "t.createdBy = :user OR t.assignedTo = :user")
    List<Ticket> findTicketsForUser(@Param("user") User user);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    Long countByStatus(@Param("status") TicketStatus status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignedTo = :user AND t.status = :status")
    Long countByAssignedToAndStatus(@Param("user") User user, @Param("status") TicketStatus status);
}
