package com.project.demo.services;

import com.project.demo.models.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class BettingService {
    private Map<UUID, Account> accounts = new HashMap<>();
    private Map<UUID, Market> markets = new HashMap<>();
    private List<Position> positions = new ArrayList<>();


    
    public Account createAccount(UUID userId){
    if(accounts.containsKey(userId)){
        throw new IllegalArgumentException("This user already has an account.");
    }
    UUID accountId = UUID.randomUUID();
    Account account = new Account(accountId, userId);
    accounts.put(userId, account);
    return account;
}

    public Market createMarket(String question, Instant closingTime) {
        UUID marketId = UUID.randomUUID();
        Market market = new Market(marketId, question, closingTime);
        markets.put(marketId, market);
        return market;
    }

    public Position placeBet(UUID userId, UUID marketId, Boolean predictedOutcome, BigDecimal amount){

        Account user = accounts.get(userId);
        if(user == null){
            throw new IllegalArgumentException("User couldn't be found: "+ userId);
        }
        Market market = markets.get(marketId);
        if(market == null){
            throw new IllegalArgumentException("Market couldn't be found: "+marketId);
        }

        if(market.getStatus() != MarketState.OPEN){
            throw new IllegalStateException("The market isn't open. Status: " + market.getStatus());
        }

        for (Position existing : positions){
            if(existing.getUserId() == userId && existing.getMarketId() == marketId){
                throw new IllegalStateException("User already placed a bet.");
            }
        }
        if(!user.canAfford(amount)){
            throw new IllegalStateException("Insufficient amount of funds.");
        }

        user.deduct(amount);

        UUID postionID = UUID.randomUUID();
        Position position = new Position(postionID, userId, marketId, predictedOutcome, amount);

        positions.add(position);

        return position;
        

        

    }

    public void addAccount(Account account){
        accounts.put(account.getUserId(), account);
    }

    public void addMarket(Market market){
        markets.put(market.getID(), market);
    }

    public Market getMarket(UUID marketId){return markets.get(marketId);}
    public Account getAccount(UUID userId){return accounts.get(userId);}
    public List<Position> getPosition(){return new ArrayList<>(positions);}
    
 
    //1: obvious answer seems to be option B, lets the program breath and avoid inaccurate pay outs. 2: If noone placed a bet, I can only guess it'll throw an error on how there's nothing to payout or not enough bets. 3: My guess is that no one really gains anything
    //Questions answered ^
public void settle(UUID marketId) {
    // Step 1: Get the market
    Market market = markets.get(marketId);
    if (market == null) {
        throw new IllegalArgumentException("Market not found: " + marketId.toString());
    }
    
    // Step 2: Validate market is RESOLVED
    if (market.getStatus() != MarketState.RESOLVED) {
        throw new IllegalStateException(
            "Cannot settle market that is not resolved. Current state: " + market.getStatus()
        );
    }


    // Step 3: Get the actual outcome (what really happened)
    Boolean actualOutcome = market.getResolvedOutcome();
    if (actualOutcome == null) {
        throw new IllegalStateException("Market is resolved but outcome is null");
    }
    
    // Step 4: Get all positions for this market
    List<Position> marketPositions = new ArrayList<>();
    for (Position position : positions) {
        if (position.getMarketId() == marketId) {
            marketPositions.add(position);
        }
    }
    
    // Step 5: Handle edge case - no bets
    if (marketPositions.isEmpty()) {
        market.setStatus(MarketState.SETTLED);
        return;  // Nothing to settle
    }
    
    // Step 6: Separate winners and losers
    List<Position> winners = new ArrayList<>();
    List<Position> losers = new ArrayList<>();
    
    for (Position position : marketPositions) {
        if (position.isWinner(actualOutcome)) {
            winners.add(position);
        } else {
            losers.add(position);
        }
    }
    
    // Step 7: Calculate pools
    BigDecimal winningPool = BigDecimal.ZERO;
    BigDecimal losingPool = BigDecimal.ZERO;
    
    for (Position winner : winners) {
        winningPool = winningPool.add(winner.getAmount());
    }
    
    for (Position loser : losers) {
        losingPool = losingPool.add(loser.getAmount());
    }
    
    // Step 8: Handle edge case - everyone bet the same side
    if (winners.isEmpty()) {
        // Everyone lost - return money to losers
        for (Position loser : losers) {
            Account account = accounts.get(loser.getUserId());
            account.deposit(loser.getAmount());
        }
        market.setStatus(MarketState.SETTLED);
        return;
    }
    
    if (losers.isEmpty()) {
        // Everyone won (no losers) - just return their money
        for (Position winner : winners) {
            Account account = accounts.get(winner.getUserId());
            account.deposit(winner.getAmount());
        }
        market.setStatus(MarketState.SETTLED);
        return;
    }
    
    // Step 9: Pay winners proportionally
    for (Position winner : winners) {
        Account account = accounts.get(winner.getUserId());
        
        
        // Calculate this winner's share of the losing pool
        // Formula: (myBet / totalWinningPool) * losingPool
        BigDecimal proportion = winner.getAmount().divide(winningPool, 10, java.math.RoundingMode.HALF_UP);
        BigDecimal shareOfLosingPool = proportion.multiply(losingPool);
        
        // Total payout = original bet + share of losing pool
        BigDecimal payout = winner.getAmount().add(shareOfLosingPool);
        
        account.deposit(payout);
    }
    
    // Step 10: Mark market as settled
    market.setStatus(MarketState.SETTLED);
}


public List<Position> getUserPositions(UUID userId){
    return positions.stream().filter(p -> p.getUserId().equals(userId)).toList();
}

public List<Position> getMarketPositions(UUID marketId){
    return positions.stream().filter(p -> p.getMarketId().equals(marketId)).toList();
}

}
