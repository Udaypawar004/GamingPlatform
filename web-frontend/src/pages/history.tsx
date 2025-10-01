import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { gameAPI } from '../utils/api';
import toast from 'react-hot-toast';
import { ArrowLeft, Trophy, Target, Coins, Calendar, TrendingUp, Clock } from 'lucide-react';

interface GameHistory {
  id: string;
  date: string;
  level: number;
  targetTime: number;
  playerTime: number;
  difference: number;
  coinsBet: number;
  coinsWon: number;
  result: 'win' | 'loss';
}

export default function History() {
  const [history, setHistory] = useState<GameHistory[]>([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    totalGames: 0,
    totalWins: 0,
    totalCoinsWon: 0,
    averageAccuracy: 0
  });
  
  const router = useRouter();
  const headerRef = useRef<HTMLDivElement>(null);
  const statsRef = useRef<HTMLDivElement>(null);
  const listRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    loadGameHistory();
  }, []);

  useEffect(() => {
    if (!loading && headerRef.current && statsRef.current && listRef.current) {
      gsap.fromTo(headerRef.current,
        { opacity: 0, y: -30 },
        { opacity: 1, y: 0, duration: 0.6 }
      );

      gsap.fromTo(statsRef.current.children,
        { opacity: 0, scale: 0.8 },
        { opacity: 1, scale: 1, duration: 0.5, stagger: 0.1, delay: 0.3 }
      );

      gsap.fromTo(listRef.current.children,
        { opacity: 0, x: -30 },
        { opacity: 1, x: 0, duration: 0.4, stagger: 0.1, delay: 0.6 }
      );
    }
  }, [loading]);

  const loadGameHistory = async () => {
    setLoading(true);
    try {
      const response = await gameAPI.getHistory();
      const historyData = response.data || [];
      
      // Transform backend data to frontend format
      const transformedHistory: GameHistory[] = historyData.map((session: any) => ({
        id: session.id,
        date: session.playedAt,
        level: 1, // Default level since backend doesn't store level
        targetTime: session.targetTime,
        playerTime: session.actualTime,
        difference: session.timeDifference,
        coinsBet: session.betAmount,
        coinsWon: session.winnings,
        result: session.won ? 'win' : 'loss'
      }));
      
      // Calculate stats
      const totalGames = transformedHistory.length;
      const totalWins = transformedHistory.filter(game => game.result === 'win').length;
      const totalCoinsWon = transformedHistory.reduce((sum, game) => sum + game.coinsWon, 0);
      const averageDifference = totalGames > 0 
        ? transformedHistory.reduce((sum, game) => sum + game.difference, 0) / totalGames 
        : 0;
      
      setHistory(transformedHistory);
      setStats({
        totalGames,
        totalWins,
        totalCoinsWon,
        averageAccuracy: totalGames > 0 ? Math.round((1 - averageDifference) * 100) : 0
      });
    } catch (error) {
      // If API fails, show empty state
      setHistory([]);
      setStats({
        totalGames: 0,
        totalWins: 0,
        totalCoinsWon: 0,
        averageAccuracy: 0
      });
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

  const getResultColor = (result: string) => {
    return result === 'win' ? 'text-gaming-green' : 'text-red-400';
  };

  const getResultBorder = (result: string) => {
    return result === 'win' ? 'border-gaming-green/30' : 'border-red-400/30';
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 flex items-center justify-center">
        <div className="text-center">
          <div className="gaming-loader mx-auto mb-4"></div>
          <p className="text-gray-400">Loading game history...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
      <div className="max-w-4xl mx-auto">
        {/* Header */}
        <div ref={headerRef}>
          <button
            onClick={() => router.push('/dashboard')}
            className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
            <span>Back to Dashboard</span>
          </button>

          <div className="gaming-card p-8 mb-8 text-center">
            <div className="w-20 h-20 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-6">
              <Trophy className="w-10 h-10 text-white" />
            </div>
            
            <h1 className="text-4xl font-bold gaming-font text-glow mb-4">
              Game History
            </h1>
            
            <p className="text-gray-400">
              Track your gaming performance and earnings
            </p>
          </div>
        </div>

        {/* Stats */}
        <div ref={statsRef} className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
          <div className="gaming-card p-4 text-center">
            <Target className="w-6 h-6 text-gaming-blue mx-auto mb-2" />
            <div className="text-sm text-gray-400">Total Games</div>
            <div className="text-2xl font-bold text-gaming-blue">{stats.totalGames}</div>
          </div>
          
          <div className="gaming-card p-4 text-center">
            <Trophy className="w-6 h-6 text-gaming-green mx-auto mb-2" />
            <div className="text-sm text-gray-400">Wins</div>
            <div className="text-2xl font-bold text-gaming-green">{stats.totalWins}</div>
          </div>
          
          <div className="gaming-card p-4 text-center">
            <Coins className="w-6 h-6 text-gaming-yellow mx-auto mb-2" />
            <div className="text-sm text-gray-400">Coins Won</div>
            <div className="text-2xl font-bold text-gaming-yellow">{stats.totalCoinsWon}</div>
          </div>
          
          <div className="gaming-card p-4 text-center">
            <TrendingUp className="w-6 h-6 text-gaming-purple mx-auto mb-2" />
            <div className="text-sm text-gray-400">Precision</div>
            <div className="text-2xl font-bold text-gaming-purple">{stats.averageAccuracy}%</div>
          </div>
        </div>

        {/* History List */}
        <div ref={listRef} className="space-y-4">
          {history.length === 0 ? (
            <div className="gaming-card p-8 text-center">
              <Target className="w-16 h-16 text-gray-400 mx-auto mb-4" />
              <h3 className="text-xl font-semibold gaming-font mb-2">No Games Yet</h3>
              <p className="text-gray-400 mb-4">Start playing stopwatch challenge to see your history!</p>
              <button
                onClick={() => router.push('/game')}
                className="gaming-button px-6 py-2 font-semibold"
              >
                Play Your First Game
              </button>
            </div>
          ) : (
            history.map((game) => (
              <div
                key={game.id}
                className={`gaming-card p-6 border-l-4 ${getResultBorder(game.result)}`}
              >
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-4">
                    <div className={`w-12 h-12 rounded-full flex items-center justify-center ${
                      game.result === 'win' ? 'bg-gaming-green/20' : 'bg-red-400/20'
                    }`}>
                      <Trophy className={`w-6 h-6 ${getResultColor(game.result)}`} />
                    </div>
                    
                    <div>
                      <div className="flex items-center space-x-2 mb-1">
                        <span className={`font-bold text-lg ${getResultColor(game.result)}`}>
                          {game.result.toUpperCase()}
                        </span>
                        <span className="text-gray-400">•</span>
                        <span className="text-white font-semibold">
                          Level {game.level}
                        </span>
                        <span className="text-gray-400">•</span>
                        <span className="text-gaming-blue font-semibold">
                          ±{game.difference.toFixed(3)}s
                        </span>
                      </div>
                      <div className="flex items-center space-x-2 text-sm text-gray-400">
                        <Calendar className="w-4 h-4" />
                        <span>{formatDate(game.date)}</span>
                      </div>
                    </div>
                  </div>

                  <div className="text-right">
                    <div className="flex items-center space-x-2 mb-1 text-sm text-gray-400">
                      <span>Target: {game.targetTime.toFixed(2)}s</span>
                    </div>
                    <div className="flex items-center space-x-2 mb-1 text-sm text-gray-400">
                      <span>Your: {game.playerTime.toFixed(2)}s</span>
                    </div>
                    <div className="flex items-center space-x-2 mb-1">
                      <span className="text-sm text-gray-400">Bet:</span>
                      <span className="text-gaming-yellow font-semibold">
                        {game.coinsBet}
                      </span>
                    </div>
                    <div className="flex items-center space-x-2">
                      <span className="text-sm text-gray-400">Won:</span>
                      <span className={`font-bold text-lg ${
                        game.coinsWon > 0 ? 'text-gaming-green' : 'text-red-400'
                      }`}>
                        {game.coinsWon > 0 ? '+' : ''}{game.coinsWon}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}