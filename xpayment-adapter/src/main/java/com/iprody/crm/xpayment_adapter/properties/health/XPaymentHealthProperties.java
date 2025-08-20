package com.iprody.crm.xpayment_adapter.properties.health;

import com.iprody.crm.xpayment_adapter.health.model.ComponentKind;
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
