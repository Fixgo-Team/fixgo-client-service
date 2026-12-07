package co.fixgo.client.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

/**
 * Minimal baseline: stateless, only the health endpoint is public (and the API docs, but only when
 * Swagger is enabled, i.e. development). {@code /internal/**} needs the shared service key
 * ({@link InternalKeyFilter}). Everything else needs a valid user token (RNF-15, IC-03). Role rules
 * arrive with RNF-16.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Value("${springdoc.api-docs.enabled:false}") boolean docsEnabled,
            InternalKeyProperties internalKey) throws Exception {
        TokenAuthenticationEntryPoint tokenErrors = new TokenAuthenticationEntryPoint();
        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> {
                a.requestMatchers("/actuator/health/**").permitAll();
                if (docsEnabled) {
                    a.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                }
                a.requestMatchers("/internal/**").hasAuthority(InternalKeyFilter.ROLE);
                a.anyRequest().authenticated();
            })
            .addFilterBefore(new InternalKeyFilter(internalKey), AnonymousAuthenticationFilter.class)
            .oauth2ResourceServer(o -> o
                .jwt(Customizer.withDefaults())
                .authenticationEntryPoint(tokenErrors)
                .withObjectPostProcessor(new ObjectPostProcessor<BearerTokenAuthenticationFilter>() {
                    @Override
                    public <F extends BearerTokenAuthenticationFilter> F postProcess(F filter) {
                        // The default handler lets "keys unavailable" escape as a 500.
                        filter.setAuthenticationFailureHandler(tokenErrors::commence);
                        return filter;
                    }
                }));
        return http.build();
    }
}
