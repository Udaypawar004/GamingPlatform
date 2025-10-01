import React, { createContext, useContext, useEffect, useState } from 'react';
import SockJS from 'sockjs-client';
import { Stomp, CompatClient } from '@stomp/stompjs';

interface WebSocketContextType {
  client: CompatClient | null;
  isConnected: boolean;
  connect: () => void;
  disconnect: () => void;
}

const WebSocketContext = createContext<WebSocketContextType>({
  client: null,
  isConnected: false,
  connect: () => {},
  disconnect: () => {},
});

export const useWebSocket = () => useContext(WebSocketContext);

interface WebSocketProviderProps {
  children: React.ReactNode;
}

export const WebSocketProvider: React.FC<WebSocketProviderProps> = ({ children }) => {
  const [client, setClient] = useState<CompatClient | null>(null);
  const [isConnected, setIsConnected] = useState(false);

  const connect = () => {
    const token = localStorage.getItem('token');
    if (!token) return;

    const socket = new SockJS('http://localhost:8080/ws');
    const stompClient = Stomp.over(socket);
    
    stompClient.connect(
      { Authorization: `Bearer ${token}` },
      () => {
        setClient(stompClient);
        setIsConnected(true);
      },
      (error) => {
        console.error('WebSocket connection error:', error);
        setIsConnected(false);
      }
    );
  };

  const disconnect = () => {
    if (client) {
      client.disconnect();
      setClient(null);
      setIsConnected(false);
    }
  };

  useEffect(() => {
    return () => {
      disconnect();
    };
  }, []);

  return (
    <WebSocketContext.Provider value={{ client, isConnected, connect, disconnect }}>
      {children}
    </WebSocketContext.Provider>
  );
};