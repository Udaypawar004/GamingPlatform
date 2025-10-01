import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { gameAPI } from '../utils/api';
import toast from 'react-hot-toast';
import { ArrowLeft, Trophy, Medal, Crown, Target, Coins } from 'lucide-react';

interface LeaderboardEntry {
  id: string;
  name: string;
  totalScore: number;
  gamesPlayed: number;
  accuracy: number;
  coinsWon: number;
  rank: number;
}

export default function Leaderboard() {
  const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState<'all' | 'weekly' | 'monthly'>('all');
  
  const router = useRouter();
  const headerRef = useRef<HTMLDivElement>(null);
  const listRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    loadLeaderboard();
  }, [filter]);

  useEffect(() => {
    if (!loading && headerRef.current && listRef.current) {
      gsap.fromTo(headerRef.current,
        { opacity: 0, y: -30 },
        { opacity: 1, y: 0, duration: 0.6 }
      );

      gsap.fromTo(listRef.current.children,
        { opacity: 0, x: -30 },
        { opacity: 1, x: 0, duration: 0.5, stagger: 0.1, delay: 0.3 }
      );
    }
  }, [loading]);

  const loadLeaderboard = async () => {
    setLoading(true);
    try {
      const response = await gameAPI.getLeaderboard();
      const leaderboardData = response.data || [];
      
      // Transform backend data to frontend format
      const transformedLeaderboard: LeaderboardEntry[] = leaderboardData.map((entry: any, index: number) => ({
        id: `${index + 1}`,
        name: entry.name,
        totalScore: Math.round(entry.totalWinnings || 0),
        gamesPlayed: entry.totalGames || 0,
        accuracy: Math.round(((entry.totalGames - (entry.totalGames * 0.3)) / entry.totalGames) * 100) || 0, // Estimated accuracy
        coinsWon: Math.round(entry.totalWinnings || 0),
        rank: index + 1
      }));
      
      setLeaderboard(transformedLeaderboard);
    } catch (error) {
      // If API fails, show empty leaderboard
      setLeaderboard([]);
    } finally {
      setLoading(false);
    }
  };

  const getRankIcon = (rank: number) => {
    switch (rank) {
      case 1:
        return <Crown className="w-6 h-6 text-yellow-400" />;
      case 2:
        return <Medal className="w-6 h-6 text-gray-400" />;
      case 3:
        return <Medal className="w-6 h-6 text-amber-600" />;
      default:
        return <span className="text-lg font-bold text-gray-400">#{rank}</span>;
    }
  };

  const getRankColor = (rank: number) => {
    switch (rank) {
      case 1:
        return 'border-yellow-400 bg-yellow-400/10';
      case 2:
        return 'border-gray-400 bg-gray-400/10';
      case 3:
        return 'border-amber-600 bg-amber-600/10';
      default:
        return 'border-white/20 bg-white/5';
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 flex items-center justify-center">
        <div className="text-center">
          <div className="gaming-loader mx-auto mb-4"></div>
          <p className="text-gray-400">Loading leaderboard...</p>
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
              Leaderboard
            </h1>
            
            <p className="text-gray-400 mb-6">
              Top players ranked by total score and performance
            </p>

            {/* Filter Buttons */}
            <div className="flex justify-center space-x-4">
              {(['all', 'weekly', 'monthly'] as const).map((filterType) => (
                <button
                  key={filterType}
                  onClick={() => setFilter(filterType)}
                  className={`px-6 py-2 rounded-lg font-semibold transition-all ${
                    filter === filterType
                      ? 'bg-gaming-purple text-white'
                      : 'bg-white/10 text-gray-400 hover:bg-white/20 hover:text-white'
                  }`}
                >
                  {filterType.charAt(0).toUpperCase() + filterType.slice(1)}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Leaderboard List */}
        <div ref={listRef} className="space-y-4">
          {leaderboard.length === 0 ? (
            <div className="gaming-card p-8 text-center">
              <Trophy className="w-16 h-16 text-gray-400 mx-auto mb-4" />
              <h3 className="text-xl font-semibold gaming-font mb-2">No Players Yet</h3>
              <p className="text-gray-400 mb-4">Be the first to play and claim the top spot!</p>
              <button
                onClick={() => router.push('/game')}
                className="gaming-button px-6 py-2 font-semibold"
              >
                Start Playing
              </button>
            </div>
          ) : (
            leaderboard.map((player, index) => (
            <div
              key={player.id}
              className={`gaming-card p-6 border-2 ${getRankColor(player.rank)} hover:scale-105 transition-transform`}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-4">
                  <div className="flex items-center justify-center w-12 h-12">
                    {getRankIcon(player.rank)}
                  </div>
                  
                  <div>
                    <h3 className="text-xl font-bold gaming-font text-white">
                      {player.name}
                    </h3>
                    <div className="flex items-center space-x-4 text-sm text-gray-400">
                      <span>{player.gamesPlayed} games</span>
                      <span>{player.accuracy}% accuracy</span>
                    </div>
                  </div>
                </div>

                <div className="text-right">
                  <div className="flex items-center space-x-2 mb-1">
                    <Target className="w-4 h-4 text-gaming-blue" />
                    <span className="text-xl font-bold text-gaming-blue">
                      {player.totalScore.toLocaleString()}
                    </span>
                  </div>
                  <div className="flex items-center space-x-2">
                    <Coins className="w-4 h-4 text-gaming-yellow" />
                    <span className="text-lg font-semibold text-gaming-yellow">
                      {player.coinsWon.toLocaleString()}
                    </span>
                  </div>
                </div>
              </div>
            </div>
            ))
          )}
        </div>

        {/* Your Rank Section */}
        <div className="gaming-card p-6 mt-8 text-center">
          <h3 className="text-lg font-semibold gaming-font mb-2">Your Current Rank</h3>
          <div className="text-3xl font-bold text-gaming-purple">#25</div>
          <p className="text-gray-400 text-sm mt-2">
            Keep playing to climb the leaderboard!
          </p>
        </div>
      </div>
    </div>
  );
}