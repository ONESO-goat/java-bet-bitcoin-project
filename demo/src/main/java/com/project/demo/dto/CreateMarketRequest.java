package com.project.demo.dto;

import java.time.Instant;

public class CreateMarketRequest {
    private String question;
    private Instant closingTime;

    public CreateMarketRequest(){}


    public String getQuestion(){return question;}
    public void setQuestion(String question){
        this.question = question;
    }
    public Instant getClosingTime(){return closingTime;}
    public void setClosingTime(Instant closingTime){
        this.closingTime = closingTime;
    }


}

