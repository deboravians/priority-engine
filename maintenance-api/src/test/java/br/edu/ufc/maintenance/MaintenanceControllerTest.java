package br.edu.ufc.maintenance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MaintenanceControllerTest {

    @Autowired
    private MockMvc mvc;

    private String examples() throws Exception {
        return mvc.perform(get("/api/maintenance/examples"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    void returnsExamples() throws Exception {
        mvc.perform(get("/api/maintenance/examples"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weights.severity").value(50))
                .andExpect(jsonPath("$.items.length()").value(4));
    }

    @Test
    void ranksOpenTickets() throws Exception {
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(examples()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked.length()").value(3))
                .andExpect(jsonPath("$.ranked[0].item.id").value("M1"))
                .andExpect(jsonPath("$.ranked[0].score").value(76.5))
                .andExpect(jsonPath("$.ranked[0].contributions.length()").value(3))
                .andExpect(jsonPath("$.ranked[1].item.id").value("M2"))
                .andExpect(jsonPath("$.ranked[2].item.id").value("M3"))
                .andExpect(jsonPath("$.excluded[0].item.id").value("M4"))
                .andExpect(jsonPath("$.excluded[0].reasons[0]").value("Chamado encerrado"));
    }

    @Test
    void changingWeightsChangesRanking() throws Exception {
        String body = """
                {"weights":{"severity":1,"affectedPeople":1,"waitingHours":100},"items":[
                {"id":"M1","title":"Energia","severity":5,"affectedPeople":80,"waitingHours":6,"open":true},
                {"id":"M3","title":"Ar","severity":2,"affectedPeople":30,"waitingHours":48,"open":true}]}
                """;
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked[0].item.id").value("M3"));
    }

    @Test
    void acceptsEmptyList() throws Exception {
        String body = """
                {"weights":{"severity":50,"affectedPeople":30,"waitingHours":20},"items":[]}
                """;
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked.length()").value(0))
                .andExpect(jsonPath("$.excluded.length()").value(0));
    }

    @Test
    void rejectsInvalidWeight() throws Exception {
        String body = """
                {"weights":{"severity":0,"affectedPeople":30,"waitingHours":20},"items":[]}
                """;
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingOpenField() throws Exception {
        String body = """
                {"weights":{"severity":50,"affectedPeople":30,"waitingHours":20},"items":[
                {"id":"M1","title":"Energia","severity":5,"affectedPeople":80,"waitingHours":6}]}
                """;
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsDuplicateIds() throws Exception {
        String body = """
                {"weights":{"severity":50,"affectedPeople":30,"waitingHours":20},"items":[
                {"id":"M1","title":"Energia","severity":5,"affectedPeople":80,"waitingHours":6,"open":true},
                {"id":"M1","title":"Rede","severity":3,"affectedPeople":20,"waitingHours":12,"open":true}]}
                """;
        mvc.perform(post("/api/maintenance/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
