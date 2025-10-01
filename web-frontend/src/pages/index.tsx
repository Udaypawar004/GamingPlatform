import { useEffect, useRef } from 'react';
import { useRouter } from 'next/router';
import Link from 'next/link';
import { gsap } from 'gsap';
import { Play, Trophy, Coins, Users, Zap, Target, Shield } from 'lucide-react';
import GameCard from '../components/GameCard';

export default function Home() {
  const router = useRouter();
  const heroRef = useRef<HTMLDivElement>(null);
  const featuresRef = useRef<HTMLDivElement>(null);
  const ctaRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    // Check if user is already logged in
    const token = localStorage.getItem('token');
    if (token) {
      router.push('/dashboard');
      return;
    }

    // Animate landing page
    if (heroRef.current && featuresRef.current && ctaRef.current) {
      gsap.fromTo(heroRef.current,
        { opacity: 0, y: 50 },
        { opacity: 1, y: 0, duration: 1, ease: 'power2.out' }
      );

      gsap.fromTo(featuresRef.current.children,
        { opacity: 0, y: 30 },
        { opacity: 1, y: 0, duration: 0.8, stagger: 0.2, delay: 0.5 }
      );

      gsap.fromTo(ctaRef.current,
        { opacity: 0, scale: 0.9 },
        { opacity: 1, scale: 1, duration: 0.6, delay: 1.2 }
      );
    }
  }, [router]);

  const features = [
    {
      icon: <Play className="w-12 h-12" />,
      title: "Free Attempts",
      description: "Start with 3 free attempts to test your timing skills"
    },
    {
      icon: <Trophy className="w-12 h-12" />,
      title: "Level-Based Rewards",
      description: "Progress through levels with increasing difficulty and rewards"
    },
    {
      icon: <Coins className="w-12 h-12" />,
      title: "Coin Rewards",
      description: "Earn coins based on your quiz performance"
    },
    {
      icon: <Users className="w-12 h-12" />,
      title: "Compete",
      description: "Challenge other players and climb the leaderboard"
    },
    {
      icon: <Zap className="w-12 h-12" />,
      title: "Watch Ads",
      description: "Earn free coins by watching advertisements"
    },
    {
      icon: <Shield className="w-12 h-12" />,
      title: "Secure Platform",
      description: "Your data and money are completely safe"
    }
  ];

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 relative overflow-hidden">
      {/* Animated Background */}
      <div className="absolute inset-0 overflow-hidden">
        {[...Array(100)].map((_, i) => (
          <div
            key={i}
            className="absolute w-1 h-1 bg-white rounded-full opacity-20 animate-float"
            style={{
              left: `${Math.random() * 100}%`,
              top: `${Math.random() * 100}%`,
              animationDelay: `${Math.random() * 5}s`,
              animationDuration: `${3 + Math.random() * 4}s`
            }}
          />
        ))}
      </div>

      {/* Hero Section */}
      <div ref={heroRef} className="relative z-10 flex items-center justify-center min-h-screen px-4">
        <div className="text-center max-w-4xl mx-auto">
          <div className="mb-8">
            <div className="w-24 h-24 mx-auto mb-6 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center animate-glow">
              <Target className="w-12 h-12 text-white" />
            </div>
          </div>
          
          <h1 className="text-6xl md:text-8xl font-bold gaming-font text-glow mb-6">
            GAMING
            <br />
            <span className="bg-gradient-to-r from-gaming-purple to-gaming-blue bg-clip-text text-transparent">
              PLATFORM
            </span>
          </h1>
          
          <p className="text-xl md:text-2xl mb-8 max-w-2xl mx-auto text-gray-300">
            Test your timing precision, earn coins, and compete with players worldwide in our stopwatch challenge game
          </p>
          
          <div className="flex flex-col sm:flex-row gap-4 justify-center mb-12">
            <Link href="/register">
              <button className="gaming-button px-8 py-4 text-lg font-bold gaming-font neon-glow">
                <Play className="w-6 h-6 inline mr-2" />
                START PLAYING
              </button>
            </Link>
            <Link href="/login">
              <button className="px-8 py-4 bg-white/10 hover:bg-white/20 text-white rounded-lg font-semibold transition-all border border-white/20 hover:border-gaming-purple">
                LOGIN
              </button>
            </Link>
          </div>

          {/* Game Rules */}
          <div className="gaming-card p-6 max-w-2xl mx-auto">
            <h3 className="text-xl font-bold gaming-font mb-4 text-gaming-purple">Game Levels</h3>
            <div className="grid grid-cols-2 md:grid-cols-3 gap-4 text-sm">
              <div className="text-center">
                <div className="text-xl font-bold text-gaming-yellow">Beginner</div>
                <div className="text-gray-400">±0.5s margin</div>
              </div>
              <div className="text-center">
                <div className="text-xl font-bold text-gaming-green">Medium</div>
                <div className="text-gray-400">±0.3s margin</div>
              </div>
              <div className="text-center">
                <div className="text-xl font-bold text-gaming-blue">Expert</div>
                <div className="text-gray-400">±0.1s margin</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="relative z-10 py-20 px-4">
        <div className="max-w-6xl mx-auto">
          <h2 className="text-4xl font-bold gaming-font text-center mb-16 text-glow">
            GAME FEATURES
          </h2>
          
          <div ref={featuresRef} className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
            {features.map((feature, index) => (
              <GameCard
                key={index}
                icon={feature.icon}
                title={feature.title}
                description={feature.description}
              />
            ))}
          </div>
        </div>
      </div>

      {/* CTA Section */}
      <div ref={ctaRef} className="relative z-10 py-20 px-4 text-center">
        <div className="max-w-4xl mx-auto">
          <h2 className="text-4xl font-bold gaming-font mb-8 text-glow">
            Ready to Start Gaming?
          </h2>
          <p className="text-xl text-gray-300 mb-8">
            Join thousands of players and start earning coins today!
          </p>
          <Link href="/register">
            <button className="gaming-button px-12 py-4 text-xl font-bold gaming-font neon-glow">
              <Trophy className="w-6 h-6 inline mr-2" />
              JOIN NOW
            </button>
          </Link>
        </div>
      </div>
    </div>
  );
}