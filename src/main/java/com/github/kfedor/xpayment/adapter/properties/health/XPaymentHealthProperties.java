package com.github.kfedor.xpayment.adapter.properties.health;

import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "health.xpayment-api")
public class XPaymentHealthProperties {

    private String name;
    private ComponentKind kind;
    private String probePath;
    private String probeId;
}
