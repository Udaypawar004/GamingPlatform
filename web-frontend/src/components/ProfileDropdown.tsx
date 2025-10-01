import React, { useState, useRef, useEffect } from 'react';
import { useRouter } from 'next/router';
import { 
  User, 
  Settings, 
  HelpCircle, 
  Info, 
  LogOut, 
  ChevronDown,
  Edit3,
  Shield,
  FileText
} from 'lucide-react';

interface User {
  name: string;
  email: string;
  level: string;
}

interface ProfileDropdownProps {
  user: User;
  onLogout: () => void;
}

const ProfileDropdown: React.FC<ProfileDropdownProps> = ({ user, onLogout }) => {
  const [isOpen, setIsOpen] = useState(false);
  const dropdownRef = useRef<HTMLDivElement>(null);
  const router = useRouter();

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const menuItems = [
    {
      icon: <Edit3 className="w-4 h-4" />,
      label: 'Edit Profile',
      action: () => router.push('/profile'),
      color: 'text-gaming-blue'
    },
    {
      icon: <Settings className="w-4 h-4" />,
      label: 'Settings',
      action: () => router.push('/settings'),
      color: 'text-gaming-purple'
    },
    {
      icon: <HelpCircle className="w-4 h-4" />,
      label: 'Help Center',
      action: () => router.push('/help'),
      color: 'text-gaming-green'
    },
    {
      icon: <Shield className="w-4 h-4" />,
      label: 'Privacy Policy',
      action: () => router.push('/privacy'),
      color: 'text-gaming-yellow'
    },
    {
      icon: <FileText className="w-4 h-4" />,
      label: 'Terms of Service',
      action: () => router.push('/terms'),
      color: 'text-gray-400'
    },
    {
      icon: <Info className="w-4 h-4" />,
      label: 'About Us',
      action: () => router.push('/about'),
      color: 'text-blue-400'
    }
  ];

  return (
    <div className="relative" ref={dropdownRef}>
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="flex items-center space-x-3 p-2 rounded-lg bg-white/10 hover:bg-white/20 transition-colors"
      >
        <div className="w-8 h-8 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center">
          <User className="w-4 h-4 text-white" />
        </div>
        <div className="hidden md:block text-left">
          <div className="text-sm font-medium text-white">{user.name}</div>
          <div className="text-xs text-gray-400">{user.level}</div>
        </div>
        <ChevronDown className={`w-4 h-4 text-gray-400 transition-transform ${isOpen ? 'rotate-180' : ''}`} />
      </button>

      {isOpen && (
        <div className="absolute right-0 mt-2 w-64 gaming-card border border-white/20 shadow-xl z-50">
          {/* User Info */}
          <div className="p-4 border-b border-white/10">
            <div className="flex items-center space-x-3">
              <div className="w-12 h-12 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center">
                <User className="w-6 h-6 text-white" />
              </div>
              <div>
                <div className="font-semibold text-white">{user.name}</div>
                <div className="text-sm text-gray-400">{user.email}</div>
                <div className="text-xs text-gaming-purple font-medium">{user.level} Level</div>
              </div>
            </div>
          </div>

          {/* Menu Items */}
          <div className="py-2">
            {menuItems.map((item, index) => (
              <button
                key={index}
                onClick={() => {
                  item.action();
                  setIsOpen(false);
                }}
                className="w-full flex items-center space-x-3 px-4 py-3 hover:bg-white/10 transition-colors text-left"
              >
                <span className={item.color}>{item.icon}</span>
                <span className="text-white">{item.label}</span>
              </button>
            ))}
          </div>

          {/* Logout */}
          <div className="border-t border-white/10 p-2">
            <button
              onClick={() => {
                onLogout();
                setIsOpen(false);
              }}
              className="w-full flex items-center space-x-3 px-4 py-3 hover:bg-red-500/20 transition-colors text-left rounded-lg"
            >
              <LogOut className="w-4 h-4 text-red-400" />
              <span className="text-red-400">Logout</span>
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProfileDropdown;