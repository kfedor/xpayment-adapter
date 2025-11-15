package com.github.kfedor.xpayment.adapter.properties.health;

import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "health.db")
public class DbHealthProperties {

    private String name;
    private ComponentKind kind;
    private String query;
    private int queryTimeoutSec;

}
