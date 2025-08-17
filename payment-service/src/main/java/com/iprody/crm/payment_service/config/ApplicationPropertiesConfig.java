package com.iprody.crm.payment_service.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "spring.app")
public class ApplicationPropertiesConfig {

    private final Pagination pagination;
    private final String traceIdHeaderName;
    private final String traceIdLabelName;

    @Getter
    @RequiredArgsConstructor
    public static class Pagination {
        private final List<Integer> pageSizes;
        private final int defaultPageNumber;

        public int getDefaultPageSize() {
            return pageSizes.getFirst();
        }
    }
}
