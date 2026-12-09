package co.fixgo.client.service.impl;

import co.fixgo.client.service.CreationDelay;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Integration test only: pauses the next profile creation once, to reproduce a slow database. */
@Component
@Profile("integration")
public class InjectedCreationDelay implements CreationDelay {

    private static final Logger log = LoggerFactory.getLogger(InjectedCreationDelay.class);

    private final AtomicLong nextMillis = new AtomicLong();

    /** The next {@link #beforeCreate()} sleeps this long (then back to no pause). */
    public void armNext(long millis) {
        nextMillis.set(millis);
    }

    @Override
    public void beforeCreate() {
        long millis = nextMillis.getAndSet(0);
        if (millis <= 0) {
            return;
        }
        log.warn("Injected delay: profile creation paused {} ms before the insert", millis);
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.warn("Injected delay over: profile creation continues");
    }
}
