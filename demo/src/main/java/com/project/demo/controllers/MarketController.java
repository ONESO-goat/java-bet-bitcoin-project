package com.project.demo.controllers;

import com.project.demo.dto.CreateMarketRequest;
import com.project.demo.dto.ResolveMarketRequest;
import com.project.demo.models.*;
import com.project.demo.services.BettingService;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;




/* 
POST /markets - Create a market
GET /markets/{marketId} - Get market details
POST /markets/{marketId}/close - Close betting
POST /markets/{marketId}/resolve - Declare outcome
POST /markets/{marketId}/settle - Pay winners
*/

@RequestMapping("/markets")
@RestController
public class MarketController {
    private final BettingService betting;

    public MarketController(BettingService bettingService){
        this.betting = bettingService;
    }

    @PostMapping
    public Market createMarket(@RequestBody CreateMarketRequest request) {
        if(request == null){
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "The request couldn't be found during the 'CREATION' process: => " + request
            );
        }
        System.out.println("Question: " + request.getQuestion());
        System.out.println("Closing time: " + request.getClosingTime());
        return betting.createMarket(request.getQuestion(), request.getClosingTime());
        
    }
    



    @GetMapping("/{marketId}")
    public ResponseEntity<Market> getMarketInformation(@PathVariable UUID marketId) {
        Market theMarket = getMarketOrThrow(marketId);
        return ResponseEntity.ok(theMarket);
    }


    @PostMapping("/{marketId}/close")
    public Market closeMarket(@PathVariable UUID marketId) {

        Market theMarket = getMarketOrThrow(marketId);

        if(theMarket.getStatus() == MarketState.CLOSED){
            throw new ResponseStatusException(
                HttpStatus.ALREADY_REPORTED,
                "This market is already closed"
            );
        }

        if(theMarket.getStatus() == MarketState.RESOLVED){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot close the market while processing the 'RESOLVED' phase."
            );
        }

        theMarket.close();
        return theMarket;
        
        
        
    }


    @PostMapping("/{marketId}/settle")
    public ResponseEntity<?> settleMarket(@PathVariable UUID marketId) {
        getMarketOrThrow(marketId);

        try{
        betting.settle(marketId);
        return ResponseEntity.accepted().body("The market was successfully 'SETTLED'✅");
    }

        catch(Exception e){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, 
                "Unexplained error when trying to settle the market: => ", e
            );
        }
    }

    @PostMapping("/{marketId}/resolve")
    public ResponseEntity<?> resolveTheMarket(@PathVariable UUID marketId, @RequestBody ResolveMarketRequest request) {
        if(request == null){
            throw new IllegalArgumentException("Error when grabbing the request");
        }
        
        Market theMarket = getMarketOrThrow(marketId);
        
        if(theMarket.getStatus() == MarketState.RESOLVED){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This market is already being resolved: => '" + theMarket.getStatus() + "'"
            );
        }


        if(theMarket.getStatus() != MarketState.CLOSED){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "This market is not closed so it can not be resolved: => '" + theMarket.getStatus() + "'"
            );
        }

        try{
            theMarket.resolve(request.getOutcome());
            return ResponseEntity.accepted().body("Market status successfully 'RESOLVED'");}
        catch(Exception e){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, 
                "Unexplained error when trying to 'RESOLVE' the market, details: => ", e
            );
        }
    }
    

    private Market getMarketOrThrow(UUID marketId) {
    if (marketId == null) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Market ID cannot be null"
        );
    }
    
    Market market = betting.getMarket(marketId);
    if (market == null) {
        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Market not found: " + marketId
        );
    }
    
    return market;
}
    
    
}

/* 
For this part, Can i not just make it a method since its repeated, Would liekly make the system faster.


if(marketId == null){
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "The market couldn't be found during the 'SETTLE' process."
            );
        }
        
        Market theMarket = betting.getMarket(marketId);
        if(theMarket == null){
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "This market doesn't exist: => " + marketId
            );
        }*/
