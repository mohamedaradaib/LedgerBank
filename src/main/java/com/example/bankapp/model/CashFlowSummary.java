package com.example.bankapp.model;

import java.math.BigDecimal;

public record CashFlowSummary(BigDecimal income, BigDecimal expenses, BigDecimal net) {
}
