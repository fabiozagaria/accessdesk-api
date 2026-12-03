package org.progetti.accessdeskapi;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.progetti.accessdeskapi.models.request.Request;
import org.progetti.accessdeskapi.models.request.StatusRequest;
import org.progetti.accessdeskapi.models.request.Urgency;
import org.progetti.accessdeskapi.models.user.Role;
import org.progetti.accessdeskapi.models.user.User;
import org.progetti.accessdeskapi.repository.RequestRepository;
import org.progetti.accessdeskapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "security.jwt.secret=dGVzdC1vbmx5LXNlY3JldC1rZXktYXQtbGVhc3QtMzItYnl0ZXMtbG9uZw==",
        "spring.datasource.url=jdbc:h2:mem:request-api-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "demo.password=solo-per-test"
})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class RequestApiTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired RequestRepository requests;

    private Long id;

    @BeforeEach
    void createPendingRequest() {
        // Ogni caso parte da una richiesta propria, indipendente dall'ordine di esecuzione.
        var owner = users.findByUsername("demo.employee").orElseThrow();
        id = requests.save(Request.builder().requestedBy(owner).softwareName("Editor")
                .reason("Modificare i documenti").urgency(Urgency.STANDARD)
                .status(StatusRequest.PENDING).createdAt(Instant.now()).build()).getId();
    }

    @Test
    void onlyOwnerCanReadRequestById() throws Exception {
        var owner = users.findByUsername("demo.employee").orElseThrow();
        var colleague = users.save(User.builder().username("altro.employee")
                .passwordHash(owner.getPasswordHash()).role(Role.EMPLOYEE).build());

        // Lo stesso ID esiste per il proprietario; il 404 al collega ne nasconde l'esistenza.
        readAs("demo.employee").andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        readAs(colleague.getUsername()).andExpect(status().isNotFound());
    }

    @Test
    void employeeCannotDecideOwnRequest() throws Exception {
        decideAs("demo.employee", "APPROVED").andExpect(status().isForbidden());
        readAs("demo.employee").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void managerDecisionSurvivesSecondAttempt() throws Exception {
        decideAs("demo.manager", "APPROVED").andExpect(status().isOk());
        readAs("demo.employee").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));

        // Una decisione opposta rende visibile un'eventuale sovrascrittura dopo il conflitto.
        decideAs("demo.manager", "REJECTED").andExpect(status().isConflict());
        readAs("demo.employee").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
    }

    private ResultActions readAs(String username) throws Exception {
        return mvc.perform(get("/api/requests/{id}", id).with(httpBasic(username, "solo-per-test")));
    }

    private ResultActions decideAs(String username, String decision) throws Exception {
        return mvc.perform(patch("/api/requests/{id}/decision", id).with(httpBasic(username, "solo-per-test"))
                .contentType("application/json").content("{\"decision\":\"" + decision + "\"}"));
    }
}
