package com.github.kfedor.xpayment.adapter.health.component;

import com.github.kfedor.xpayment.adapter.health.components.DbHealthComponent;
import com.github.kfedor.xpayment.adapter.health.model.ComponentHealth;
import com.github.kfedor.xpayment.adapter.health.model.ComponentKind;
import com.github.kfedor.xpayment.adapter.health.model.Status;
import com.github.kfedor.xpayment.adapter.properties.health.DbHealthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.Statement;
import java.time.Instant;
import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DbHealthComponentTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private Statement statement;

    private DbHealthProperties dbHealthProperties;

    @BeforeEach
    void setUp() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);

        dbHealthProperties = new DbHealthProperties();
        dbHealthProperties.setName("postgres");
        dbHealthProperties.setKind(ComponentKind.VITAL);
        dbHealthProperties.setQueryTimeoutSec(1);
        dbHealthProperties.setQuery("SELECT 1");
    }

    @Test
    void checkShouldReturnUPWhenSelect1Succeeds() throws Exception {
        dbHealthProperties.setQuery("SELECT 1");
        DbHealthComponent component = new DbHealthComponent(dataSource, dbHealthProperties);

        ComponentHealth health = component.check();

        assertThat(health.componentName()).isEqualTo("postgres");
        assertThat(health.status()).isEqualTo(Status.UP);
        assertThat(health.details()).containsKey("latencyMs");
        assertThat(health.checkedAt()).isBeforeOrEqualTo(Instant.now());

        verify(statement).setQueryTimeout(1);
        verify(statement).execute("SELECT 1");
        verify(statement).close();          // <- важно
        verifyNoMoreInteractions(statement);
    }

    @Test
    void checkShouldReturnDOWNWhenSQLExceptionThrown() throws Exception {
        dbHealthProperties.setQuery("SELECT 1");
        when(statement.execute("SELECT 1")).thenThrow(new RuntimeException("db down"));

        DbHealthComponent component = new DbHealthComponent(dataSource, dbHealthProperties);

        ComponentHealth health = component.check();

        assertThat(health.status()).isEqualTo(Status.DOWN);
        assertThat(health.details()).containsKeys("error", "message");
        assertThat((String) health.details().get("message")).contains("db down");

        verify(statement).setQueryTimeout(1);
        verify(statement).execute("SELECT 1");
        verify(statement).close();          // <- важно
        verifyNoMoreInteractions(statement);
    }
}