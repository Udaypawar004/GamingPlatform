import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { userAPI } from '../utils/api';
import toast from 'react-hot-toast';
import Navbar from '../components/Navbar';
import { 
  Play, 
  Trophy, 
  Coins, 
  History, 
  User, 
  LogOut,
  Gamepad2,
  Zap,
  Target,
  Video,
  Users
} from 'lucide-react';
import GameCard from '../components/GameCard';
import AdModal from '../components/AdModal';

interface User {
  id: string;
  name: string;
  email: string;
  balance: number;
  freeAttempts: number;
  totalGames: number;
  level: string;
}

export default function Dashboard() {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const [showAdModal, setShowAdModal] = useState(false);
  const router = useRouter();
  
  const headerRef = useRef<HTMLDivElement>(null);
  const statsRef = useRef<HTMLDivElement>(null);
  const cardsRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    loadUserProfile();
  }, []);

  useEffect(() => {
    if (user && headerRef.current && statsRef.current && cardsRef.current) {
      // Animate dashboard elements
      gsap.fromTo(headerRef.current,
        { opacity: 0, y: -50 },
        { opacity: 1, y: 0, duration: 0.8, ease: 'power2.out' }
      );

      gsap.fromTo(statsRef.current.children,
        { opacity: 0, scale: 0.8 },
        { opacity: 1, scale: 1, duration: 0.6, stagger: 0.1, delay: 0.3 }
      );

      gsap.fromTo(cardsRef.current.children,
        { opacity: 0, y: 50 },
        { opacity: 1, y: 0, duration: 0.6, stagger: 0.1, delay: 0.6 }
      );
    }
  }, [user]);

  const loadUserProfile = async () => {
    try {
      const response = await userAPI.getProfile();
      setUser(response.data);
    } catch (error) {
      toast.error('Failed to load profile');
      router.push('/login');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    router.push('/login');
  };

  const handlePlayGame = () => {
    router.push('/game');
  };

  const handleWatchAd = () => {
    setShowAdModal(true);
  };

  const handleAdComplete = async (reward: number) => {
    try {
      const response = await userAPI.getProfile();
      setUser(response.data);
      toast.success(`+${reward} coins earned!`);
    } catch (error) {
      if (user) {
        setUser({ ...user, balance: user.balance + reward });
        toast.success(`+${reward} coins earned!`);
      }
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="gaming-loader"></div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900">
      <Navbar />
      <div className="p-4">
        {/* Welcome Section */}
        <div ref={headerRef} className="gaming-card p-6 mb-8">
          <div className="text-center">
            <h1 className="text-3xl font-bold gaming-font text-glow mb-2">
              Welcome back, {user?.name}!
            </h1>
            <p className="text-gray-400">Ready for your next gaming challenge?</p>
          </div>
        </div>

      {/* Stats */}
      <div ref={statsRef} className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="gaming-card p-6 text-center">
          <Coins className="w-8 h-8 text-gaming-yellow mx-auto mb-2" />
          <h3 className="text-lg font-semibold gaming-font">Coins</h3>
          <p className="text-3xl font-bold text-gaming-yellow">{user?.balance || 0}</p>
        </div>
        
        <div className="gaming-card p-6 text-center">
          <Zap className="w-8 h-8 text-gaming-green mx-auto mb-2" />
          <h3 className="text-lg font-semibold gaming-font">Free Attempts</h3>
          <p className="text-3xl font-bold text-gaming-green">{user?.freeAttempts || 0}</p>
        </div>
        
        <div className="gaming-card p-6 text-center">
          <Trophy className="w-8 h-8 text-gaming-purple mx-auto mb-2" />
          <h3 className="text-lg font-semibold gaming-font">Level</h3>
          <p className="text-2xl font-bold text-gaming-purple">{user?.level || 'BEGINNER'}</p>
        </div>
      </div>

      {/* Action Cards */}
      <div ref={cardsRef} className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <GameCard
          title="Stopwatch Challenge"
          description="Test your timing precision and win coins"
          icon={<Gamepad2 className="w-12 h-12" />}
          onClick={handlePlayGame}
        />
        
        <GameCard
          title="Watch Ad"
          description="Earn free coins by watching ads"
          icon={<Video className="w-12 h-12" />}
          onClick={handleWatchAd}
        />
        
        <GameCard
          title="Game History"
          description="View your past games and results"
          icon={<History className="w-12 h-12" />}
          onClick={() => router.push('/history')}
        />
        
        <GameCard
          title="Leaderboard"
          description="See top players and rankings"
          icon={<Trophy className="w-12 h-12" />}
          onClick={() => router.push('/leaderboard')}
        />
        
        <GameCard
          title="Achievements"
          description="Track your gaming milestones"
          icon={<Target className="w-12 h-12" />}
          onClick={() => router.push('/achievements')}
        />
        
        <GameCard
          title="Multiplayer"
          description="Play with friends in real-time"
          icon={<Users className="w-12 h-12" />}
          onClick={() => router.push('/multiplayer')}
        />
      </div>

      {/* Quick Play Section */}
      <div className="mt-12 text-center">
        <button
          onClick={handlePlayGame}
          className="gaming-button px-12 py-4 text-xl font-bold gaming-font neon-glow"
        >
          <Play className="w-6 h-6 inline mr-2" />
          START PLAYING NOW
        </button>
      </div>

        <AdModal
          isOpen={showAdModal}
          onClose={() => setShowAdModal(false)}
          onComplete={handleAdComplete}
        />
      </div>
    </div>
  );
}