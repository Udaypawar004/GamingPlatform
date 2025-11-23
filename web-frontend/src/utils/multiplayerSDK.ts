interface MatchState {
  matchId: string;
  status: 'WAITING' | 'ACTIVE' | 'FINISHED';
  targetTime: number;
  players: string[];
  startTime?: number;
  result?: any;
}

interface MultiplayerConfig {
  apiBaseUrl: string;
  wsUrl: string;
  reconnectAttempts: number;
  heartbeatInterval: number;
}

export class MultiplayerSDK {
  private ws: WebSocket | null = null;
  private config: MultiplayerConfig;
  private reconnectCount = 0;
  private heartbeatTimer: NodeJS.Timeout | null = null;
  private messageQueue: any[] = [];
  private connected = false;
  private matchId: string | null = null;
  private listeners: Map<string, Function[]> = new Map();

  constructor(config: Partial<MultiplayerConfig> = {}) {
    this.config = {
      apiBaseUrl: config.apiBaseUrl || 'http://localhost:8080',
      wsUrl: config.wsUrl || 'ws://localhost:8080/ws/multiplayer',
      reconnectAttempts: config.reconnectAttempts || 5,
      heartbeatInterval: config.heartbeatInterval || 30000
    };
  }

  // Connection Management
  connect(token: string): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        this.ws = new WebSocket(`${this.config.wsUrl}?token=${token}`);
        
        this.ws.onopen = () => {
          this.connected = true;
          this.reconnectCount = 0;
          this.startHeartbeat();
          this.flushMessageQueue();
          this.emit('connected');
          resolve();
        };

        this.ws.onmessage = (event) => {
          const message = JSON.parse(event.data);
          this.handleMessage(message);
        };

        this.ws.onclose = () => {
          this.connected = false;
          this.stopHeartbeat();
          this.emit('disconnected');
          this.attemptReconnect(token);
        };

        this.ws.onerror = (error) => {
          this.emit('error', error);
          reject(error);
        };

      } catch (error) {
        reject(error);
      }
    });
  }

  private attemptReconnect(token: string) {
    if (this.reconnectCount < this.config.reconnectAttempts) {
      this.reconnectCount++;
      setTimeout(() => {
        this.connect(token);
      }, Math.pow(2, this.reconnectCount) * 1000);
    }
  }

  private startHeartbeat() {
    this.heartbeatTimer = setInterval(() => {
      this.send({ type: 'HEARTBEAT' });
    }, this.config.heartbeatInterval);
  }

  private stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
  }

  // Messaging
  private send(message: any) {
    if (this.connected && this.ws) {
      this.ws.send(JSON.stringify(message));
    } else {
      this.messageQueue.push(message);
    }
  }

  private flushMessageQueue() {
    while (this.messageQueue.length > 0) {
      const message = this.messageQueue.shift();
      this.send(message);
    }
  }

  private handleMessage(message: any) {
    switch (message.type) {
      case 'MATCH_STATE':
        this.emit('matchState', message.data);
        break;
      case 'MATCH_STARTED':
        this.matchId = message.data.matchId;
        this.emit('matchStarted', message.data);
        break;
      case 'MATCH_FINISHED':
        this.emit('matchFinished', message.data);
        break;
      case 'PLAYER_SUBMITTED':
        this.emit('playerSubmitted', message.data);
        break;
      case 'ERROR':
        this.emit('error', message.data);
        break;
    }
  }

  // Game Actions
  async joinMatchmaking(gameId: string, entryFee: number, skillLevel: string): Promise<any> {
    const response = await fetch(`${this.config.apiBaseUrl}/api/multiplayer/auth/matchmaking/join`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify({ gameId, entryFee, skillLevel })
    });
    return response.json();
  }

  async leaveMatchmaking(): Promise<any> {
    const response = await fetch(`${this.config.apiBaseUrl}/api/multiplayer/auth/matchmaking/leave`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    });
    return response.json();
  }

  submitTime(submittedTime: number): void {
    if (!this.matchId) return;
    
    const inputHash = this.generateInputHash(submittedTime);
    this.send({
      type: 'SUBMIT_TIME',
      data: {
        matchId: this.matchId,
        submittedTime,
        inputHash
      }
    });
  }

  setReady(): void {
    if (!this.matchId) return;
    
    this.send({
      type: 'SET_READY',
      data: { matchId: this.matchId }
    });
  }

  private generateInputHash(submittedTime: number): string {
    // Simple hash - in production use proper HMAC
    return String((submittedTime * 1000).toString().split('').reduce((a, b) => {
      a = ((a << 5) - a) + b.charCodeAt(0);
      return a & a;
    }, 0));
  }

  // Event System
  on(event: string, callback: Function) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, []);
    }
    this.listeners.get(event)!.push(callback);
  }

  off(event: string, callback: Function) {
    const callbacks = this.listeners.get(event);
    if (callbacks) {
      const index = callbacks.indexOf(callback);
      if (index > -1) {
        callbacks.splice(index, 1);
      }
    }
  }

  private emit(event: string, data?: any) {
    const callbacks = this.listeners.get(event);
    if (callbacks) {
      callbacks.forEach(callback => callback(data));
    }
  }

  // Cleanup
  disconnect() {
    this.connected = false;
    this.stopHeartbeat();
    if (this.ws) {
      this.ws.close();
      this.ws = null;
    }
    this.listeners.clear();
  }
}

// React Hook
import { useState, useEffect, useRef } from 'react';

export function useMultiplayer(config?: Partial<MultiplayerConfig>) {
  const [sdk] = useState(() => new MultiplayerSDK(config));
  const [connected, setConnected] = useState(false);
  const [matchState, setMatchState] = useState<MatchState | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    sdk.on('connected', () => setConnected(true));
    sdk.on('disconnected', () => setConnected(false));
    sdk.on('matchState', setMatchState);
    sdk.on('error', (err: any) => setError(err.message || 'Unknown error'));

    return () => {
      sdk.disconnect();
    };
  }, [sdk]);

  const connect = async (token: string) => {
    try {
      await sdk.connect(token);
      setError(null);
    } catch (err: any) {
      setError(err.message);
    }
  };

  return {
    sdk,
    connected,
    matchState,
    error,
    connect,
    joinMatchmaking: sdk.joinMatchmaking.bind(sdk),
    leaveMatchmaking: sdk.leaveMatchmaking.bind(sdk),
    submitTime: sdk.submitTime.bind(sdk),
    setReady: sdk.setReady.bind(sdk)
  };
}