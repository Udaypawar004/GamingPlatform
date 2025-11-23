package com.gameplatform.multiplayer;

import com.gameplatform.multiplayer.engine.MatchEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MatchEngineTest {

    private MatchEngine matchEngine;

    @BeforeEach
    void setUp() {
        matchEngine = new MatchEngine();
    }

    @Test
    void testStartMatch() {
        String roomId = "test-room-123";
        String matchId = matchEngine.startMatch(roomId, Arrays.asList("player1", "player2"), "real_time", 5.0);
        
        assertEquals(roomId, matchId);
        
        MatchEngine.GameState gameState = matchEngine.getMatchState(roomId);
        assertNotNull(gameState);
        assertEquals(roomId, gameState.getRoomId());
        assertEquals("real_time", gameState.getMode());
        assertEquals(5.0, gameState.getTargetTime());
        assertEquals(2, gameState.getPlayers().size());
    }

    @Test
    void testPlayerInputValidation() {
        String roomId = "test-room-456";
        matchEngine.startMatch(roomId, Arrays.asList("player1", "player2"), "turn_based", 4.0);
        
        Map<String, Object> result = matchEngine.processPlayerInput(
            roomId, "player1", "stop_timer", Map.of("elapsed_ms", 4100.0)
        );
        
        assertEquals("accepted", result.get("status"));
        assertNotNull(result.get("server_time"));
        assertNotNull(result.get("accuracy"));
    }

    @Test
    void testServerAuthoritativeTiming() {
        String roomId = "test-room-timing";
        matchEngine.startMatch(roomId, Arrays.asList("player1"), "turn_based", 2.0);
        
        Map<String, Object> result = matchEngine.processPlayerInput(
            roomId, "player1", "stop_timer", Map.of("elapsed_ms", 5000.0)
        );
        
        Double serverTime = (Double) result.get("server_time");
        assertNotNull(serverTime);
        assertTrue(serverTime < 1.0);
    }
}