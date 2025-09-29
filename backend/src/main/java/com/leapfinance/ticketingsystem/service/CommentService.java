package com.leapfinance.ticketingsystem.service;

import com.leapfinance.ticketingsystem.model.Comment;
import com.leapfinance.ticketingsystem.model.Ticket;
import com.leapfinance.ticketingsystem.model.User;
import com.leapfinance.ticketingsystem.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Comment createComment(Comment comment) {
        Comment savedComment = commentRepository.save(comment);
        
        // Send notification email to ticket creator and assignee
        emailService.sendCommentAddedNotification(savedComment);
        
        return savedComment;
    }
    
    public Comment updateComment(Comment comment) {
        return commentRepository.save(comment);
    }
    
    public void deleteComment(Long commentId) {
        commentRepository.deleteById(commentId);
    }
    
    public List<Comment> getCommentsByTicket(Ticket ticket) {
        return commentRepository.findCommentsByTicketOrderByCreatedAt(ticket);
    }
    
    public Long getCommentCountByTicket(Ticket ticket) {
        return commentRepository.countByTicket(ticket);
    }
}
