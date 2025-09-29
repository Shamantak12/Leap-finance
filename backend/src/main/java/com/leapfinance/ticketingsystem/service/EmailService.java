package com.leapfinance.ticketingsystem.service;

import com.leapfinance.ticketingsystem.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendTicketCreatedNotification(Ticket ticket) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(ticket.getCreatedBy().getEmail());
        message.setSubject("Ticket Created - #" + ticket.getId());
        message.setText("Your ticket has been created successfully.\n\n" +
                       "Ticket ID: #" + ticket.getId() + "\n" +
                       "Subject: " + ticket.getSubject() + "\n" +
                       "Priority: " + ticket.getPriority() + "\n" +
                       "Status: " + ticket.getStatus() + "\n\n" +
                       "We will get back to you soon.");
        
        mailSender.send(message);
    }
    
    public void sendTicketAssignedNotification(Ticket ticket) {
        if (ticket.getAssignedTo() != null) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getAssignedTo().getEmail());
            message.setSubject("Ticket Assigned - #" + ticket.getId());
            message.setText("A new ticket has been assigned to you.\n\n" +
                           "Ticket ID: #" + ticket.getId() + "\n" +
                           "Subject: " + ticket.getSubject() + "\n" +
                           "Priority: " + ticket.getPriority() + "\n" +
                           "Created by: " + ticket.getCreatedBy().getFullName() + "\n" +
                           "Description: " + ticket.getDescription());
            
            mailSender.send(message);
        }
    }
    
    public void sendTicketStatusChangeNotification(Ticket ticket, TicketStatus oldStatus) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(ticket.getCreatedBy().getEmail());
        message.setSubject("Ticket Status Updated - #" + ticket.getId());
        message.setText("Your ticket status has been updated.\n\n" +
                       "Ticket ID: #" + ticket.getId() + "\n" +
                       "Subject: " + ticket.getSubject() + "\n" +
                       "Previous Status: " + oldStatus + "\n" +
                       "New Status: " + ticket.getStatus() + "\n\n" +
                       "Thank you for your patience.");
        
        mailSender.send(message);
    }
    
    public void sendCommentAddedNotification(Comment comment) {
        Ticket ticket = comment.getTicket();
        User commenter = comment.getUser();
        
        // Send to ticket creator if they're not the commenter
        if (!ticket.getCreatedBy().getId().equals(commenter.getId())) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getCreatedBy().getEmail());
            message.setSubject("New Comment on Ticket #" + ticket.getId());
            message.setText("A new comment has been added to your ticket.\n\n" +
                           "Ticket ID: #" + ticket.getId() + "\n" +
                           "Subject: " + ticket.getSubject() + "\n" +
                           "Comment by: " + commenter.getFullName() + "\n" +
                           "Comment: " + comment.getContent());
            
            mailSender.send(message);
        }
        
        // Send to assignee if they exist and are not the commenter
        if (ticket.getAssignedTo() != null && 
            !ticket.getAssignedTo().getId().equals(commenter.getId()) &&
            !ticket.getAssignedTo().getId().equals(ticket.getCreatedBy().getId())) {
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(ticket.getAssignedTo().getEmail());
            message.setSubject("New Comment on Assigned Ticket #" + ticket.getId());
            message.setText("A new comment has been added to your assigned ticket.\n\n" +
                           "Ticket ID: #" + ticket.getId() + "\n" +
                           "Subject: " + ticket.getSubject() + "\n" +
                           "Comment by: " + commenter.getFullName() + "\n" +
                           "Comment: " + comment.getContent());
            
            mailSender.send(message);
        }
    }
    
    public void sendTicketResolvedNotification(Ticket ticket) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(ticket.getCreatedBy().getEmail());
        message.setSubject("Ticket Resolved - #" + ticket.getId());
        message.setText("Your ticket has been resolved.\n\n" +
                       "Ticket ID: #" + ticket.getId() + "\n" +
                       "Subject: " + ticket.getSubject() + "\n" +
                       "Resolved by: " + ticket.getAssignedTo().getFullName() + "\n\n" +
                       "Please rate your experience and provide feedback.");
        
        mailSender.send(message);
    }
}
