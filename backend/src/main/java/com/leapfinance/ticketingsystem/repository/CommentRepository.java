package com.leapfinance.ticketingsystem.repository;

import com.leapfinance.ticketingsystem.model.Comment;
import com.leapfinance.ticketingsystem.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByTicketOrderByCreatedAtAsc(Ticket ticket);
    
    @Query("SELECT c FROM Comment c WHERE c.ticket = :ticket ORDER BY c.createdAt ASC")
    List<Comment> findCommentsByTicketOrderByCreatedAt(@Param("ticket") Ticket ticket);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket = :ticket")
    Long countByTicket(@Param("ticket") Ticket ticket);
}
