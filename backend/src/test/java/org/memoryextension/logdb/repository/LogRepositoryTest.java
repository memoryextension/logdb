package org.memoryextension.logdb.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.memoryextension.logdb.entity.Log;
import org.memoryextension.logdb.repository.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class LogRepositoryTest {

    @Autowired
    private LogRepository logRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Log createAndPersistLog(String app, Instant time, String user) {
        Log log = new Log(app, time, user);
        return entityManager.persistAndFlush(log);
    }

    // ── findAll ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("returns all persisted logs")
        void returnsAllPersistedLogs() {
            createAndPersistLog("web", Instant.parse("2025-01-01T08:00:00Z"), "alice");
            createAndPersistLog("mobile", Instant.parse("2025-01-02T09:00:00Z"), "bob");

            List<Log> all = logRepository.findAll();

            assertEquals(2, all.size());
        }

        @Test
        @DisplayName("returns empty list when database is empty")
        void returnsEmptyListWhenEmpty() {
            List<Log> all = logRepository.findAll();
            assertTrue(all.isEmpty());
        }
    }

    // ── save / saveAll ──────────────────────────────────────────────

    @Nested
    @DisplayName("save() / saveAll()")
    class SaveTests {

        @Test
        @DisplayName("save assigns an id and sets flagged to false")
        void save_assignsIdAndDefaultsFlagged() {
            Log log = new Log("app", Instant.now(), "user");
            Log saved = logRepository.save(log);

            assertNotNull(saved.getId());
            assertEquals("app", saved.getApp());
            assertEquals("user", saved.getUser());
            assertFalse(saved.isFlagged());
        }

        @Test
        @DisplayName("saveAll persists multiple logs")
        void saveAll_persistsMultiple() {
            List<Log> logs = List.of(
                new Log("web", Instant.parse("2025-01-01T08:00:00Z"), "alice"),
                new Log("mobile", Instant.parse("2025-01-02T09:00:00Z"), "bob"),
                new Log("api", Instant.parse("2025-01-03T10:00:00Z"), "carol")
            );
            List<Log> saved = logRepository.saveAll(logs);

            assertEquals(3, saved.size());
            saved.forEach(log -> assertNotNull(log.getId()));
        }
    }

    // ── findById ────────────────────────────────────────────────────

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("returns the log when id exists")
        void returnsLogWhenIdExists() {
            Log persisted = createAndPersistLog("web", Instant.now(), "alice");

            Log found = logRepository.findById(persisted.getId()).orElseThrow();

            assertEquals("web", found.getApp());
            assertEquals("alice", found.getUser());
        }

        @Test
        @DisplayName("returns empty when id does not exist")
        void returnsEmptyWhenIdNotFound() {
            assertTrue(logRepository.findById(999L).isEmpty());
        }
    }

    // ── findByApp ───────────────────────────────────────────────────

    @Nested
    @DisplayName("findByApp()")
    class FindByAppTests {

        @Test
        @DisplayName("returns logs matching the app name")
        void returnsMatchingLogs() {
            createAndPersistLog("web", Instant.parse("2025-01-01T08:00:00Z"), "alice");
            createAndPersistLog("web", Instant.parse("2025-01-02T09:00:00Z"), "bob");
            createAndPersistLog("mobile", Instant.parse("2025-01-03T10:00:00Z"), "carol");

            List<Log> webLogs = logRepository.findByApp("web");

            assertEquals(2, webLogs.size());
            webLogs.forEach(log -> assertEquals("web", log.getApp()));
        }

        @Test
        @DisplayName("returns empty list when app has no logs")
        void returnsEmptyWhenNoMatch() {
            createAndPersistLog("web", Instant.now(), "alice");

            List<Log> result = logRepository.findByApp("nonexistent");

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("app name matching is case-sensitive")
        void matchingIsCaseSensitive() {
            createAndPersistLog("Web", Instant.now(), "alice");

            List<Log> result = logRepository.findByApp("web");

            assertTrue(result.isEmpty());
        }
    }

    // ── findByUser ──────────────────────────────────────────────────

    @Nested
    @DisplayName("findByUser()")
    class FindByUserTests {

        @Test
        @DisplayName("returns logs matching the username")
        void returnsMatchingLogs() {
            createAndPersistLog("web", Instant.parse("2025-01-01T08:00:00Z"), "alice");
            createAndPersistLog("mobile", Instant.parse("2025-01-02T09:00:00Z"), "alice");
            createAndPersistLog("api", Instant.parse("2025-01-03T10:00:00Z"), "bob");

            List<Log> aliceLogs = logRepository.findByUser("alice");

            assertEquals(2, aliceLogs.size());
            aliceLogs.forEach(log -> assertEquals("alice", log.getUser()));
        }

        @Test
        @DisplayName("returns empty list when user has no logs")
        void returnsEmptyWhenNoMatch() {
            createAndPersistLog("web", Instant.now(), "alice");

            List<Log> result = logRepository.findByUser("nobody");

            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("user matching is case-sensitive")
        void matchingIsCaseSensitive() {
            createAndPersistLog("web", Instant.now(), "Alice");

            List<Log> result = logRepository.findByUser("alice");

            assertTrue(result.isEmpty());
        }
    }

    // ── delete ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("delete operations")
    class DeleteTests {

        @Test
        @DisplayName("deleteById removes the log")
        void deleteById_removesLog() {
            Log persisted = createAndPersistLog("web", Instant.now(), "alice");

            logRepository.deleteById(persisted.getId());

            assertTrue(logRepository.findById(persisted.getId()).isEmpty());
        }

        @Test
        @DisplayName("deleteById on non-existent id is a no-op")
        void deleteById_nonExistentIsNoOp() {
            // Should not throw
            logRepository.deleteById(999L);
        }
    }

    // ── flagged field ───────────────────────────────────────────────

    @Nested
    @DisplayName("flagged field persistence")
    class FlaggedTests {

        @Test
        @DisplayName("flagged defaults to false on insert")
        void flaggedDefaultsToFalse() {
            Log log = new Log("app", Instant.now(), "user");
            Log saved = logRepository.save(log);
            entityManager.flush();

            assertFalse(saved.isFlagged());
        }

        @Test
        @DisplayName("flagged can be updated and persisted")
        void flaggedCanBeUpdated() {
            Log persisted = createAndPersistLog("web", Instant.now(), "alice");
            persisted.setFlagged(true);
            Log updated = logRepository.save(persisted);

            assertTrue(updated.isFlagged());
        }
    }
}
