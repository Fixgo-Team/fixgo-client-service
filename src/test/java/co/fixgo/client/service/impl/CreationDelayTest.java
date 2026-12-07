package co.fixgo.client.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class CreationDelayTest {

    @Test
    void theNormalImplementationDoesNothing() {
        long start = System.nanoTime();
        new NoCreationDelay().beforeCreate();
        assertThat(Duration.ofNanos(System.nanoTime() - start)).isLessThan(Duration.ofMillis(100));
    }

    @Test
    void theInjectedDelayPausesOnlyTheNextCall() {
        InjectedCreationDelay delay = new InjectedCreationDelay();
        delay.armNext(150);

        assertThat(timeOf(delay)).isGreaterThanOrEqualTo(Duration.ofMillis(140));
        assertThat(timeOf(delay)).as("one-off").isLessThan(Duration.ofMillis(100));
    }

    @Test
    void aNotArmedInjectedDelayDoesNothing() {
        assertThat(timeOf(new InjectedCreationDelay())).isLessThan(Duration.ofMillis(100));
    }

    private static Duration timeOf(InjectedCreationDelay delay) {
        long start = System.nanoTime();
        delay.beforeCreate();
        return Duration.ofNanos(System.nanoTime() - start);
    }
}
