package org.memoryextension.logdb.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.memoryextension.logdb.entity.Log;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class LogEntityTest {

    // ── Constructor ─────────────────────────────────────────────────

    @Nested
    @DisplayName("Constructor tests")
    class ConstructorTests {

        @Test
        @DisplayName("no-arg constructor creates entity with defaults")
        void noArgConstructor_createsDefaults() {
            Log log = new Log();

            assertNull(log.getId());
            assertNull(log.getApp());
            assertNull(log.getSessionStartTime());
            assertNull(log.getUser());
            assertFalse(log.isFlagged());
        }

        @Test
        @DisplayName("three-arg constructor sets all fields except id and flagged")
        void threeArgConstructor_setsFields() {
            Instant now = Instant.parse("2025-06-01T12:00:00Z");
            Log log = new Log("my-app", now, "alice");

            assertNull(log.getId());
            assertEquals("my-app", log.getApp());
            assertEquals(now, log.getSessionStartTime());
            assertEquals("alice", log.getUser());
            assertFalse(log.isFlagged());
        }
    }

    // ── Getters and Setters ─────────────────────────────────────────

    @Nested
    @DisplayName("Getter / Setter tests")
    class GetterSetterTests {

        private Log log;

        @org.junit.jupiter.api.BeforeEach
        void setUp() {
            log = new Log();
        }

        @Test
        @DisplayName("id can be set and retrieved")
        void id_getterSetter() {
            log.setId(42L);
            assertEquals(42L, log.getId());
        }

        @Test
        @DisplayName("app can be set and retrieved")
        void app_getterSetter() {
            log.setApp("test-app");
            assertEquals("test-app", log.getApp());
        }

        @Test
        @DisplayName("sessionStartTime can be set and retrieved")
        void sessionStartTime_getterSetter() {
            Instant now = Instant.parse("2025-03-15T08:30:00Z");
            log.setSessionStartTime(now);
            assertEquals(now, log.getSessionStartTime());
        }

        @Test
        @DisplayName("user can be set and retrieved")
        void user_getterSetter() {
            log.setUser("bob");
            assertEquals("bob", log.getUser());
        }

        @Test
        @DisplayName("flagged can be toggled")
        void flagged_getterSetter() {
            assertFalse(log.isFlagged());
            log.setFlagged(true);
            assertTrue(log.isFlagged());
            log.setFlagged(false);
            assertFalse(log.isFlagged());
        }
    }

    // ── Field validation / behaviour ────────────────────────────────

    @Nested
    @DisplayName("Field behaviour tests")
    class FieldBehaviourTests {

        @Test
        @DisplayName("app can be an empty string")
        void app_acceptsEmptyString() {
            Log log = new Log("", Instant.now(), "user");
            assertEquals("", log.getApp());
        }

        @Test
        @DisplayName("app can contain special characters")
        void app_acceptsSpecialCharacters() {
            Log log = new Log("my-app_v2.0", Instant.now(), "user");
            assertEquals("my-app_v2.0", log.getApp());
        }

        @Test
        @DisplayName("user can contain spaces")
        void user_acceptsSpaces() {
            Log log = new Log("app", Instant.now(), "john doe");
            assertEquals("john doe", log.getUser());
        }

        @Test
        @DisplayName("sessionStartTime preserves timezone info")
        void sessionStartTime_preservesTimezone() {
            Instant specific = Instant.parse("2025-12-25T00:00:00Z");
            Log log = new Log("app", specific, "user");
            assertEquals(specific, log.getSessionStartTime());
        }

        @Test
        @DisplayName("multiple instances are independent")
        void instances_areIndependent() {
            Log log1 = new Log("app1", Instant.now(), "alice");
            log1.setId(1L);
            log1.setFlagged(true);

            Log log2 = new Log("app2", Instant.now(), "bob");
            log2.setId(2L);

            assertEquals(1L, log1.getId());
            assertNotEquals(log1.getId(), log2.getId());
            assertTrue(log1.isFlagged());
            assertFalse(log2.isFlagged());
        }
    }
}
