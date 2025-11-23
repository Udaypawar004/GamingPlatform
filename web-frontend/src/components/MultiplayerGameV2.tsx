import React, { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { useMultiplayer } from '../utils/multiplayerSDK';
import toast from 'react-hot-toast';
import { 
  ArrowLeft, 
  Users, 
  Clock, 
  Target, 
  Play, 
  Square, 
  Trophy,
  Eye,
  Wifi,
  WifiOff
} from 'lucide-react';

interface Player {
  user_id: string;
  status: 'ready' | 'playing' | 'finished';
  submitted_time?: number;
  accuracy?: number;
}

export default function MultiplayerGameV2() {
  const [gamePhase, setGamePhase] = useState<'matchmaking' | 'lobby' | 'playing' | 'results'>('matchmaking');
  const [entryFee, setEntryFee] = useState(50);
  const [skillLevel, setSkillLevel] = useState('MEDIUM');
  const [isTimerRunning, setIsTimerRunning] = useState(false);
  const [timerValue, setTimerValue] = useState(0);
  const [targetTime, setTargetTime] = useState(0);
  const [matchmakingStatus, setMatchmakingStatus] = useState<string>('');
  const [players, setPlayers] = useState<Player[]>([]);
  const [spectatorMode, setSpectatorMode] = useState(false);
  
  const router = useRouter();
  const timerRef = useRef<NodeJS.Timeout | null>(null);
  const startTimeRef = useRef<number>(0);
  
  const { 
    sdk, 
    connectionState, 
    gameState, 
    error,
    connect,
    disconnect,
    joinMatchmaking,
    submitInput
  } = useMultiplayer(
    process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080',
    process.env.NEXT_PUBLIC_WS_URL || 'ws://localhost:8080'
  );

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      connect(token);
    }

    return () => {
      disconnect();
    };
  }, []);

  useEffect(() => {
    if (gameState) {
      setPlayers(gameState.players || []);
      setTargetTime(gameState.target_time || 0);
      
      if (gameState.phase === 'running' && gamePhase !== 'playing') {
        setGamePhase('playing');
        setTimerValue(0);
        setIsTimerRunning(false);
      } else if (gameState.phase === 'finished') {
        setGamePhase('results');
        setIsTimerRunning(false);
      }
    }
  }, [gameState]);

  useEffect(() => {
    if (error) {
      toast.error(error);
    }
  }, [error]);

  useEffect(() => {
    if (isTimerRunning) {
      timerRef.current = setInterval(() => {
        setTimerValue(prev => prev + 0.01);
      }, 10);
    } else {
      if (timerRef.current) {
        clearInterval(timerRef.current);
      }
    }
    return () => {
      if (timerRef.current) {
        clearInterval(timerRef.current);
      }
    };
  }, [isTimerRunning]);

  const handleJoinMatchmaking = async () => {
    try {
      setMatchmakingStatus('Joining queue...');
      const result = await joinMatchmaking('stopwatch_v1', entryFee, skillLevel);
      
      if (result.status === 'matched') {
        setGamePhase('lobby');
        setMatchmakingStatus('Match found!');
        sdk.joinRoom(result.match_id);
      } else if (result.status === 'queued') {
        setMatchmakingStatus(`In queue... Estimated wait: ${result.estimated_wait}s`);
        // Poll for match updates
        pollMatchmakingStatus();
      } else {
        setMatchmakingStatus(result.error || 'Failed to join matchmaking');
      }
    } catch (error: any) {
      toast.error('Failed to join matchmaking');
      setMatchmakingStatus('');
    }
  };

  const pollMatchmakingStatus = () => {
    const interval = setInterval(async () => {
      try {
        const response = await fetch('/api/multiplayer/v2/matchmaking/status', {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        });
        const status = await response.json();
        
        if (status.status === 'matched') {
          clearInterval(interval);
          setGamePhase('lobby');
          setMatchmakingStatus('Match found!');
        } else if (status.status === 'not_queued') {
          clearInterval(interval);
          setMatchmakingStatus('');
        }
      } catch (error) {
        clearInterval(interval);
      }
    }, 2000);

    // Clear after 60 seconds
    setTimeout(() => clearInterval(interval), 60000);
  };

  const handleLeaveMatchmaking = async () => {
    try {
      await sdk.leaveMatchmaking();
      setMatchmakingStatus('');
    } catch (error) {
      toast.error('Failed to leave matchmaking');
    }
  };

  const handleStartTimer = () => {
    if (!isTimerRunning) {
      startTimeRef.current = Date.now();
      setIsTimerRunning(true);
      setTimerValue(0);
    }
  };

  const handleStopTimer = () => {
    if (isTimerRunning) {
      setIsTimerRunning(false);
      const actualTime = (Date.now() - startTimeRef.current) / 1000;
      
      // Submit to server
      submitInput('stop_timer', {
        elapsed_ms: actualTime * 1000,
        client_timestamp: Date.now()
      });
    }
  };

  const handleSpectateMode = () => {
    setSpectatorMode(true);
    if (gameState?.room_id) {
      sdk.joinAsSpectator(gameState.room_id);
    }
  };

  // Matchmaking Screen
  if (gamePhase === 'matchmaking') {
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
              Multiplayer Matchmaking
            </h1>

            {/* Connection Status */}
            <div className="flex items-center justify-center space-x-2 mb-6">
              {connectionState === 'connected' ? (
                <>
                  <Wifi className="w-5 h-5 text-green-400" />
                  <span className="text-green-400">Connected</span>
                </>
              ) : (
                <>
                  <WifiOff className="w-5 h-5 text-red-400" />
                  <span className="text-red-400">Disconnected</span>
                </>
              )}
            </div>

            {/* Entry Fee Selection */}
            <div className="mb-6">
              <label className="block text-sm font-medium text-gray-300 mb-2">Entry Fee</label>
              <div className="grid grid-cols-4 gap-3">
                {[25, 50, 100, 200].map((fee) => (
                  <button
                    key={fee}
                    onClick={() => setEntryFee(fee)}
                    className={`p-3 rounded-lg border-2 transition-all ${
                      entryFee === fee
                        ? 'border-gaming-yellow bg-gaming-yellow/20 text-gaming-yellow'
                        : 'border-white/20 bg-white/5 hover:border-gaming-yellow/50 text-white'
                    }`}
                  >
                    ₹{fee}
                  </button>
                ))}
              </div>
            </div>

            {/* Skill Level Selection */}
            <div className="mb-8">
              <label className="block text-sm font-medium text-gray-300 mb-2">Skill Level</label>
              <select
                value={skillLevel}
                onChange={(e) => setSkillLevel(e.target.value)}
                className="w-full p-3 bg-white/10 border border-white/20 rounded-lg text-white"
              >
                <option value="BEGINNER">Beginner</option>
                <option value="EASY">Easy</option>
                <option value="MEDIUM">Medium</option>
                <option value="HARD">Hard</option>
                <option value="PROFESSIONAL">Professional</option>
                <option value="ELITE">Elite</option>
              </select>
            </div>

            {/* Matchmaking Status */}
            {matchmakingStatus && (
              <div className="gaming-card p-4 mb-6 bg-gaming-blue/20">
                <p className="text-gaming-blue">{matchmakingStatus}</p>
              </div>
            )}

            {/* Action Buttons */}
            <div className="space-y-4">
              {!matchmakingStatus ? (
                <button
                  onClick={handleJoinMatchmaking}
                  disabled={connectionState !== 'connected'}
                  className="w-full gaming-button py-3 font-semibold gaming-font neon-glow disabled:opacity-50"
                >
                  Find Match (₹{entryFee})
                </button>
              ) : (
                <button
                  onClick={handleLeaveMatchmaking}
                  className="w-full px-4 py-3 bg-red-600 hover:bg-red-700 rounded-lg transition-colors"
                >
                  Cancel Matchmaking
                </button>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Playing Screen
  if (gamePhase === 'playing') {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
        <div className="max-w-2xl mx-auto">
          {/* Game Info */}
          <div className="gaming-card p-4 mb-6">
            <div className="flex justify-between items-center">
              <div className="flex items-center space-x-4">
                <div className="text-sm text-gray-400">
                  Players: {players.length}
                </div>
                {spectatorMode && (
                  <div className="flex items-center space-x-1 text-gaming-blue">
                    <Eye className="w-4 h-4" />
                    <span className="text-sm">Spectating</span>
                  </div>
                )}
              </div>
              <div className="flex items-center space-x-2 text-gaming-blue">
                <Target className="w-4 h-4" />
                <span className="text-xl font-bold">{targetTime.toFixed(2)}s</span>
              </div>
            </div>
          </div>

          {/* Stopwatch */}
          <div className="gaming-card p-12 mb-6 text-center">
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

          {/* Controls */}
          <div className="text-center">
            {!spectatorMode ? (
              <button
                onClick={isTimerRunning ? handleStopTimer : handleStartTimer}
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
            ) : (
              <div className="gaming-card p-6">
                <Eye className="w-8 h-8 mx-auto mb-2 text-gaming-blue" />
                <p className="text-gaming-blue">Spectating Match</p>
              </div>
            )}
          </div>

          {/* Player Status */}
          <div className="mt-8 gaming-card p-6">
            <h3 className="text-lg font-semibold mb-4">Players</h3>
            <div className="space-y-2">
              {players.map((player, index) => (
                <div key={player.user_id} className="flex justify-between items-center p-3 bg-white/5 rounded-lg">
                  <span>Player {index + 1}</span>
                  <div className="flex items-center space-x-2">
                    <span className={`text-sm px-2 py-1 rounded ${
                      player.status === 'finished' ? 'bg-green-600' :
                      player.status === 'playing' ? 'bg-yellow-600' : 'bg-gray-600'
                    }`}>
                      {player.status}
                    </span>
                    {player.submitted_time && (
                      <span className="text-sm text-gray-400">
                        {player.submitted_time.toFixed(2)}s
                      </span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    );
  }

  return null;
}