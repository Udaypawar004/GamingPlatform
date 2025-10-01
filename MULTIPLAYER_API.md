# Multiplayer Timer Game API Documentation

## Overview

The multiplayer timer game allows users to create rooms and compete with friends in a timing challenge. Players must stop a timer as close as possible to a target time. The game supports two modes:

- **Offline Mode**: Pass-and-play where players take turns on the same device
- **Online Mode**: Real-time multiplayer where players can join from different devices

## API Endpoints

### 1. Create Room
**POST** `/api/multiplayer/create-room`

Creates a new multiplayer game room.

**Request Body:**
```json
{
  "gameMode": "OFFLINE|ONLINE",
  "maxPlayers": 4
}
```

**Response:**
```json
{
  "room": {
    "id": "room_id",
    "roomCode": "ABC123",
    "hostUserId": "user_id",
    "hostName": "John Doe",
    "gameMode": "OFFLINE",
    "status": "WAITING",
    "targetTime": 5.23,
    "maxPlayers": 4,
    "playerIds": ["user_id"],
    "playerNames": ["John Doe"],
    "currentPlayerIndex": 0,
    "createdAt": "2024-01-01T10:00:00"
  },
  "shareLink": "https://yourapp.com/join/ABC123"
}
```

### 2. Join Room
**POST** `/api/multiplayer/join-room`

Join an existing room using room code.

**Request Body:**
```json
{
  "roomCode": "ABC123"
}
```

**Response:**
```json
{
  "room": {
    "id": "room_id",
    "roomCode": "ABC123",
    "hostUserId": "host_user_id",
    "hostName": "John Doe",
    "gameMode": "OFFLINE",
    "status": "WAITING",
    "targetTime": 5.23,
    "maxPlayers": 4,
    "playerIds": ["host_user_id", "current_user_id"],
    "playerNames": ["John Doe", "Jane Smith"],
    "currentPlayerIndex": 0,
    "createdAt": "2024-01-01T10:00:00"
  },
  "message": "Successfully joined room"
}
```

### 3. Start Game
**POST** `/api/multiplayer/start-game/{roomId}`

Start the game (only host can start).

**Response:**
```json
{
  "room": {
    "id": "room_id",
    "status": "IN_PROGRESS",
    "startedAt": "2024-01-01T10:05:00",
    ...
  },
  "message": "Game started"
}
```

### 4. Play Turn
**POST** `/api/multiplayer/play`

Submit player's timing result.

**Request Body:**
```json
{
  "roomId": "room_id",
  "actualTime": 5.18
}
```

**Response:**
```json
{
  "result": {
    "id": "result_id",
    "roomId": "room_id",
    "userId": "user_id",
    "userName": "John Doe",
    "actualTime": 5.18,
    "timeDifference": 0.05,
    "rank": 0,
    "playedAt": "2024-01-01T10:06:00"
  },
  "room": {
    "currentPlayerIndex": 1,
    ...
  },
  "timeDifference": 0.05
}
```

### 5. Get Room Results
**GET** `/api/multiplayer/room/{roomId}/results`

Get current room status and results.

**Response:**
```json
{
  "room": {
    "id": "room_id",
    "status": "COMPLETED",
    "completedAt": "2024-01-01T10:10:00",
    ...
  },
  "results": [
    {
      "id": "result_id",
      "userId": "user_id",
      "userName": "John Doe",
      "actualTime": 5.18,
      "timeDifference": 0.05,
      "rank": 1,
      "playedAt": "2024-01-01T10:06:00"
    }
  ],
  "isCompleted": true
}
```

### 6. Get User Rooms
**GET** `/api/multiplayer/my-rooms`

Get all rooms the user has participated in.

**Response:**
```json
[
  {
    "id": "room_id",
    "roomCode": "ABC123",
    "status": "COMPLETED",
    "gameMode": "OFFLINE",
    "createdAt": "2024-01-01T10:00:00",
    ...
  }
]
```

## WebSocket Events (Online Mode)

### Connection
Connect to: `/ws`

### Subscribe to Room Updates
Subscribe to: `/topic/room/{roomId}`

### Send Play Action
Send to: `/app/room/{roomId}/play`

**Message:**
```json
{
  "actualTime": 5.18
}
```

### Join Room Online
Send to: `/app/room/{roomId}/join`

## Game Flow

### Offline Mode (Pass & Play)
1. Host creates room with `gameMode: "OFFLINE"`
2. Players join using room code
3. Host starts the game
4. Players take turns in order:
   - Current player starts timer
   - Player stops timer when they think target time is reached
   - System calculates difference and moves to next player
5. After all players complete, rankings are calculated
6. Winner is announced (closest to target time)

### Online Mode (Real-time)
1. Host creates room with `gameMode: "ONLINE"`
2. Players join using room code and WebSocket connection
3. Host starts the game
4. All players can play simultaneously:
   - Each player starts their own timer
   - Players submit their times independently
   - Real-time updates via WebSocket
5. After all players complete, rankings are calculated
6. Winner is announced

## Game Rules

- **Target Time**: Random time between 3.00 and 7.00 seconds
- **Objective**: Stop the timer as close as possible to the target time
- **Ranking**: Based on smallest time difference (closest to target wins)
- **Room Capacity**: 2-8 players per room
- **Room Expiry**: Rooms expire after 24 hours of inactivity

## Error Handling

Common error responses:
- `400 Bad Request`: Invalid request data
- `404 Not Found`: Room not found
- `403 Forbidden`: Not authorized (e.g., only host can start game)
- `409 Conflict`: Game state conflict (e.g., already played, room full)

Example error response:
```json
{
  "error": "Room not found"
}
```

## Frontend Integration

### Basic Flow
1. Create/join room using REST API
2. For online mode, establish WebSocket connection
3. Display room info and player list
4. Implement timer UI with start/stop functionality
5. Submit timing results and display rankings
6. Handle real-time updates for online mode

### WebSocket Integration (Online Mode)
```javascript
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    stompClient.subscribe('/topic/room/' + roomId, function(message) {
        const data = JSON.parse(message.body);
        // Handle real-time updates
    });
});
```

## Security

- All endpoints require JWT authentication
- Room access controlled by participant list
- WebSocket connections authenticated
- Input validation on all requests
- Rate limiting on room creation