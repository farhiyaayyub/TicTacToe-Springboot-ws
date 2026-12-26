package com.svi.spring.tictactoe;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TictactoeApiTests {
    @TempDir
    static Path records;

    @Autowired
    private MockMvc mockMvc;

    private final String playerX = UUID.randomUUID().toString();
    private final String playerO = UUID.randomUUID().toString();

    @DynamicPropertySource
    static void useTemporaryFolder(DynamicPropertyRegistry registry) {
        registry.add("tictactoe.records.path", records::toString);
    }

    @Test
    void everyListIsPagedWithDefaultsOneAndTen() throws Exception {
        String gameId = UUID.randomUUID().toString();
        save(gameId, playerX, "X", 4).andExpect(status().isOk());
        createRoom();

        for (String url : List.of("/api/v1/games/" + gameId, "/api/v1/players/" + playerX + "/games",
                "/api/v1/rooms")) {
            mockMvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.page").value(1))
                    .andExpect(jsonPath("$.limit").value(10))
                    .andExpect(jsonPath("$.total").isNumber())
                    .andExpect(jsonPath("$.msg").value("Records found."));
            mockMvc.perform(get(url).param("page", "9999").param("limit", "1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.list").isEmpty());
            mockMvc.perform(get(url).param("limit", "0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0]").value("limit must be greater than or equal to 1"));
            mockMvc.perform(get(url).param("page", "abc"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0]").value("page must be a whole number"));
        }
    }

    @Test
    void playerGamesAreCutToTheLimit() throws Exception {
        for (int i = 0; i < 12; i++) {
            save(UUID.randomUUID().toString(), playerX, "X", 0).andExpect(status().isOk());
        }
        String url = "/api/v1/players/" + playerX + "/games";
        mockMvc.perform(get(url))
                .andExpect(jsonPath("$.list.length()").value(10))
                .andExpect(jsonPath("$.total").value(12));
        mockMvc.perform(get(url).param("page", "2"))
                .andExpect(jsonPath("$.list.length()").value(2));
    }

    @Test
    void roomGameIsPlayedToAWin() throws Exception {
        String room = createRoom();
        String code = JsonPath.read(room, "$.room.roomcode");
        String gameId = JsonPath.read(room, "$.room.gameid");

        save(gameId, playerX, "X", 0).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("The room is still waiting for a second player."));
        join(code, playerX).andExpect(status().isConflict());
        join(code, playerO).andExpect(status().isOk()).andExpect(jsonPath("$.room.status").value("IN_PROGRESS"));
        join(code, UUID.randomUUID().toString()).andExpect(status().isConflict());

        save(gameId, UUID.randomUUID().toString(), "X", 0).andExpect(status().isBadRequest());
        save(gameId, playerO, "O", 0).andExpect(status().isBadRequest());
        save(gameId, playerX, "X", 0).andExpect(status().isOk());
        save(gameId, playerO, "O", 3).andExpect(status().isOk());
        save(gameId, playerX, "X", 1).andExpect(status().isOk());
        save(gameId, playerO, "O", 4).andExpect(status().isOk());
        save(gameId, playerX, "X", 2).andExpect(status().isOk());
        save(gameId, playerO, "O", 5).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("The game is already finished."));

        mockMvc.perform(get("/api/v1/games/{id}/board", gameId))
                .andExpect(jsonPath("$.status").value("X_WON"))
                .andExpect(jsonPath("$.winner").value("X"))
                .andExpect(jsonPath("$.board[4]").value("O"));
        mockMvc.perform(get("/api/v1/rooms/{code}", code.toLowerCase()))
                .andExpect(jsonPath("$.room.status").value("X_WON"));
        assertThat(Files.readAllLines(records.resolve("rooms").resolve(code + ".txt"))).hasSize(2);
        assertThat(Files.readAllLines(records.resolve(gameId + ".txt"))).hasSize(5)
                .first().isEqualTo(gameId + "," + playerX + ",Player,X,0,2021-11-11 01:00:00");
        assertThat(Files.readAllLines(records.resolve(playerX + ".txt"))).containsExactly(gameId);
    }

    @Test
    void errorsAlwaysHaveTheSameBody() throws Exception {
        assertError(get("/api/v1/rooms/00000000"), 404);
        assertError(get("/api/v1/rooms/not-a-code"), 404);
        assertError(get("/api/v1/games/not-a-uuid"), 404);
        assertError(get("/api/v1/games/" + UUID.randomUUID() + "/board"), 404);
        assertError(get("/api/v1/unknown"), 404);
        assertError(get("/api/v1/games/save/x/y"), 404);
        assertError(post("/api/v1/rooms").contentType(MediaType.APPLICATION_JSON).content("{"), 400);
        assertError(post("/api/v1/rooms").contentType(MediaType.APPLICATION_JSON).content("{}"), 400);
        assertError(post("/api/v1/rooms").contentType(MediaType.TEXT_PLAIN).content("{}"), 415);
        assertError(post("/api/v1/health"), 405);
        assertError(get("/api/v1/rooms").accept(MediaType.TEXT_PLAIN), 406);
    }

    @Test
    void simultaneousMovesOnOneCellSaveOnlyOne() throws Exception {
        String gameId = UUID.randomUUID().toString();
        List<Callable<Integer>> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            requests.add(() -> save(gameId, playerX, "X", 4).andReturn().getResponse().getStatus());
        }
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> result : executor.invokeAll(requests)) {
                statuses.add(result.get());
            }
            assertThat(statuses).containsOnlyOnce(200);
        }
        assertThat(Files.readAllLines(records.resolve(gameId + ".txt"))).hasSize(1);
    }

    private void assertError(
            AbstractMockHttpServletRequestBuilder<?> request,
            int status) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().is(status))
                .andExpect(jsonPath("$.msg").isNotEmpty())
                .andExpect(jsonPath("$.errors").isArray());
    }

    private String createRoom() throws Exception {
        return mockMvc.perform(post("/api/v1/rooms").contentType(MediaType.APPLICATION_JSON).content(player(playerX)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.room.status").value("WAITING_FOR_PLAYER"))
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions join(String code, String playerId) throws Exception {
        return mockMvc.perform(post("/api/v1/rooms/{code}/join", code)
                .contentType(MediaType.APPLICATION_JSON).content(player(playerId)));
    }

    private ResultActions save(String gameId, String playerId, String symbol, int location) throws Exception {
        return mockMvc.perform(post("/api/v1/games/save").contentType(MediaType.APPLICATION_JSON).content("""
                {"gameid":"%s","playerid":"%s","playerName":"Player","symbol":"%s","location":%d,
                 "datesave":"2021-11-11 01:00:00"}""".formatted(gameId, playerId, symbol, location)));
    }

    private static String player(String playerId) {
        return """
                {"playerid":"%s","playerName":"Player"}""".formatted(playerId);
    }
}
