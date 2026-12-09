package co.fixgo.client.service;

/**
 * Hook called at the start of the profile creation, inside its transaction. Production does nothing; the
 * {@code integration} profile can arm a one-off pause to simulate a slow database (see
 * {@code IntegrationControlController}).
 */
public interface CreationDelay {

    void beforeCreate();
}
