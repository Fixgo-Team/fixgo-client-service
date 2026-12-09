package co.fixgo.client.controller;

import co.fixgo.client.service.impl.InjectedCreationDelay;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lets the Docker Compose integration test slow down the next profile creation. It exists only with the
 * Spring profile {@code integration}: the normal image has neither this controller nor its security rule.
 */
@RestController
@RequestMapping("/test-support")
@Profile("integration")
public class IntegrationControlController {

    static final long MAX_DELAY_MILLIS = 30_000;

    private final InjectedCreationDelay delay;

    public IntegrationControlController(InjectedCreationDelay delay) {
        this.delay = delay;
    }

    /** The next POST /internal/clients waits this long before inserting (inside its transaction), once. */
    @PostMapping("/delay-next-create/{millis}")
    public ResponseEntity<Void> delayNextCreate(@PathVariable long millis) {
        if (millis < 0 || millis > MAX_DELAY_MILLIS) {
            return ResponseEntity.badRequest().build();
        }
        delay.armNext(millis);
        return ResponseEntity.noContent().build();
    }
}
