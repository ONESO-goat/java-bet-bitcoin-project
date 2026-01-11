package com.project.demo.controllers;
/*
POST /bets          - Place a bet
GET /bets?userId={uuid}     - Get user's bets (optional)
GET /bets?marketId={uuid}   - Get market's bets (optional)
*/


import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;


import com.project.demo.dto.PlaceBetRequest;
import com.project.demo.models.Position;
import com.project.demo.services.BettingService;

@RequestMapping("/bets")
@RestController
public class BetController {
    private final BettingService betting;

    public BetController(BettingService bettingService){
        this.betting = bettingService;
    }

    @PostMapping
    public ResponseEntity<Position> placeBet(@RequestBody PlaceBetRequest request){
        if(request.getMarketId() == null || request.getUserId() == null){
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "userId or MarketId couldn't be found in the system."
            );
        }
            Position result = betting.placeBet(
                request.getUserId(), 
                request.getMarketId(), 
                request.getPredictedOutcome(),
                 request.getAmount());

            return ResponseEntity.status(HttpStatus.CREATED).body(result);

    }

    @GetMapping
    public List<Position> getBets(@RequestParam(required = false) UUID userId, @RequestParam(required = false) UUID marketId){
        if(userId != null && marketId != null){
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot check two bets at the same time."
            );
        }
        if(userId!=null){
            return betting.getUserPositions(userId);
        } else if(marketId !=null){
            return betting.getMarketPositions(marketId);
        } else {return betting.getPosition();}
    }



}
