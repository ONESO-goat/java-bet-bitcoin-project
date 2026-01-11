package com.project.demo.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.project.demo.models.*;

public class BettingServiceTest {
    public static void main(String args[]) {
        BettingService service = new BettingService();
        UUID aliceUuid = UUID.randomUUID();
        UUID bobUuid = UUID.randomUUID();
        UUID market1 = UUID.randomUUID();
        UUID market2 = UUID.randomUUID();
        
        // Create accounts
        Account alice = new Account(aliceUuid, market1);
        Account bob = new Account(bobUuid, market2);
        service.addAccount(alice);
        service.addAccount(bob);
        
        // Create market
        UUID mainMarket = UUID.randomUUID();
        Instant tomorrow = Instant.now().plus(java.time.Duration.ofDays(1));
        Market market = new Market(mainMarket, "Will it rain?", tomorrow);
        service.addMarket(market);
        
        // Place bets
        Position p1 = service.placeBet(aliceUuid, mainMarket, true, new BigDecimal("100"));
        Position p2 = service.placeBet(bobUuid, mainMarket, false, new BigDecimal("200"));
        Position p4 = service.placeBet(bobUuid, mainMarket, false, new BigDecimal("200"));
        
        System.out.println("Alice's balance: " + alice.getBalance());  // Should be 900
        System.out.println("Bob's balance: " + bob.getBalance());      // Should be 800
        System.out.println("Total positions: " + service.getPosition().size());  // Should be 2
    }
}
