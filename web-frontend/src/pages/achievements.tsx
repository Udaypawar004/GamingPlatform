import { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import { gsap } from 'gsap';
import { achievementAPI } from '../utils/api';
import toast from 'react-hot-toast';
import { ArrowLeft, Trophy, Target, CheckCircle, Circle, Coins } from 'lucide-react';

interface Achievement {
  id: string;
  name: string;
  description: string;
  icon: string;
  targetValue: number;
  rewardCoins: number;
  currentProgress: number;
  isCompleted: boolean;
  completedAt?: string;
}

export default function Achievements() {
  const [achievements, setAchievements] = useState<Achievement[]>([]);
  const [loading, setLoading] = useState(true);
  const [stats, setStats] = useState({
    completed: 0,
    total: 0,
    totalCoinsEarned: 0
  });
  
  const router = useRouter();
  const headerRef = useRef<HTMLDivElement>(null);
  const statsRef = useRef<HTMLDivElement>(null);
  const listRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    loadAchievements();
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

  const loadAchievements = async () => {
    try {
      const response = await achievementAPI.getAchievements();
      const data = response.data || [];
      
      setAchievements(data);
      
      const completed = data.filter((a: Achievement) => a.isCompleted).length;
      const totalCoinsEarned = data
        .filter((a: Achievement) => a.isCompleted)
        .reduce((sum: number, a: Achievement) => sum + a.rewardCoins, 0);
      
      setStats({
        completed,
        total: data.length,
        totalCoinsEarned
      });
    } catch (error) {
      // If API fails, show empty achievements
      setAchievements([]);
      setStats({
        completed: 0,
        total: 0,
        totalCoinsEarned: 0
      });
    } finally {
      setLoading(false);
    }
  };

  const getProgressPercentage = (achievement: Achievement) => {
    return Math.min((achievement.currentProgress / achievement.targetValue) * 100, 100);
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString();
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 flex items-center justify-center">
        <div className="text-center">
          <div className="gaming-loader mx-auto mb-4"></div>
          <p className="text-gray-400">Loading achievements...</p>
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
              Achievements
            </h1>
            
            <p className="text-gray-400">
              Track your gaming milestones and earn rewards
            </p>
          </div>
        </div>

        {/* Stats */}
        <div ref={statsRef} className="grid grid-cols-3 gap-4 mb-8">
          <div className="gaming-card p-6 text-center">
            <Trophy className="w-8 h-8 text-gaming-yellow mx-auto mb-2" />
            <div className="text-sm text-gray-400">Completed</div>
            <div className="text-2xl font-bold text-gaming-yellow">
              {stats.completed}/{stats.total}
            </div>
          </div>
          
          <div className="gaming-card p-6 text-center">
            <Target className="w-8 h-8 text-gaming-blue mx-auto mb-2" />
            <div className="text-sm text-gray-400">Progress</div>
            <div className="text-2xl font-bold text-gaming-blue">
              {Math.round((stats.completed / stats.total) * 100)}%
            </div>
          </div>
          
          <div className="gaming-card p-6 text-center">
            <Coins className="w-8 h-8 text-gaming-green mx-auto mb-2" />
            <div className="text-sm text-gray-400">Coins Earned</div>
            <div className="text-2xl font-bold text-gaming-green">{stats.totalCoinsEarned}</div>
          </div>
        </div>

        {/* Achievements List */}
        <div ref={listRef} className="space-y-4">
          {achievements.map((achievement) => (
            <div
              key={achievement.id}
              className={`gaming-card p-6 border-l-4 ${
                achievement.isCompleted 
                  ? 'border-gaming-green bg-gaming-green/5' 
                  : 'border-gray-600'
              }`}
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center space-x-4">
                  <div className={`w-16 h-16 rounded-full flex items-center justify-center text-2xl ${
                    achievement.isCompleted 
                      ? 'bg-gaming-green/20' 
                      : 'bg-white/10'
                  }`}>
                    {achievement.icon}
                  </div>
                  
                  <div className="flex-1">
                    <div className="flex items-center space-x-2 mb-1">
                      <h3 className="text-xl font-bold gaming-font text-white">
                        {achievement.name}
                      </h3>
                      {achievement.isCompleted ? (
                        <CheckCircle className="w-5 h-5 text-gaming-green" />
                      ) : (
                        <Circle className="w-5 h-5 text-gray-400" />
                      )}
                    </div>
                    
                    <p className="text-gray-400 mb-2">{achievement.description}</p>
                    
                    {achievement.isCompleted ? (
                      <div className="flex items-center space-x-2 text-sm">
                        <span className="text-gaming-green font-semibold">
                          Completed on {formatDate(achievement.completedAt!)}
                        </span>
                        <span className="text-gaming-yellow">
                          +{achievement.rewardCoins} coins
                        </span>
                      </div>
                    ) : (
                      <div className="space-y-2">
                        <div className="flex items-center justify-between text-sm">
                          <span className="text-gray-400">
                            Progress: {achievement.currentProgress}/{achievement.targetValue}
                          </span>
                          <span className="text-gaming-purple font-semibold">
                            {Math.round(getProgressPercentage(achievement))}%
                          </span>
                        </div>
                        
                        <div className="w-full bg-gray-700 rounded-full h-2">
                          <div
                            className="bg-gradient-to-r from-gaming-purple to-gaming-blue h-2 rounded-full transition-all duration-300"
                            style={{ width: `${getProgressPercentage(achievement)}%` }}
                          ></div>
                        </div>
                        
                        <div className="text-sm text-gaming-yellow">
                          Reward: {achievement.rewardCoins} coins
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Motivational Message */}
        <div className="gaming-card p-6 mt-8 text-center">
          <h3 className="text-lg font-semibold gaming-font mb-2">Keep Playing!</h3>
          <p className="text-gray-400">
            Complete more games and improve your skills to unlock new achievements and earn more coins.
          </p>
        </div>
      </div>
    </div>
  );
}