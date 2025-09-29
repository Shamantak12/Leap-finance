package com.leapfinance.ticketingsystem.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TicketRatingRequest {
    
    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;
    
    private String feedback;
    
    public TicketRatingRequest() {}
    
    public TicketRatingRequest(Integer rating, String feedback) {
        this.rating = rating;
        this.feedback = feedback;
    }
    
    public Integer getRating() {
        return rating;
    }
    
    public void setRating(Integer rating) {
        this.rating = rating;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
}
