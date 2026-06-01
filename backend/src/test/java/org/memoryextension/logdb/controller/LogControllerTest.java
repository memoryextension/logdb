package org.memoryextension.logdb.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.memoryextension.logdb.controller.LogController;
import org.memoryextension.logdb.dto.LogDto;
import org.memoryextension.logdb.entity.Log;
import org.memoryextension.logdb.repository.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


//same ?
@WebMvcTest(LogController.class)
@AutoConfigureMockMvc(addFilters = false)  
class LogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LogRepository logRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // ── Helper methods ──────────────────────────────────────────────

    private LogDto buildDto(String app, Instant time, String user) {
        return new LogDto(app, time, user);
    }

    private Log buildEntity(long id, String app, Instant time, String user, boolean flagged) {
        Log log = new Log(app, time, user);
        log.setId(id);
        log.setFlagged(flagged);
        return log;
    }


    // ── POST /api/logs/batch ────────────────────────────────────────

    @Nested
    @DisplayName("POST /api/logs/batch — push multiple log entries")
    class PushBatchLogs {

        @Test
        @DisplayName("returns 201 with all saved logs")
        void givenValidDtos_whenPostBatch_thenReturns201WithAllLogs() throws Exception {
            List<LogDto> dtos = List.of(
                buildDto("web", Instant.parse("2025-01-01T08:00:00Z"), "web"),
                buildDto("mobile", Instant.parse("2025-01-02T09:00:00Z"), "mobile")
            );
            List<Log> saved = List.of(
                buildEntity(1L, "web", dtos.get(0).sessionStartTime(), "web", false),
                buildEntity(2L, "mobile", dtos.get(1).sessionStartTime(), "mobile", false)
            );

            when(logRepository.saveAll(anyList())).thenReturn(saved);

            mockMvc.perform(post("/api/logs/batch")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtos)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].app").value("web"))
                    .andExpect(jsonPath("$[1].app").value("mobile"));

            verify(logRepository).saveAll(anyList());
        }

        @Test
        @DisplayName("returns 201 with empty list when batch is empty")
        void givenEmptyBatch_whenPostBatch_thenReturns201WithEmptyList() throws Exception {
            List<LogDto> dtos = List.of();

            when(logRepository.saveAll(anyList())).thenReturn(List.of());

            mockMvc.perform(post("/api/logs/batch")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtos)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    // ── GET /api/logs ───────────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/logs — retrieve all logs")
    class GetAllLogs {

        @Test
        @DisplayName("returns 200 with all logs")
        void givenLogsExist_whenGetAll_thenReturnsAllLogs() throws Exception {
            List<Log> logs = List.of(
                buildEntity(1L, "web", Instant.now(), "web", false),
                buildEntity(2L, "mobile", Instant.now(), "mobile", true)
            );
            when(logRepository.findAll()).thenReturn(logs);

            mockMvc.perform(get("/api/logs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @DisplayName("returns 200 with empty list when no logs exist")
        void givenNoLogs_whenGetAll_thenReturnsEmptyList() throws Exception {
            when(logRepository.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/logs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    // ── GET /api/logs/app/{appName} ─────────────────────────────────────

    @Nested
    @DisplayName("GET /api/logs/app/{appName} — retrieve logs by application")
    class GetLogsByApp {

        @Test
        @DisplayName("returns 200 with matching logs")
        void givenAppExists_whenGetByApp_thenReturnsMatchingLogs() throws Exception {
            List<Log> logs = List.of(
                buildEntity(1L, "web", Instant.now(), "web", false),
                buildEntity(3L, "web", Instant.now(), "web", true),
                buildEntity(5L, "mobile", Instant.now(), "mobile", true)
            );
            when(logRepository.findByApp("web")).thenReturn(logs);

            mockMvc.perform(get("/api/logs/app/web"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].app").value("web"))
                    .andExpect(jsonPath("$[1].app").value("web"));
        }

        @Test
        @DisplayName("returns 200 with empty list when app has no logs")
        void givenAppNotFound_whenGetByApp_thenReturnsEmptyList() throws Exception {
            when(logRepository.findByApp("unknown")).thenReturn(List.of());

            mockMvc.perform(get("/api/logs/app/unknown"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    // ── GET /api/logs/user/{username} ───────────────────────────────

    @Nested
    @DisplayName("GET /api/logs/user/{username} — retrieve logs by username")
    class GetLogsByUser {

        @Test
        @DisplayName("returns 200 with matching logs")
        void givenUserExists_whenGetByUser_thenReturnsMatchingLogs() throws Exception {
            List<Log> logs = List.of(
                buildEntity(1L, "web", Instant.now(), "web", false),
                buildEntity(4L, "mobile", Instant.now(), "mobile", true)
            );
            when(logRepository.findByUser("web")).thenReturn(logs);

            mockMvc.perform(get("/api/logs/user/web"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].user").value("web"));

        }

        @Test
        @DisplayName("returns 200 with empty list when user has no logs")
        void givenUserNotFound_whenGetByUser_thenReturnsEmptyList() throws Exception {
            when(logRepository.findByUser("nobody")).thenReturn(List.of());

            mockMvc.perform(get("/api/logs/user/nobody"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    // ── POST /api/logs/{id}/flag ────────────────────────────────────

    @Nested
    @DisplayName("POST /api/logs/flag/{id} — flag a log entry")
    class FlagLog {

        @Test
        @DisplayName("returns 200 with flagged log when log exists")
        void givenLogExists_whenFlagLog_thenReturns200WithFlaggedLog() throws Exception {
            Log existing = buildEntity(1L, "web", Instant.now(), "alice", false);
            Log flagged = buildEntity(1L, "web", Instant.now(), "alice", true);

            when(logRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(logRepository.save(any(Log.class))).thenReturn(flagged);

            mockMvc.perform(post("/api/logs/flag/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.flagged").value(true));

            verify(logRepository).save(any(Log.class));
        }

        @Test
        @DisplayName("returns 404 when log does not exist")
        void givenLogNotFound_whenFlagLog_thenReturns404() throws Exception {
            when(logRepository.findById(999L)).thenReturn(Optional.empty());

            mockMvc.perform(post("/api/logs/flag/999"))
                    .andExpect(status().isNotFound());

            verify(logRepository, never()).save(any(Log.class));
        }

        @Test
        @DisplayName("toggles flag even if already flagged")
        void givenAlreadyFlagged_whenFlagLog_thenSavesAgain() throws Exception {
            Log existing = buildEntity(5L, "mobile", Instant.now(), "bob", true);
            Log stillFlagged = buildEntity(5L, "mobile", Instant.now(), "bob", true);

            when(logRepository.findById(5L)).thenReturn(Optional.of(existing));
            when(logRepository.save(any(Log.class))).thenReturn(stillFlagged);

            mockMvc.perform(post("/api/logs/flag/5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.flagged").value(true));
        }
    }
}
