package co.fixgo.client.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import co.fixgo.client.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class GlobalExceptionHandlerTest {

    @RestController
    static class ThrowingController {
        @GetMapping("/t/not-found") void notFound() { throw new ResourceNotFoundException("CLIENT_NOT_FOUND", "Client not found"); }
        @GetMapping("/t/conflict") void conflict() { throw new ConflictException("PLATE_ALREADY_EXISTS", "Plate already registered"); }
        @GetMapping("/t/rule") void rule() { throw new BusinessRuleException("RULE", "Rule broken"); }
        @GetMapping("/t/integrity") void integrity() {
            throw new DataIntegrityViolationException("Duplicate entry 'secret-3001234567' for key 'x'");
        }
        @GetMapping("/t/boom") void boom() { throw new IllegalStateException("secret-3001234567"); }
        @GetMapping("/t/number") void number(@RequestParam Long id) { }
        @PostMapping("/t/body") void body(@Valid @RequestBody UpdateProfileRequest request) { }
    }

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .build();
    }

    @Test
    void domainExceptionsKeepTheirStatusAndCode() throws Exception {
        mvc.perform(get("/t/not-found")).andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("CLIENT_NOT_FOUND"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.path").value("/t/not-found"))
            .andExpect(jsonPath("$.timestamp").exists());
        mvc.perform(get("/t/conflict")).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("PLATE_ALREADY_EXISTS"));
        mvc.perform(get("/t/rule")).andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("RULE"));
    }

    @Test
    void bodyValidationReturnsFieldErrorsWithoutTheSubmittedValue() throws Exception {
        mvc.perform(post("/t/body").contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Ana\",\"phone\":\"" + "9".repeat(30) + "\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.fieldErrors[0].field").value("phone"))
            .andExpect(content().string(not(containsString("999999"))));
    }

    @Test
    void malformedJsonAndWrongTypesAreBadRequests() throws Exception {
        mvc.perform(post("/t/body").contentType(MediaType.APPLICATION_JSON).content("{not json"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
        mvc.perform(get("/t/number").param("id", "abc"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void wrongMethodIs405() throws Exception {
        mvc.perform(post("/t/not-found")).andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void integrityViolationAndUnexpectedErrorsLeakNothing() throws Exception {
        mvc.perform(get("/t/integrity")).andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("DATA_CONFLICT"))
            .andExpect(content().string(not(containsString("3001234567"))));
        mvc.perform(get("/t/boom")).andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
            .andExpect(content().string(not(containsString("3001234567"))));
    }

    @Test
    void constraintViolationAndNoResourceAreMapped() {
        GlobalExceptionHandler h = new GlobalExceptionHandler();
        var req = new org.springframework.mock.web.MockHttpServletRequest("GET", "/x");
        var nr = h.handleNoResource(new org.springframework.web.servlet.resource.NoResourceFoundException(
            org.springframework.http.HttpMethod.GET, "/x", "x"), req);
        org.assertj.core.api.Assertions.assertThat(nr.getStatusCode().value()).isEqualTo(404);

        var violations = java.util.Set.<jakarta.validation.ConstraintViolation<?>>of();
        var cv = h.handleConstraint(new jakarta.validation.ConstraintViolationException(violations), req);
        org.assertj.core.api.Assertions.assertThat(cv.getBody().code()).isEqualTo("VALIDATION_ERROR");
    }
}
