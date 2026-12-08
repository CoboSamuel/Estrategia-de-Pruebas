package com.financial.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.financial.commission.CommissionRatePolicy;
import com.financial.commission.CommissionService;
import com.financial.commission.TieredCommissionRatePolicy;

@Configuration
public class DemoConfiguration {

    @Bean
    CommissionRatePolicy commissionRatePolicy() {
        return new TieredCommissionRatePolicy();
    }

    @Bean
    CommissionService commissionService(CommissionRatePolicy ratePolicy) {
        return new CommissionService(ratePolicy);
    }
}
