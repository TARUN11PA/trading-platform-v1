package com.stocktrading.platform.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StockResult {
    private String symbol ;

    @JsonProperty("company_name")
    private  String company_name;

    @JsonProperty("match_type")
    private String match_type;

    private  String source;
    private String api_url;
    private String nse_url;
    private String bse_url;

}
