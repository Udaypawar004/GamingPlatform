package com.gameplatform.controller;

import com.gameplatform.dto.PlayMultiplayerRequest;
import com.gameplatform.service.MultiplayerGameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class MultiplayerWebSocketController {

    @Autowired
    private MultiplayerGameService multiplayerGameService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/room/{roomId}/play")
    @SendTo("/topic/room/{roomId}")
    public Map<String, Object> playOnline(@DestinationVariable String roomId, 
                                         PlayMultiplayerRequest request, 
                                         Principal principal) {
        try {
            request.setRoomId(roomId);
            Map<String, Object> result = multiplayerGameService.playTurn(principal.getName(), request);
            
            // Notify all players in the room
            messagingTemplate.convertAndSend("/topic/room/" + roomId + "/update", result);
            
            return result;
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    @MessageMapping("/room/{roomId}/join")
    @SendTo("/topic/room/{roomId}")
    public Map<String, Object> joinRoomOnline(@DestinationVariable String roomId, Principal principal) {
        try {
            Map<String, Object> roomInfo = multiplayerGameService.getRoomResults(roomId);
            
            // Notify all players about new player
            messagingTemplate.convertAndSend("/topic/room/" + roomId + "/player-joined", 
                Map.of("player", principal.getName()));
            
            return roomInfo;
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }
}