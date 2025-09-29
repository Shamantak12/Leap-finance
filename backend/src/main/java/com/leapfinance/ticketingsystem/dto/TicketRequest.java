package com.leapfinance.ticketingsystem.dto;

import com.leapfinance.ticketingsystem.model.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TicketRequest {
    
    @NotBlank
    @Size(max = 200)
    private String subject;
    
    @NotBlank
    @Size(max = 2000)
    private String description;
    
    @NotNull
    private Priority priority;
    
    public TicketRequest() {}
    
    public TicketRequest(String subject, String description, Priority priority) {
        this.subject = subject;
        this.description = description;
        this.priority = priority;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
