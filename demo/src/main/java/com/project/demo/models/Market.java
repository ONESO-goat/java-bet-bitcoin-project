package com.project.demo.models;


import java.time.Instant;
import java.util.UUID;


public class Market {

    private final UUID id;
    private MarketState status;
    private final String question;

    private final Instant closingTime;
    private final Instant createdAt;
    private Boolean resolvedOutcome;


    public Market(UUID id, String question, Instant closingTime){
        if(question == null || question.isBlank()){
            throw new IllegalArgumentException("Please provide required details");
        }
        if(closingTime == null || closingTime.isBefore(Instant.now())){
            throw new IllegalArgumentException("The closing date has to be valid.");
        }
        this.question = question;
        this.id = id;
        this.createdAt = Instant.now();
        this.closingTime = closingTime;
        this.status = MarketState.OPEN;
        this.resolvedOutcome = null;
    }
    public UUID getID(){return id;}
    public MarketState getStatus(){return status;}
    public void setStatus(MarketState newStatus){this.status = newStatus;}
    public String getQuestion(){return question;}
    public Instant getClosingTime(){return closingTime;}
    public Boolean getResolvedOutcome(){return resolvedOutcome;}
    public Instant getCreationDate(){return createdAt;}

    public void resolve(Boolean outcome){
        if(outcome == null){
            throw new IllegalArgumentException("Outcome haven't been determined yet.");
        }
        if(status != MarketState.CLOSED){
            throw new IllegalStateException("Can't resolve the market, Currect status: " + status);
        }

        resolvedOutcome = outcome;
        status = MarketState.RESOLVED;
    }

    public void close(){
        if(status != MarketState.OPEN){
            throw new IllegalStateException("Market isn't open. Current status: " + status);
        }

        status = MarketState.CLOSED;
    }

}
