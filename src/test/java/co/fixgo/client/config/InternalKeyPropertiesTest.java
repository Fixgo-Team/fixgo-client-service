package co.fixgo.client.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

/** The key is mandatory (service must not start without it) and compared safely. */
class InternalKeyPropertiesTest {

    @Configuration
    @EnableConfigurationProperties(InternalKeyProperties.class)
    static class Config {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(ConfigurationPropertiesAutoConfiguration.class,
            ValidationAutoConfiguration.class))
        .withUserConfiguration(Config.class);

    @Test
    void contextFailsWhenKeyIsMissing() {
        runner.run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    void contextFailsWhenKeyIsBlank() {
        runner.withPropertyValues("fixgo.internal.key=   ").run(ctx -> assertThat(ctx).hasFailed());
    }

    @Test
    void contextStartsWhenKeyIsSet() {
        runner.withPropertyValues("fixgo.internal.key=abc").run(ctx -> assertThat(ctx).hasNotFailed());
    }

    @Test
    void matchesOnlyTheExactKey() {
        InternalKeyProperties props = new InternalKeyProperties("secret-key");

        assertThat(props.matches("secret-key")).isTrue();
        assertThat(props.matches("secret-kez")).isFalse();
        assertThat(props.matches("secret")).isFalse();
        assertThat(props.matches("")).isFalse();
        assertThat(props.matches(null)).isFalse();
    }

    @Test
    void toStringNeverShowsTheKey() {
        assertThat(new InternalKeyProperties("secret-key").toString()).doesNotContain("secret-key");
    }
}
