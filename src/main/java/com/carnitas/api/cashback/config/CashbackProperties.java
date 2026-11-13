package com.carnitas.api.cashback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "carnitas.cashback")
public record CashbackProperties(@DefaultValue("0.01") BigDecimal tasa) {
}
