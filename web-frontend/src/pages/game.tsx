import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { gameAPI, userAPI, paymentAPI } from '../utils/api';
import toast from 'react-hot-toast';
import { ArrowLeft, Target, Clock, Coins, Trophy, Play, Square } from 'lucide-react';
import Navbar from '../components/Navbar';

interface User {
  walletBalance: number;
  freeAttempts: number;
  level: string;
  marginOfError: number;
}

export default function Game() {
  const [user, setUser] = useState<User>({ walletBalance: 0, freeAttempts: 0, level: 'BEGINNER', marginOfError: 0.5 });
  const [gameInfo, setGameInfo] = useState({
    targetTime: 0,
    marginOfError: 0.5,
    level: 'BEGINNER'
  });
  
  const [gameState, setGameState] = useState<'setup' | 'ready' | 'running' | 'finished'>('setup');
  const [betAmount, setBetAmount] = useState(10);
  const [stopwatchTime, setStopwatchTime] = useState(0);
  const [targetTime, setTargetTime] = useState(0);
  const [playerTime, setPlayerTime] = useState(0);
  const [loading, setLoading] = useState(false);
  const [isRunning, setIsRunning] = useState(false);
  
  const router = useRouter();
  const stopwatchRef = useRef<HTMLDivElement>(null);
  const buttonRef = useRef<HTMLButtonElement>(null);
  const intervalRef = useRef<NodeJS.Timeout | null>(null);

  useEffect(() => {
    loadUserProfile();
  }, []);

  useEffect(() => {
    if (isRunning) {
      intervalRef.current = setInterval(() => {
        setStopwatchTime(prev => prev + 0.01);
      }, 10);
    } else {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    }
    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [isRunning]);

  useEffect(() => {
    if (gameState === 'ready' && stopwatchRef.current && buttonRef.current) {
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

  const loadUserProfile = async () => {
    try {
      const response = await userAPI.getProfile();
      setUser(response.data);
    } catch (error) {
      toast.error('Failed to load profile');
      router.push('/login');
    }
  };

  const startGame = async (isFree = false) => {
    if (isFree && user.freeAttempts <= 0) {
      toast.error('No free attempts left');
      return;
    }
    
    if (!isFree && user.walletBalance < betAmount) {
      toast.error('Insufficient wallet balance');
      return;
    }
    
    try {
      const response = await gameAPI.start();
      const gameStart = response.data;
      
      setGameState('ready');
      setStopwatchTime(0);
      setPlayerTime(0);
      setIsRunning(false);
      setGameInfo({
        targetTime: gameStart.targetTime,
        marginOfError: gameStart.marginOfError,
        level: gameStart.level
      });
      setTargetTime(gameStart.targetTime);
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Failed to start game');
    }
  };

  const handleStopwatch = () => {
    if (gameState === 'ready') {
      setIsRunning(true);
      setGameState('running');
      setStopwatchTime(0);
    } else if (gameState === 'running') {
      setIsRunning(false);
      setPlayerTime(stopwatchTime);
      finishGame(stopwatchTime);
    }
  };

  const finishGame = async (playerTime: number) => {
    setLoading(true);
    try {
      const response = await gameAPI.play(betAmount, gameInfo.targetTime, playerTime);
      
      const gameResult = response.data;
      setGameState('finished');
      
      if (gameResult.payout > betAmount) {
        toast.success(`Perfect timing! You won ₹${gameResult.payout.toFixed(2)}!`);
      } else if (gameResult.payout > 0) {
        toast.success(`Good timing! You got ₹${gameResult.payout.toFixed(2)}`);
      } else {
        toast.error(`Close! Off by ${gameResult.timeDifference.toFixed(2)}s`);
      }
      
      setUser({
        walletBalance: gameResult.newWalletBalance,
        freeAttempts: gameResult.freeAttempts,
        level: user.level,
        marginOfError: user.marginOfError
      });
    } catch (error: any) {
      toast.error(error.response?.data?.error || 'Game submission failed');
    } finally {
      setLoading(false);
    }
  };


  
  const isWin = () => {
    const difference = Math.abs(playerTime - gameInfo.targetTime);
    return difference <= gameInfo.marginOfError;
  };
  
  const getDifference = () => {
    return Math.abs(playerTime - gameInfo.targetTime);
  };

  if (gameState === 'setup') {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
        <Navbar />
        <div className="p-4">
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
                <Target className="w-10 h-10 text-white" />
              </div>
              
              <h1 className="text-4xl font-bold gaming-font text-glow mb-4">
                Stopwatch Challenge
              </h1>
              
              <p className="text-gray-400 mb-8">
                Test your timing skills! Stop the stopwatch at the exact target time.
              </p>

              <div className="grid grid-cols-3 gap-4 mb-8">
                <div className="gaming-card p-4">
                  <Coins className="w-8 h-8 text-gaming-yellow mx-auto mb-2" />
                  <div className="text-sm text-gray-400">Wallet</div>
                  <div className="text-2xl font-bold text-gaming-yellow">₹{user.walletBalance.toFixed(2)}</div>
                </div>
                <div className="gaming-card p-4">
                  <Trophy className="w-8 h-8 text-gaming-green mx-auto mb-2" />
                  <div className="text-sm text-gray-400">Free Attempts</div>
                  <div className="text-2xl font-bold text-gaming-green">{user.freeAttempts}</div>
                </div>
                <div className="gaming-card p-4">
                  <Target className="w-8 h-8 text-gaming-purple mx-auto mb-2" />
                  <div className="text-sm text-gray-400">Level</div>
                  <div className="text-lg font-bold text-gaming-purple">{user.level}</div>
                </div>
              </div>

              <div className="mb-8">
                <div className="gaming-card p-6 mb-6">
                  <h3 className="text-lg font-semibold gaming-font mb-4 text-center">Game Info</h3>
                  <div className="grid grid-cols-2 gap-4 text-center">
                    <div>
                      <div className="text-sm text-gray-400">Your Level</div>
                      <div className="text-xl font-bold text-gaming-purple">{user.level}</div>
                    </div>
                    <div>
                      <div className="text-sm text-gray-400">Margin of Error</div>
                      <div className="text-xl font-bold text-gaming-blue">±{user.marginOfError}s</div>
                    </div>
                  </div>
                  <div className="mt-4 text-center text-sm text-gray-400">
                    Target time will be randomly generated between 3.00-7.00 seconds
                  </div>
                </div>
                
                <label className="block text-sm font-semibold text-gray-300 mb-4">
                  Bet Amount (₹)
                </label>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                  {[10, 25, 50, 100].map((amount) => (
                    <button
                      key={amount}
                      onClick={() => setBetAmount(amount)}
                      className={`p-3 rounded-lg border-2 transition-all ${
                        betAmount === amount
                          ? 'border-gaming-yellow bg-gaming-yellow/20 text-gaming-yellow'
                          : 'border-white/20 bg-white/5 hover:border-gaming-yellow/50 text-white'
                      }`}
                    >
                      <Coins className="w-5 h-5 mx-auto mb-1" />
                      <div className="font-bold">₹{amount}</div>
                    </button>
                  ))}
                </div>
              </div>

              <div className="space-y-4">
                <button
                  onClick={() => {
                    setBetAmount(0);
                    startGame(true);
                  }}
                  className="w-full gaming-button px-8 py-3 text-lg font-bold gaming-font neon-glow"
                  disabled={user.freeAttempts <= 0}
                >
                  PLAY FREE ({user.freeAttempts} left)
                </button>
                
                <button
                  onClick={() => startGame(false)}
                  className="w-full gaming-button px-8 py-3 text-lg font-bold gaming-font neon-glow"
                  disabled={user.walletBalance < betAmount}
                >
                  PLAY FOR ₹{betAmount}
                </button>
                
                {user.walletBalance < betAmount && (
                  <button
                    onClick={() => router.push('/wallet')}
                    className="w-full px-4 py-3 bg-gaming-purple/20 hover:bg-gaming-purple/30 rounded-lg transition-colors text-gaming-purple border border-gaming-purple/50"
                  >
                    Add Money to Wallet
                  </button>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (gameState === 'ready' || gameState === 'running') {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
        <Navbar />
        <div className="p-4">
          <div className="max-w-2xl mx-auto">
            <div className="gaming-card p-4 mb-6">
              <div className="flex justify-between items-center">
                <div className="flex items-center space-x-4">
                  <div className="text-sm text-gray-400">
                    Level: {user.level}
                  </div>
                  <div className="flex items-center space-x-2 text-gaming-yellow">
                    <Coins className="w-4 h-4" />
                    <span>₹{betAmount} bet</span>
                  </div>
                </div>
                <div className="flex items-center space-x-2 text-gaming-blue">
                  <Target className="w-4 h-4" />
                  <span className="text-xl font-bold">{gameInfo.targetTime.toFixed(2)}s</span>
                </div>
              </div>
            </div>

            <div className="gaming-card p-6 mb-6 text-center">
              <h2 className="text-2xl font-bold gaming-font mb-4 text-gaming-purple">
                Target: {gameInfo.targetTime.toFixed(2)} seconds
              </h2>
              <p className="text-gray-400 mb-2">
                Margin of error: ±{gameInfo.marginOfError}s
              </p>
              <p className="text-gaming-green font-semibold">
                Rewards based on accuracy
              </p>
            </div>

            <div ref={stopwatchRef} className="gaming-card p-12 mb-6 text-center">
              <div className="text-8xl font-bold gaming-font text-glow mb-8">
                {stopwatchTime.toFixed(2)}s
              </div>
              
              <div className="w-32 h-32 mx-auto mb-8 relative">
                <div className="absolute inset-0 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full animate-pulse"></div>
                <div className="absolute inset-2 bg-gray-900 rounded-full flex items-center justify-center">
                  <Clock className="w-16 h-16 text-white" />
                </div>
              </div>
            </div>

            <div className="text-center">
              <button
                ref={buttonRef}
                onClick={handleStopwatch}
                className={`gaming-button px-12 py-4 text-xl font-bold gaming-font neon-glow ${
                  gameState === 'running' ? 'bg-red-600 hover:bg-red-700' : ''
                }`}
              >
                {gameState === 'ready' ? (
                  <>
                    <Play className="w-6 h-6 inline mr-2" />
                    START
                  </>
                ) : (
                  <>
                    <Square className="w-6 h-6 inline mr-2" />
                    STOP
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (gameState === 'finished') {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
        <Navbar />
        <div className="p-4 min-h-screen flex items-center justify-center">
          <div className="gaming-card p-8 text-center max-w-md w-full">
            <div className="w-20 h-20 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-6 animate-bounce">
              <Trophy className="w-10 h-10 text-white" />
            </div>
            
            <h2 className="text-3xl font-bold gaming-font text-glow mb-4">
              {isWin() ? 'Perfect Timing!' : 'Close Call!'}
            </h2>
            
            <div className="space-y-4 mb-8">
              <div className="flex justify-between">
                <span>Level:</span>
                <span className="font-bold">{user.level}</span>
              </div>
              <div className="flex justify-between">
                <span>Target Time:</span>
                <span className="font-bold text-gaming-blue">{gameInfo.targetTime.toFixed(2)}s</span>
              </div>
              <div className="flex justify-between">
                <span>Your Time:</span>
                <span className="font-bold text-gaming-purple">{playerTime.toFixed(2)}s</span>
              </div>
              <div className="flex justify-between">
                <span>Difference:</span>
                <span className={`font-bold ${isWin() ? 'text-gaming-green' : 'text-red-400'}`}>
                  {getDifference().toFixed(2)}s
                </span>
              </div>
              <div className="flex justify-between">
                <span>Amount Bet:</span>
                <span className="font-bold text-gaming-yellow">₹{betAmount}</span>
              </div>
            </div>

            <div className="space-y-4">
              <button
                onClick={() => setGameState('setup')}
                className="w-full gaming-button py-3 font-semibold"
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
      </div>
    );
  }

  return null;
}