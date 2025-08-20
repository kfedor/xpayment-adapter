package com.iprody.crm.xpayment_adapter.health.spi;

import com.iprody.crm.xpayment_adapter.health.model.ComponentHealth;
import com.iprody.crm.xpayment_adapter.health.model.ComponentKind;

public interface HealthComponent {

    String name();

    ComponentKind kind();

    ComponentHealth check();
}
