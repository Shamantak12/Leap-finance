package com.leapfinance.ticketingsystem.repository;

import com.leapfinance.ticketingsystem.model.Ticket;
import com.leapfinance.ticketingsystem.model.TicketRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TicketRatingRepository extends JpaRepository<TicketRating, Long> {
    
    Optional<TicketRating> findByTicket(Ticket ticket);
    
    boolean existsByTicket(Ticket ticket);
}
