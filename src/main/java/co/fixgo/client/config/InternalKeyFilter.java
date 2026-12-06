package co.fixgo.client.config;

import co.fixgo.client.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * Guards {@code /internal/**}: the request must carry the shared key in {@code X-Internal-Key}. A valid key
 * authenticates the call as {@link #ROLE}; a missing or wrong one is answered with 401 right here. Other
 * paths are not touched. The key is never logged.
 */
public class InternalKeyFilter extends OncePerRequestFilter {

    public static final String ROLE = "ROLE_INTERNAL";
    private static final String PREFIX = "/internal/";

    private final InternalKeyProperties properties;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public InternalKeyFilter(InternalKeyProperties properties) {
        this.properties = properties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !(path.equals("/internal") || path.startsWith(PREFIX));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!properties.matches(request.getHeader(InternalKeyProperties.HEADER))) {
            HttpStatus status = HttpStatus.UNAUTHORIZED;
            ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(),
                "INVALID_INTERNAL_KEY", "A valid internal key is required", request.getRequestURI(), null);
            response.setStatus(status.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(mapper.writeValueAsString(body));
            return;
        }
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated("internal-service", null,
                List.of(new SimpleGrantedAuthority(ROLE))));
        chain.doFilter(request, response);
    }
}
