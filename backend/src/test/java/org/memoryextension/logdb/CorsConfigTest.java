package org.memoryextension.logdb;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("CORS header is present for allowed origin")
    void corsHeaders_presentForAllowedOrigin() throws Exception {
        mockMvc.perform(get("/api/logs")
                .header("Origin", "http://127.0.0.1:5173")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5173"));
    }

    @Test
    @DisplayName("CORS header is present for localhost:3000")
    void corsHeaders_presentForLocalhost3000() throws Exception {
        mockMvc.perform(get("/api/logs")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    @Test
    @DisplayName("CORS header is present for LAN IP origin")
    void corsHeaders_presentForLanOrigin() throws Exception {
        mockMvc.perform(get("/api/logs")
                .header("Origin", "http://192.168.122.47:5173")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://192.168.122.47:5173"));
    }

    @Test
    @DisplayName("CORS preflight OPTIONS request returns 200")
    void corsPreflight_returns200() throws Exception {
        mockMvc.perform(get("/api/logs")
                .header("Origin", "http://127.0.0.1:5173")
                .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("CORS credentials are allowed")
    void corsAllowsCredentials() throws Exception {
        mockMvc.perform(get("/api/logs")
                .header("Origin", "http://127.0.0.1:5173")
                .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }
}
