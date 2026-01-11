package com.project.demo.models;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


public class Account {
    private final UUID id;
    private BigDecimal balance;
    private final Instant addedDate;
    private final UUID userId;



    public Account(UUID id, UUID userId){

        this.userId = userId;
        this.id = id;
        this.balance = new BigDecimal("1000"); 
        this.addedDate = Instant.now();
    }
    public UUID getId(){return id;}
    public BigDecimal getBalance(){return balance;}
    public Instant getAddDate(){return addedDate;}
    public UUID getUserId(){return userId;}




    public boolean canAfford(BigDecimal amount){
        if(amount == null || amount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Please enter an amount.");
        }
        if(balance.compareTo(amount) < 0){
            throw new IllegalArgumentException("Amount can not be negative.");
        }
        return balance.compareTo(amount) >= 0;
    } 


    public void deduct(BigDecimal amount){
        if(amount == null){
            throw new IllegalArgumentException("Amount can not be null");
        }
        if(amount.compareTo(BigDecimal.ZERO) < 0){
            throw new IllegalArgumentException("Amount is below 0.");
        }
        if(balance.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Balance can not negative.");
        }
        if(!canAfford(amount)){
            throw new IllegalArgumentException("Insufficient balance. Have $" + balance + " but the cost is $" + amount);
        }
        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount){
        if(amount == null){
            throw new IllegalArgumentException("There is nothing to deposit.");
        }
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Invalid deposit amount.");
        }
        balance = balance.add(amount);
    }
}
