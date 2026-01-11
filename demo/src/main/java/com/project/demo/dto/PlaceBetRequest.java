package com.project.demo.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class PlaceBetRequest {
    private UUID userId;
    private UUID marketId;
    private boolean predictedOutcome;
    private BigDecimal amount;



    public PlaceBetRequest(){}

    public UUID getUserId(){return userId;}
    public void setUserId(UUID userId){this.userId = userId;}


    public UUID getMarketId(){return marketId;}
    public void setMarketId(UUID marketId){this.marketId = marketId;}

    public boolean getPredictedOutcome(){return predictedOutcome;}
    public void setPredictedOutcome(boolean predictedOutcome){this.predictedOutcome = predictedOutcome;}

    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal amount){this.amount = amount;}
}
