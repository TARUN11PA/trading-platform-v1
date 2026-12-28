package com.stocktrading.platform.service;

import com.stocktrading.platform.dto.SearchResponseFromAPI;
//import com.stocktrading.platform.dto.SearchResposeFromAPI;
import com.stocktrading.platform.dto.StockDetailsResponse;
import com.stocktrading.platform.dto.StockResult;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class RestFetchService {
    private final RestClient restClient;
    public RestFetchService(RestClient marketDataRestClient) {

        this.restClient = marketDataRestClient;
    }

    public List<String> getCompanyNames(String q){
        System.out.println();
        List<String> names = new ArrayList<>();

        System.out.println("RestFetchService called: " + q);
       SearchResponseFromAPI searchResponseFromAPI =
               restClient.get().uri(uriBuilder -> uriBuilder
                         .path("/search")
                         .queryParam("q",q)
                         .build())
                . retrieve()
                .body(SearchResponseFromAPI.class);

        if (searchResponseFromAPI == null) {
            throw new IllegalStateException("Stock API returned an empty response");
        }

//       int countResults = searchResponseFromAPI.getTotalResults();

        List<StockResult> stockResults = searchResponseFromAPI.getResults();

        if (stockResults == null) {
            throw new IllegalStateException("Stock API returned empty Stock Results ");
        }

        for(StockResult stockResult : stockResults){
            names.add(stockResult.getCompany_name());
        }

        return names;//COMPLETED
    }


    public StockDetailsResponse getStockDetailsBySymbols(String symbol ,String exchange ){

        System.out.println("function called");
          String symbolAsPerExchange ;
              if(exchange.equalsIgnoreCase("BSE"))symbolAsPerExchange=(symbol.trim()+".BO").toUpperCase();
              else symbolAsPerExchange = (symbol.trim()+".NS").toUpperCase();

              JsonNode responseFromApi =
                      restClient.get().uri(uriBuilder -> uriBuilder
                        .path("/stock")
                        .queryParam("symbol", symbolAsPerExchange)
                        .build())
                .retrieve().body(JsonNode.class);

        if(responseFromApi == null) throw new IllegalArgumentException("No Stock with Given SYMBOL exists ");

        StockDetailsResponse stockDetailsResponse = new StockDetailsResponse();

        JsonNode data = responseFromApi.path("data");

        stockDetailsResponse.setSymbol(responseFromApi.path("symbol").asString());
        stockDetailsResponse.setExchange(responseFromApi.path("exchange").asString());
        stockDetailsResponse.setCompanyName(data.path("company_name").asString());

        stockDetailsResponse.setLastPrice(data.path("last_price").path("value").decimalValue());
        stockDetailsResponse.setChange(data.path("change").path("value").decimalValue());
        stockDetailsResponse.setPercentageChange(data.path("percent_change").path("value").decimalValue());
        stockDetailsResponse.setPreviousClose(data.path("previous_close").path("value").decimalValue());
        stockDetailsResponse.setOpen(data.path("open").path("value").decimalValue());

        stockDetailsResponse.setDayLow(data.path("day_low").path("value").decimalValue());
        stockDetailsResponse.setDayHigh(data.path("day_high").path("value").decimalValue());
        stockDetailsResponse.setYearLow(data.path("year_low").path("value").decimalValue());
        stockDetailsResponse.setYearHigh(data.path("year_high").path("value").decimalValue());

        stockDetailsResponse.setVolume(data.path("volume").path("value").decimalValue());
        stockDetailsResponse.setMarketCap(data.path("market_cap").path("value").decimalValue());

        stockDetailsResponse.setPeRatio(data.path("pe_ratio").path("value").decimalValue());
        stockDetailsResponse.setDividendYield(data.path("dividend_yield").path("value").decimalValue());
        stockDetailsResponse.setBookValue(data.path("book_value").path("value").decimalValue());
        stockDetailsResponse.setEarningsPerShare(data.path("earnings_per_share").path("value").decimalValue());

        stockDetailsResponse.setSector(data.path("sector").asString());
        stockDetailsResponse.setIndustry(data.path("industry").asString());

        stockDetailsResponse.setLastUpdate(data.path("last_update").asString());
        stockDetailsResponse.setTimestamp(data.path("timestamp").asString());

        return stockDetailsResponse;


    }
    //

}
