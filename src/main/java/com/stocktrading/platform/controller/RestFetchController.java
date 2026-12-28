package com.stocktrading.platform.controller;

import com.stocktrading.platform.dto.StockDetailsResponse;
import com.stocktrading.platform.service.RestFetchService;
import jakarta.validation.constraints.Null;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/public/fetch")
public class RestFetchController {

   private final RestFetchService restFetchService ;

    public RestFetchController(RestFetchService restFetchService) {
        this.restFetchService = restFetchService;
    }

    @GetMapping("/all_possible_company")
//    http://localhost:8080/api/public/fetch/all_possible_company?q=The Tata Power Company Limited
    public List<String> getAllCompanyNames(@RequestParam String q){
        if(q == null || q.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No Variable Entered"
            );
        return restFetchService.getCompanyNames(q.trim());
    }

    @GetMapping("/stock")
//    http://localhost:8080/api/public/fetch/stock?symbol=TATAPOWER&exchangeName=NSE
    public StockDetailsResponse getStockDetailsBySymbols(
            @RequestParam String symbol , @RequestParam(defaultValue = "NSE") String exchangeName){
        if(symbol == null || symbol.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No Company Name/Symbol Entered"
            );
        exchangeName = exchangeName.trim();


        if (!exchangeName.equalsIgnoreCase("NSE")  && !exchangeName.equalsIgnoreCase("BSE")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid exchange"
            );
        }

        return restFetchService.getStockDetailsBySymbols(symbol,exchangeName);
    }
    //
}
