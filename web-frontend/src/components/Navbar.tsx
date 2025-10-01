import React, { useState, useEffect } from 'react';
import { useRouter } from 'next/router';
import { userAPI } from '../utils/api';
import ProfileDropdown from './ProfileDropdown';
import { Gamepad2, Home, Trophy, History, Users } from 'lucide-react';

interface User {
  name: string;
  email: string;
  level: string;
  balance: number;
}

const Navbar: React.FC = () => {
  const [user, setUser] = useState<User | null>(null);
  const router = useRouter();

  useEffect(() => {
    loadUserProfile();
  }, []);

  const loadUserProfile = async () => {
    try {
      const response = await userAPI.getProfile();
      setUser(response.data);
    } catch (error) {
      console.error('Failed to load profile');
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    router.push('/login');
  };

  const navItems = [
    { icon: <Home className="w-5 h-5" />, label: 'Dashboard', path: '/dashboard' },
    { icon: <Gamepad2 className="w-5 h-5" />, label: 'Play', path: '/game' },
    { icon: <Users className="w-5 h-5" />, label: 'Multiplayer', path: '/multiplayer' },
    { icon: <Trophy className="w-5 h-5" />, label: 'Leaderboard', path: '/leaderboard' },
    { icon: <History className="w-5 h-5" />, label: 'History', path: '/history' }
  ];

  if (!user) return null;

  return (
    <nav className="gaming-card border-b border-white/10 sticky top-0 z-40 backdrop-blur-xl">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <div className="flex items-center space-x-4">
            <div className="w-10 h-10 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-lg flex items-center justify-center">
              <Gamepad2 className="w-6 h-6 text-white" />
            </div>
            <span className="text-xl font-bold gaming-font text-glow">Gaming Platform</span>
          </div>

          {/* Navigation Items */}
          <div className="hidden md:flex items-center space-x-6">
            {navItems.map((item) => (
              <button
                key={item.path}
                onClick={() => router.push(item.path)}
                className={`flex items-center space-x-2 px-3 py-2 rounded-lg transition-colors ${
                  router.pathname === item.path
                    ? 'bg-gaming-purple/20 text-gaming-purple'
                    : 'text-gray-300 hover:text-white hover:bg-white/10'
                }`}
              >
                {item.icon}
                <span className="text-sm font-medium">{item.label}</span>
              </button>
            ))}
          </div>

          {/* Profile Dropdown */}
          <ProfileDropdown user={user} onLogout={handleLogout} />
        </div>
      </div>
    </nav>
  );
};

export default Navbar;