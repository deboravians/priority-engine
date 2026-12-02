package br.edu.ufc.backlog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.closeTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BacklogControllerTest {
    @Autowired
    private MockMvc mvc;

    private String examples() throws Exception {
        return mvc.perform(get("/api/backlog/examples"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    private void expectBadRequest(String body) throws Exception {
        mvc.perform(post("/api/backlog/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returnsExamplesAndPrioritizesThem() throws Exception {
        mvc.perform(post("/api/backlog/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(examples()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked.length()").value(3))
                .andExpect(jsonPath("$.ranked[0].item.id").value("B1"))
                .andExpect(jsonPath("$.ranked[0].score", closeTo(96.444444, 0.00001)))
                .andExpect(jsonPath("$.ranked[1].item.id").value("B2"))
                .andExpect(jsonPath("$.ranked[1].score", closeTo(65.555555, 0.00001)))
                .andExpect(jsonPath("$.ranked[2].item.id").value("B3"))
                .andExpect(jsonPath("$.ranked[2].score", closeTo(16.666666, 0.00001)))
                .andExpect(jsonPath("$.ranked[0].contributions.length()").value(3))
                .andExpect(jsonPath("$.ranked[0].contributions[0].criterion").value("impact"))
                .andExpect(jsonPath("$.ranked[0].contributions[0].normalizedWeight").value(0.4))
                .andExpect(jsonPath("$.ranked[0].contributions[1].criterion").value("effort"))
                .andExpect(jsonPath("$.ranked[0].contributions[2].criterion").value("deadline"))
                .andExpect(jsonPath("$.excluded[0].item.id").value("B4"))
                .andExpect(jsonPath("$.excluded[0].reasons[0]").value("Dependência pendente"));
    }

    @Test
    void changingWeightsChangesRanking() throws Exception {
        String body = """
                {"weights":{"impact":1,"effort":100,"deadline":1},"items":[
                {"id":"A","title":"Alto impacto","impact":5,"effort":10,"daysUntilDeadline":0,"blocked":false},
                {"id":"B","title":"Baixo esforço","impact":1,"effort":1,"daysUntilDeadline":30,"blocked":false}]}
                """;
        mvc.perform(post("/api/backlog/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked[0].item.id").value("B"));
    }

    @Test
    void acceptsEmptyItemsAndSaturatesDeadline() throws Exception {
        String empty = """
                {"weights":{"impact":40,"effort":20,"deadline":40},"items":[]}
                """;
        mvc.perform(post("/api/backlog/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(empty))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked.length()").value(0))
                .andExpect(jsonPath("$.excluded.length()").value(0));

        String beyond = """
                {"weights":{"impact":40,"effort":20,"deadline":40},"items":[
                {"id":"B1","title":"Tarefa","impact":2,"effort":7,"daysUntilDeadline":90,"blocked":false}]}
                """;
        mvc.perform(post("/api/backlog/prioritize")
                        .contentType(MediaType.APPLICATION_JSON).content(beyond))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ranked[0].contributions[2].rawScore").value(0));
    }

    @Test
    void rejectsMissingFieldsAndInvalidValues() throws Exception {
        expectBadRequest("""
                {"weights":{"impact":40,"effort":20,"deadline":40},"items":[
                {"id":"B1","title":"Tarefa","impact":5,"effort":2,"daysUntilDeadline":1}]}
                """);
        expectBadRequest("""
                {"weights":{"impact":0,"effort":20,"deadline":40},"items":[]}
                """);
        expectBadRequest("""
                {"weights":{"impact":40,"effort":20,"deadline":40},"items":[
                {"id":"B1","title":"Tarefa","impact":6,"effort":2,"daysUntilDeadline":-1,"blocked":false}]}
                """);
        expectBadRequest("""
                {"weights":{"impact":1e308,"effort":1e308,"deadline":1e308},"items":[]}
                """);
        expectBadRequest("{invalid json}");
    }

    @Test
    void rejectsDuplicateIds() throws Exception {
        expectBadRequest("""
                {"weights":{"impact":40,"effort":20,"deadline":40},"items":[
                {"id":"B1","title":"Primeira","impact":5,"effort":2,"daysUntilDeadline":1,"blocked":false},
                {"id":"B1","title":"Segunda","impact":4,"effort":3,"daysUntilDeadline":15,"blocked":false}]}
                """);
    }
}
