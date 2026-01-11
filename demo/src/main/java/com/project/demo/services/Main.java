package com.project.demo.services;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.project.demo.models.*;

public class Main {
    public static void main(String args) {
        BettingService service = new BettingService();
        UUID aliceUuid = UUID.randomUUID();
        UUID account1Uuid = UUID.randomUUID();


        UUID charlieUuid = UUID.randomUUID();
        UUID account2Uuid = UUID.randomUUID();


        UUID bobUuid = UUID.randomUUID();
        UUID account3Uuid = UUID.randomUUID();


        // Create users
        Account alice = new Account(account1Uuid, aliceUuid);
        Account bob = new Account(account3Uuid, bobUuid);
        Account charlie = new Account(account2Uuid, charlieUuid);
        
        service.addAccount(alice);
        service.addAccount(bob);
        service.addAccount(charlie);
        
        // Create market
        Instant tomorrow = Instant.now().plus(java.time.Duration.ofDays(1));
        UUID mainMarketUuid = UUID.randomUUID();
        Market market = new Market(mainMarketUuid, "Will it rain?", tomorrow);
        service.addMarket(market);
        
        // Place bets
        service.placeBet(account1Uuid, mainMarketUuid, true, new BigDecimal("100"));   // Alice bets $100 YES
        service.placeBet(bobUuid, mainMarketUuid, false, new BigDecimal("400"));  // Bob bets $400 NO
        service.placeBet(charlieUuid, mainMarketUuid, true, new BigDecimal("500"));   // Charlie bets $500 YES
        
        System.out.println("After bets:");
        System.out.println("Alice: " + alice.getBalance());    // 900
        System.out.println("Bob: " + bob.getBalance());        // 600
        System.out.println("Charlie: " + charlie.getBalance()); // 500
        
        // Close and resolve market (YES wins)
        market.close();
        market.resolve(true);
        
        // Settle
        service.settle(mainMarketUuid);
        
        System.out.println("\nAfter settlement (YES won):");
        System.out.println("Alice: " + alice.getBalance());    // Should be ~966.67
        System.out.println("Bob: " + bob.getBalance());        // Still 600 (lost)
        System.out.println("Charlie: " + charlie.getBalance()); // Should be ~1333.33
    }
}
