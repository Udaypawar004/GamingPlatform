import React, { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { multiplayerAPI, userAPI } from '../utils/api';
import { useWebSocket } from './WebSocketProvider';
import toast from 'react-hot-toast';
import { 
  ArrowLeft, 
  Users, 
  Clock, 
  Target, 
  Play, 
  Square, 
  Trophy, 
  Copy,
  Crown,
  Timer
} from 'lucide-react';

interface Room {
  id: string;
  roomCode: string;
  hostUserId: string;
  hostName: string;
  gameMode: string;
  status: string;
  targetTime: number;
  maxPlayers: number;
  playerIds: string[];
  playerNames: string[];
  readyPlayerIds: string[];
  currentPlayerIndex: number;
}

interface PlayerResult {
  id: string;
  userId: string;
  userName: string;
  actualTime: number;
  timeDifference: number;
  rank: number;
}

const MultiplayerGame: React.FC = () => {
  const [gameState, setGameState] = useState<'setup' | 'lobby' | 'playing' | 'results'>('setup');
  const [currentRoom, setCurrentRoom] = useState<Room | null>(null);
  const [gameMode, setGameMode] = useState<'OFFLINE' | 'ONLINE'>('OFFLINE');
  const [maxPlayers, setMaxPlayers] = useState(4);
  const [roomCode, setRoomCode] = useState('');
  const [isTimerRunning, setIsTimerRunning] = useState(false);
  const [timerValue, setTimerValue] = useState(0);
  const [results, setResults] = useState<PlayerResult[]>([]);
  const [isGameCompleted, setIsGameCompleted] = useState(false);
  const [currentUserId, setCurrentUserId] = useState('');
  const [shareLink, setShareLink] = useState('');
  
  const router = useRouter();
  const timerRef = useRef<NodeJS.Timeout | null>(null);
  const startTimeRef = useRef<number>(0);
  const stopwatchRef = useRef<HTMLDivElement>(null);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const pollIntervalRef = useRef<NodeJS.Timeout | null>(null);
  const { client, isConnected, connect, disconnect } = useWebSocket();

  useEffect(() => {
    loadCurrentUser();
  }, []);

  const loadCurrentUser = async () => {
    try {
      // Get user profile to get the actual MongoDB user ID
      const response = await userAPI.getProfile();
      setCurrentUserId(response.data.id);
    } catch (error) {
      console.error('Error loading user:', error);
    }
  };

  const createRoom = async () => {
    // Ensure user ID is loaded
    if (!currentUserId) {
      await loadCurrentUser();
    }
    
    try {
      const response = await multiplayerAPI.createRoom(gameMode, maxPlayers);
      setCurrentRoom(response.data.room);
      setShareLink(response.data.shareLink);
      setGameState('lobby');
      
      // Start polling for room updates
      startRoomPolling(response.data.room.id);
      
      if (gameMode === 'ONLINE') {
        connect();
        subscribeToRoom(response.data.room.id);
      }
      
      toast.success('Room created successfully!');
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Failed to create room');
    }
  };

  const joinRoom = async () => {
    if (!roomCode.trim()) {
      toast.error('Please enter a room code');
      return;
    }
    
    // Ensure user ID is loaded
    if (!currentUserId) {
      await loadCurrentUser();
    }
    
    try {
      const response = await multiplayerAPI.joinRoom(roomCode.toUpperCase());
      setCurrentRoom(response.data.room);
      setGameState('lobby');
      
      // Start polling for room updates
      startRoomPolling(response.data.room.id);
      
      if (response.data.room.gameMode === 'ONLINE') {
        connect();
        subscribeToRoom(response.data.room.id);
      }
      
      toast.success('Joined room successfully!');
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Failed to join room');
    }
  };

  const toggleReady = async () => {
    if (!currentRoom || !currentUserId) {
      toast.error('Please wait for user data to load');
      return;
    }
    
    const token = localStorage.getItem('token');
    if (!token) {
      toast.error('Authentication required. Please login again.');
      router.push('/login');
      return;
    }
    
    try {
      console.log('Toggling ready for user:', currentUserId, 'in room:', currentRoom.id);
      console.log('Using token:', token.substring(0, 20) + '...');
      const response = await multiplayerAPI.toggleReady(currentRoom.id);
      setCurrentRoom(response.data.room);
      toast.success('Ready status updated!');
    } catch (error: any) {
      console.error('Toggle ready error:', error);
      if (error.response?.status === 403 || error.response?.status === 401) {
        toast.error('Session expired. Please login again.');
        localStorage.removeItem('token');
        router.push('/login');
      } else {
        toast.error(error.response?.data?.error || 'Failed to update ready status');
      }
    }
  };

  const startGame = async () => {
    if (!currentRoom) return;
    try {
      const response = await multiplayerAPI.startGame(currentRoom.id);
      setCurrentRoom(response.data.room);
      setGameState('playing');
      setTimerValue(0);
      setIsTimerRunning(false);
      toast.success('Game started!');
      
      // Stop lobby polling and start game polling
      stopRoomPolling();
      startRoomPolling(currentRoom.id);
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Failed to start game');
    }
  };

  const startTimer = () => {
    startTimeRef.current = Date.now();
    setIsTimerRunning(true);
    setTimerValue(0);
    
    timerRef.current = setInterval(() => {
      const elapsed = (Date.now() - startTimeRef.current) / 1000;
      setTimerValue(elapsed);
    }, 10);
  };

  const stopTimer = async () => {
    if (!isTimerRunning || !currentRoom) return;
    
    if (timerRef.current) {
      clearInterval(timerRef.current);
    }
    
    const actualTime = (Date.now() - startTimeRef.current) / 1000;
    setIsTimerRunning(false);
    
    try {
      const response = await multiplayerAPI.playTurn(currentRoom.id, actualTime);
      // Update room state immediately after playing turn
      setCurrentRoom(response.data.room);
      checkGameCompletion();
    } catch (error: any) {
      alert('Error submitting time: ' + error.response?.data?.error);
    }
  };

  const checkGameCompletion = async () => {
    if (!currentRoom) return;
    
    try {
      const response = await multiplayerAPI.getRoomResults(currentRoom.id);
      setResults(response.data.results);
      setIsGameCompleted(response.data.isCompleted);
      setCurrentRoom(response.data.room);
    } catch (error) {
      console.error('Error checking completion:', error);
    }
  };

  const subscribeToRoom = (roomId: string) => {
    if (client && isConnected) {
      client.subscribe(`/topic/room/${roomId}`, (message) => {
        const data = JSON.parse(message.body);
        handleWebSocketMessage(data);
      });
    }
  };

  const startRoomPolling = (roomId: string) => {
    // Clear existing polling
    if (pollIntervalRef.current) {
      clearInterval(pollIntervalRef.current);
    }
    
    // Poll every 1 second for room updates
    pollIntervalRef.current = setInterval(async () => {
      try {
        const response = await multiplayerAPI.getRoomResults(roomId);
        const updatedRoom = response.data.room;
        
        // Always update room state to ensure fresh data
        setCurrentRoom(updatedRoom);
        
        // Update results if game is in progress
        if (response.data.results && response.data.results.length > 0) {
          setResults(response.data.results);
        }
        
        // Check if game completed
        if (response.data.isCompleted) {
          setIsGameCompleted(true);
          setGameState('results');
          stopRoomPolling();
        }
        
        // Auto-transition to playing state if game started
        if (updatedRoom.status === 'IN_PROGRESS' && gameState === 'lobby') {
          setGameState('playing');
        }
      } catch (error) {
        console.error('Polling error:', error);
      }
    }, 1000);
  };

  const stopRoomPolling = () => {
    if (pollIntervalRef.current) {
      clearInterval(pollIntervalRef.current);
      pollIntervalRef.current = null;
    }
  };

  const handleWebSocketMessage = (data: any) => {
    if (data.result) {
      checkGameCompletion();
    }
    if (data.room) {
      setCurrentRoom(data.room);
    }
  };

  const copyShareLink = () => {
    navigator.clipboard.writeText(shareLink);
    toast.success('Share link copied to clipboard!');
  };

  const copyRoomCode = () => {
    if (currentRoom) {
      navigator.clipboard.writeText(currentRoom.roomCode);
      toast.success('Room code copied!');
    }
  };

  const isMyTurn = () => {
    if (!currentRoom || !currentUserId) return false;
    if (currentRoom.gameMode === 'ONLINE') return true;
    
    // For OFFLINE mode, check if it's actually my turn
    const currentPlayerId = currentRoom.playerIds[currentRoom.currentPlayerIndex];
    console.log('Turn check - Current player ID:', currentPlayerId, 'My ID:', currentUserId, 'Index:', currentRoom.currentPlayerIndex);
    return currentPlayerId === currentUserId;
  };

  const hasPlayed = () => {
    return results.some(result => result.userId === currentUserId);
  };

  useEffect(() => {
    if (gameState === 'playing' && stopwatchRef.current && buttonRef.current) {
      gsap.fromTo(stopwatchRef.current,
        { scale: 0.8, opacity: 0 },
        { scale: 1, opacity: 1, duration: 0.6, ease: 'back.out(1.7)' }
      );
      gsap.fromTo(buttonRef.current,
        { y: 30, opacity: 0 },
        { y: 0, opacity: 1, duration: 0.5, delay: 0.3 }
      );
    }
  }, [gameState]);

  useEffect(() => {
    if (isGameCompleted) {
      setGameState('results');
    }
  }, [isGameCompleted]);

  useEffect(() => {
    return () => {
      disconnect();
      stopRoomPolling();
      if (timerRef.current) {
        clearInterval(timerRef.current);
      }
    };
  }, []);

  // Setup Screen
  if (gameState === 'setup') {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
        <div className="max-w-2xl mx-auto">
          <button
            onClick={() => router.push('/dashboard')}
            className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Dashboard</span>
          </button>

          <div className="gaming-card p-8 text-center">
            <div className="w-20 h-20 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-6">
              <Users className="w-10 h-10 text-white" />
            </div>
            
            <h1 className="text-4xl font-bold gaming-font text-glow mb-4">
              Multiplayer Timer
            </h1>
            
            <p className="text-gray-400 mb-8">
              Challenge your friends in a precision timing battle!
            </p>

            {/* Create Room */}
            <div className="gaming-card p-6 mb-6">
              <h2 className="text-xl font-semibold gaming-font mb-4 text-gaming-purple">Create Room</h2>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-300 mb-2">Game Mode</label>
                  <div className="grid grid-cols-2 gap-3">
                    <button
                      onClick={() => setGameMode('OFFLINE')}
                      className={`p-3 rounded-lg border-2 transition-all ${
                        gameMode === 'OFFLINE'
                          ? 'border-gaming-purple bg-gaming-purple/20 text-gaming-purple'
                          : 'border-white/20 bg-white/5 hover:border-gaming-purple/50 text-white'
                      }`}
                    >
                      <Timer className="w-5 h-5 mx-auto mb-1" />
                      <div className="text-sm font-bold">Pass & Play</div>
                    </button>
                    <button
                      onClick={() => setGameMode('ONLINE')}
                      className={`p-3 rounded-lg border-2 transition-all ${
                        gameMode === 'ONLINE'
                          ? 'border-gaming-blue bg-gaming-blue/20 text-gaming-blue'
                          : 'border-white/20 bg-white/5 hover:border-gaming-blue/50 text-white'
                      }`}
                    >
                      <Users className="w-5 h-5 mx-auto mb-1" />
                      <div className="text-sm font-bold">Real-time</div>
                    </button>
                  </div>
                </div>
                <div>
                  <label className="block text-sm font-medium text-gray-300 mb-2">Max Players</label>
                  <div className="grid grid-cols-4 gap-2">
                    {[2, 4, 6, 8].map((num) => (
                      <button
                        key={num}
                        onClick={() => setMaxPlayers(num)}
                        className={`p-2 rounded-lg border-2 transition-all ${
                          maxPlayers === num
                            ? 'border-gaming-yellow bg-gaming-yellow/20 text-gaming-yellow'
                            : 'border-white/20 bg-white/5 hover:border-gaming-yellow/50 text-white'
                        }`}
                      >
                        {num}
                      </button>
                    ))}
                  </div>
                </div>
                <button
                  onClick={createRoom}
                  className="w-full gaming-button py-3 font-semibold gaming-font neon-glow"
                >
                  CREATE ROOM
                </button>
              </div>
            </div>

            {/* Join Room */}
            <div className="gaming-card p-6">
              <h2 className="text-xl font-semibold gaming-font mb-4 text-gaming-blue">Join Room</h2>
              <div className="space-y-4">
                <input
                  type="text"
                  placeholder="Enter Room Code (e.g. ABC123)"
                  value={roomCode}
                  onChange={(e) => setRoomCode(e.target.value.toUpperCase())}
                  className="w-full p-3 bg-white/10 border border-white/20 rounded-lg text-white placeholder-gray-400 focus:border-gaming-blue focus:outline-none"
                  maxLength={6}
                />
                <button
                  onClick={joinRoom}
                  className="w-full gaming-button py-3 font-semibold gaming-font"
                >
                  JOIN ROOM
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Lobby Screen
  if (gameState === 'lobby' && currentRoom) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
        <div className="max-w-2xl mx-auto">
          <button
            onClick={() => {
              setGameState('setup');
              setCurrentRoom(null);
              stopRoomPolling();
              disconnect();
            }}
            className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
            <span>Leave Room</span>
          </button>

          <div className="gaming-card p-8 text-center mb-6">
            <div className="w-16 h-16 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-4">
              <Users className="w-8 h-8 text-white" />
            </div>
            
            <h1 className="text-3xl font-bold gaming-font text-glow mb-2">
              Room: {currentRoom.roomCode}
            </h1>
            
            <p className="text-gray-400 mb-4">
              {currentRoom.gameMode} Mode • {currentRoom.playerNames.length}/{currentRoom.maxPlayers} Players
            </p>

            <div className="flex justify-center space-x-4 mb-6">
              <button
                onClick={copyRoomCode}
                className="flex items-center space-x-2 px-4 py-2 bg-white/10 hover:bg-white/20 rounded-lg transition-colors"
              >
                <Copy className="w-4 h-4" />
                <span>Copy Code</span>
              </button>
              {shareLink && (
                <button
                  onClick={copyShareLink}
                  className="flex items-center space-x-2 px-4 py-2 bg-white/10 hover:bg-white/20 rounded-lg transition-colors"
                >
                  <Copy className="w-4 h-4" />
                  <span>Copy Link</span>
                </button>
              )}
            </div>
          </div>

          {/* Players List */}
          <div className="gaming-card p-6 mb-6">
            <h3 className="text-lg font-semibold gaming-font mb-4 text-gaming-purple">Players</h3>
            <div className="grid grid-cols-1 gap-3">
              {currentRoom.playerNames.map((name, index) => {
                const playerId = currentRoom.playerIds[index];
                const isReady = currentRoom.readyPlayerIds?.includes(playerId) || false;
                const isHost = index === 0;
                
                return (
                  <div key={index} className="flex items-center justify-between p-3 bg-white/5 rounded-lg">
                    <div className="flex items-center space-x-3">
                      <div className={`w-3 h-3 rounded-full ${
                        isHost ? 'bg-gaming-yellow' : 
                        isReady ? 'bg-gaming-green' : 'bg-gray-500'
                      }`}></div>
                      <span className="font-medium">{name}</span>
                      {isReady && !isHost && <span className="text-xs text-gaming-green">✓ Ready</span>}
                      {!isReady && !isHost && <span className="text-xs text-gray-400">Waiting...</span>}
                    </div>
                    {isHost && <Crown className="w-5 h-5 text-gaming-yellow" />}
                  </div>
                );
              })}
            </div>
          </div>

          {/* Debug Info */}
          <div className="text-xs text-gray-500 mb-4 text-center">
            <p>Your ID: {currentUserId}</p>
            <p>Host ID: {currentRoom.hostUserId}</p>
            <p>Is Host: {currentRoom.hostUserId === currentUserId ? 'YES' : 'NO'}</p>
            <p>Ready Count: {currentRoom.readyPlayerIds?.length || 0}/{currentRoom.playerNames.length - 1}</p>
            <p>Ready IDs: [{currentRoom.readyPlayerIds?.join(', ') || 'None'}]</p>
            <p>Am I Ready: {currentRoom.readyPlayerIds?.includes(currentUserId) ? 'YES' : 'NO'}</p>
          </div>

          {/* Game Controls */}
          <div className="text-center">
            {currentRoom.hostUserId === currentUserId ? (
              // Host controls
              <div className="space-y-4">
                <div className="text-sm text-gray-400">
                  Ready: {currentRoom.readyPlayerIds?.length || 0}/{currentRoom.playerNames.length - 1} players
                  <br />
                  <span className="text-xs">Ready players: {currentRoom.readyPlayerIds?.join(', ') || 'None'}</span>
                </div>
                <button
                  onClick={startGame}
                  disabled={currentRoom.playerNames.length < 2 || (currentRoom.readyPlayerIds?.length || 0) < currentRoom.playerNames.length - 1}
                  className="gaming-button px-8 py-3 text-lg font-bold gaming-font neon-glow disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  <Play className="w-5 h-5 inline mr-2" />
                  START GAME
                </button>
                {(currentRoom.readyPlayerIds?.length || 0) < currentRoom.playerNames.length - 1 && (
                  <p className="text-xs text-gray-400">Waiting for all players to be ready...</p>
                )}
              </div>
            ) : (
              // Non-host controls
              <div className="space-y-4">
                <button
                  onClick={toggleReady}
                  disabled={!currentUserId}
                  className={`gaming-button px-8 py-3 text-lg font-bold gaming-font disabled:opacity-50 disabled:cursor-not-allowed ${
                    currentRoom.readyPlayerIds?.includes(currentUserId) 
                      ? 'bg-green-600 hover:bg-green-700 text-white' 
                      : 'neon-glow'
                  }`}
                >
                  {!currentUserId ? (
                    <>⏳ LOADING...</>
                  ) : currentRoom.readyPlayerIds?.includes(currentUserId) ? (
                    <>✓ READY</>
                  ) : (
                    <>⏳ NOT READY</>
                  )}
                </button>
                <div className="gaming-card p-4">
                  <p className="text-gray-400">Waiting for {currentRoom.hostName} to start...</p>
                  <p className="text-xs text-gray-500 mt-2">
                    Ready: {currentRoom.readyPlayerIds?.length || 0}/{currentRoom.playerNames.length - 1}
                  </p>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    );
  }

  // Playing Screen
  if (gameState === 'playing' && currentRoom) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
        <div className="max-w-2xl mx-auto">
          <div className="gaming-card p-4 mb-6">
            <div className="flex justify-between items-center">
              <div className="flex items-center space-x-4">
                <div className="text-sm text-gray-400">
                  Room: {currentRoom.roomCode}
                </div>
                <div className="text-sm text-gray-400">
                  {currentRoom.gameMode} Mode
                </div>
              </div>
              <div className="flex items-center space-x-2 text-gaming-blue">
                <Target className="w-4 h-4" />
                <span className="text-xl font-bold">{currentRoom.targetTime.toFixed(2)}s</span>
              </div>
            </div>
          </div>

          <div className="gaming-card p-6 mb-6 text-center">
            <h2 className="text-2xl font-bold gaming-font mb-4 text-gaming-purple">
              Target: {currentRoom.targetTime.toFixed(2)} seconds
            </h2>
            {currentRoom.gameMode === 'OFFLINE' && (
              <div className="text-gray-400 mb-2">
                {isMyTurn() ? (
                  <span className="text-gaming-green font-semibold">🎯 Your turn!</span>
                ) : (
                  <span>Waiting for {currentRoom.playerNames[currentRoom.currentPlayerIndex]}'s turn</span>
                )}
                <div className="text-xs mt-1">
                  Current Index: {currentRoom.currentPlayerIndex} | 
                  Current Player: {currentRoom.playerNames[currentRoom.currentPlayerIndex]} | 
                  Results: {results.length}/{currentRoom.playerIds.length}
                </div>
              </div>
            )}
          </div>

          {/* Stopwatch */}
          <div ref={stopwatchRef} className="gaming-card p-12 mb-6 text-center">
            <div className="text-8xl font-bold gaming-font text-glow mb-8">
              {timerValue.toFixed(2)}s
            </div>
            
            <div className="w-32 h-32 mx-auto mb-8 relative">
              <div className={`absolute inset-0 rounded-full ${
                isTimerRunning ? 'bg-gradient-to-r from-gaming-green to-gaming-blue animate-pulse' : 'bg-gradient-to-r from-gaming-purple to-gaming-blue'
              }`}></div>
              <div className="absolute inset-2 bg-gray-900 rounded-full flex items-center justify-center">
                <Clock className="w-16 h-16 text-white" />
              </div>
            </div>
          </div>

          {/* Control Button */}
          <div className="text-center">
            {(isMyTurn() && !hasPlayed()) ? (
              <button
                ref={buttonRef}
                onClick={isTimerRunning ? stopTimer : startTimer}
                className={`gaming-button px-12 py-4 text-xl font-bold gaming-font neon-glow ${
                  isTimerRunning ? 'bg-red-600 hover:bg-red-700' : ''
                }`}
              >
                {isTimerRunning ? (
                  <><Square className="w-6 h-6 inline mr-2" />STOP</>
                ) : (
                  <><Play className="w-6 h-6 inline mr-2" />START</>
                )}
              </button>
            ) : hasPlayed() ? (
              <div className="gaming-card p-6">
                <div className="text-gaming-green mb-2">
                  <Trophy className="w-8 h-8 mx-auto" />
                </div>
                <p className="text-gaming-green font-semibold">You have completed your turn!</p>
              </div>
            ) : (
              <div className="gaming-card p-6">
                <div className="animate-pulse text-gaming-blue mb-2">
                  <Clock className="w-8 h-8 mx-auto" />
                </div>
                <p className="text-gray-400">Wait for your turn...</p>
              </div>
            )}
          </div>
        </div>
      </div>
    );
  }

  // Results Screen
  if (gameState === 'results' || (isGameCompleted && results.length > 0)) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4 flex items-center justify-center">
        <div className="gaming-card p-8 text-center max-w-md w-full">
          <div className="w-20 h-20 bg-gradient-to-r from-gaming-yellow to-gaming-purple rounded-full flex items-center justify-center mx-auto mb-6 animate-bounce">
            <Trophy className="w-10 h-10 text-white" />
          </div>
          
          <h2 className="text-3xl font-bold gaming-font text-glow mb-6">
            🏆 Final Results
          </h2>
          
          <div className="space-y-3 mb-8">
            {results.map((result, index) => (
              <div
                key={result.id}
                className={`flex justify-between items-center p-4 rounded-lg ${
                  index === 0 ? 'bg-gradient-to-r from-yellow-600/20 to-yellow-500/20 border border-yellow-500/30' :
                  index === 1 ? 'bg-gradient-to-r from-gray-600/20 to-gray-500/20 border border-gray-500/30' :
                  index === 2 ? 'bg-gradient-to-r from-orange-600/20 to-orange-500/20 border border-orange-500/30' :
                  'bg-white/5 border border-white/10'
                }`}
              >
                <div className="flex items-center space-x-3">
                  <span className="text-2xl">
                    {index === 0 ? '🥇' : index === 1 ? '🥈' : index === 2 ? '🥉' : `${index + 1}.`}
                  </span>
                  <span className="font-semibold">{result.userName}</span>
                </div>
                <div className="text-right">
                  <div className="font-bold">{result.actualTime.toFixed(2)}s</div>
                  <div className="text-sm text-gray-400">
                    ±{result.timeDifference.toFixed(2)}s
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="space-y-4">
            <button
              onClick={() => {
                setGameState('setup');
                setCurrentRoom(null);
                setResults([]);
                setIsGameCompleted(false);
                setTimerValue(0);
                stopRoomPolling();
                disconnect();
              }}
              className="w-full gaming-button py-3 font-semibold gaming-font neon-glow"
            >
              PLAY AGAIN
            </button>
            <button
              onClick={() => router.push('/dashboard')}
              className="w-full px-4 py-3 bg-white/10 hover:bg-white/20 rounded-lg transition-colors"
            >
              Back to Dashboard
            </button>
          </div>
        </div>
      </div>
    );
  }

  return null;
};

export default MultiplayerGame;