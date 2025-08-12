package com.iprody.crm.payment_service.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "spring.pagination")
public class PaginationConfig {
    private List<Integer> pageSizes;
    private int defaultPageNumber;

    public int getDefaultPageSize() {
        return pageSizes.getFirst();
    }
}
