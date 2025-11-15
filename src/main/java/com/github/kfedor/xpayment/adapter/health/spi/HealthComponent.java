package com.github.kfedor.xpayment.adapter.health.spi;

import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;

public interface HealthComponent {

    String name();

    ComponentKind kind();

    ComponentHealth check();
}
