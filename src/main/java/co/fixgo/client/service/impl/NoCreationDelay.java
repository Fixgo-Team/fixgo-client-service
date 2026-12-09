package co.fixgo.client.service.impl;

import co.fixgo.client.service.CreationDelay;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** The normal image: no pause, no control surface. */
@Component
@Profile("!integration")
public class NoCreationDelay implements CreationDelay {

    @Override
    public void beforeCreate() {
        // nothing to do
    }
}
