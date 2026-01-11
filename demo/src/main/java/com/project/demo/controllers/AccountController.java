package com.project.demo.controllers;


import com.project.demo.dto.CreateAccountRequest;
import com.project.demo.models.Account;
import com.project.demo.services.BettingService;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final BettingService bettingService;


    public AccountController(BettingService bettingService){
        this.bettingService = bettingService;
    }

    @PostMapping
    public Account createAccount(@RequestBody CreateAccountRequest request){
        if(request == null){
            throw new IllegalArgumentException();
        }
        return bettingService.createAccount(request.getUserId());

    }

    @GetMapping("/{userId}")
    public Account getAccount(@PathVariable UUID userId) {
        Account account = bettingService.getAccount(userId);

        if(account == null){
            throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "The user couldn't be found inside the system: " + userId);
        }
        return account;
    }
    
    


}
