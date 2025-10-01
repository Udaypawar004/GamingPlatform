import React, { useState } from 'react';
import { useRouter } from 'next/router';
import { ArrowLeft, Bell, Volume2, Eye, Shield } from 'lucide-react';

const SettingsPage: React.FC = () => {
  const router = useRouter();
  const [settings, setSettings] = useState({
    notifications: true,
    soundEffects: true,
    darkMode: true,
    privacy: 'friends'
  });

  const handleToggle = (key: string) => {
    setSettings(prev => ({ ...prev, [key]: !prev[key] }));
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
      <div className="max-w-2xl mx-auto">
        <button
          onClick={() => router.back()}
          className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back</span>
        </button>

        <div className="gaming-card p-8">
          <h1 className="text-3xl font-bold gaming-font text-glow mb-8">Settings</h1>

          <div className="space-y-6">
            <div className="gaming-card p-6">
              <h2 className="text-xl font-semibold gaming-font mb-4 text-gaming-purple">Preferences</h2>
              
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-3">
                    <Bell className="w-5 h-5 text-gaming-blue" />
                    <span>Push Notifications</span>
                  </div>
                  <button
                    onClick={() => handleToggle('notifications')}
                    className={`w-12 h-6 rounded-full transition-colors ${
                      settings.notifications ? 'bg-gaming-green' : 'bg-gray-600'
                    }`}
                  >
                    <div className={`w-5 h-5 bg-white rounded-full transition-transform ${
                      settings.notifications ? 'translate-x-6' : 'translate-x-1'
                    }`} />
                  </button>
                </div>

                <div className="flex items-center justify-between">
                  <div className="flex items-center space-x-3">
                    <Volume2 className="w-5 h-5 text-gaming-yellow" />
                    <span>Sound Effects</span>
                  </div>
                  <button
                    onClick={() => handleToggle('soundEffects')}
                    className={`w-12 h-6 rounded-full transition-colors ${
                      settings.soundEffects ? 'bg-gaming-green' : 'bg-gray-600'
                    }`}
                  >
                    <div className={`w-5 h-5 bg-white rounded-full transition-transform ${
                      settings.soundEffects ? 'translate-x-6' : 'translate-x-1'
                    }`} />
                  </button>
                </div>
              </div>
            </div>

            <div className="gaming-card p-6">
              <h2 className="text-xl font-semibold gaming-font mb-4 text-gaming-blue">Privacy</h2>
              
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-300 mb-2">Profile Visibility</label>
                  <select
                    value={settings.privacy}
                    onChange={(e) => setSettings(prev => ({ ...prev, privacy: e.target.value }))}
                    className="w-full p-3 bg-white/10 border border-white/20 rounded-lg text-white"
                  >
                    <option value="public">Public</option>
                    <option value="friends">Friends Only</option>
                    <option value="private">Private</option>
                  </select>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default SettingsPage;