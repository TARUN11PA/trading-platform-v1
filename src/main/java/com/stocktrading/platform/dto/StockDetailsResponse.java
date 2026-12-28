package com.stocktrading.platform.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class StockDetailsResponse {

    private  String symbol;
    private String exchange;
    private  String companyName;

    private BigDecimal lastPrice;
    private BigDecimal change;
    private BigDecimal percentageChange;
    private  BigDecimal previousClose;
    private  BigDecimal open;

    private BigDecimal dayLow;
    private BigDecimal dayHigh;

    private BigDecimal yearLow;
    private BigDecimal yearHigh;

    private BigDecimal volume;
    private  BigDecimal marketCap;

    private BigDecimal peRatio;
    private BigDecimal dividendYield;
    private BigDecimal bookValue;
    private BigDecimal earningsPerShare;

    private String sector;
    private String industry;

    private String lastUpdate;
    private String timestamp;


}
