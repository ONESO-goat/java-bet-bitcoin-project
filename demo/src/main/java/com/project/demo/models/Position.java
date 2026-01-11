package com.project.demo.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Position {
    private final UUID id;
    private final UUID userId;
    private final UUID marketId;
    private final boolean predictedOutcome;  // true = YES, false = NO
    private final BigDecimal amount;
    private final Instant placedAt;

    public Position(UUID id, UUID userId, UUID marketId, boolean predictedOutcome, BigDecimal amount){


        if(amount.compareTo(new BigDecimal("5.00")) <= 0){
            throw new IllegalArgumentException("Please insert an amount above zero.");
        }

        this.id = id;
        this.predictedOutcome = predictedOutcome;
        this.userId = userId;
        this.amount = amount;
        this.marketId = marketId;
        this.placedAt = Instant.now();
    }

    public UUID getId(){return id;}
    public UUID getUserId(){return userId;}
    public UUID getMarketId(){return marketId;}
    public BigDecimal getAmount(){return amount;}
    public boolean getPredictedOutcome(){return predictedOutcome;}
    public Instant getPlaceAt(){return placedAt;}

    public boolean isWinner(boolean actualOutcome){
        return predictedOutcome == actualOutcome;
    }


}
