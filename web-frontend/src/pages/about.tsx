import React from 'react';
import { useRouter } from 'next/router';
import { ArrowLeft, Target, Users, Trophy, Zap } from 'lucide-react';

const AboutPage: React.FC = () => {
  const router = useRouter();

  const features = [
    {
      icon: <Target className="w-8 h-8 text-gaming-purple" />,
      title: "Precision Gaming",
      description: "Test your timing skills with millisecond precision in our stopwatch challenge."
    },
    {
      icon: <Users className="w-8 h-8 text-gaming-blue" />,
      title: "Multiplayer Fun",
      description: "Challenge friends in real-time or pass-and-play multiplayer modes."
    },
    {
      icon: <Trophy className="w-8 h-8 text-gaming-yellow" />,
      title: "Competitive Leaderboards",
      description: "Climb the ranks and compete with players worldwide for the top spot."
    },
    {
      icon: <Zap className="w-8 h-8 text-gaming-green" />,
      title: "Instant Rewards",
      description: "Earn coins instantly based on your timing accuracy and skill level."
    }
  ];

  const team = [
    { name: "Alex Johnson", role: "Game Designer", avatar: "AJ" },
    { name: "Sarah Chen", role: "Frontend Developer", avatar: "SC" },
    { name: "Mike Rodriguez", role: "Backend Developer", avatar: "MR" },
    { name: "Emma Wilson", role: "UI/UX Designer", avatar: "EW" }
  ];

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-purple-900 to-blue-900 p-4">
      <div className="max-w-4xl mx-auto">
        <button
          onClick={() => router.back()}
          className="flex items-center space-x-2 text-gray-400 hover:text-white mb-8 transition-colors"
        >
          <ArrowLeft className="w-5 h-5" />
          <span>Back</span>
        </button>

        <div className="gaming-card p-8">
          <div className="text-center mb-12">
            <h1 className="text-4xl font-bold gaming-font text-glow mb-4">About Gaming Platform</h1>
            <p className="text-xl text-gray-300 max-w-2xl mx-auto">
              The ultimate precision timing game that challenges your reflexes and rewards your accuracy.
            </p>
          </div>

          {/* Mission */}
          <div className="gaming-card p-6 mb-8">
            <h2 className="text-2xl font-bold gaming-font mb-4 text-gaming-purple">Our Mission</h2>
            <p className="text-gray-300 leading-relaxed">
              We believe that gaming should be both fun and rewarding. Our platform combines the thrill of 
              precision timing with competitive multiplayer action, creating an engaging experience that 
              tests your skills while connecting you with friends and players worldwide.
            </p>
          </div>

          {/* Features */}
          <div className="mb-12">
            <h2 className="text-2xl font-bold gaming-font mb-8 text-center text-gaming-blue">What Makes Us Special</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {features.map((feature, index) => (
                <div key={index} className="gaming-card p-6 hover:bg-white/10 transition-colors">
                  <div className="flex items-start space-x-4">
                    <div className="flex-shrink-0">{feature.icon}</div>
                    <div>
                      <h3 className="text-lg font-semibold mb-2">{feature.title}</h3>
                      <p className="text-gray-400">{feature.description}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Team */}
          <div className="mb-8">
            <h2 className="text-2xl font-bold gaming-font mb-8 text-center text-gaming-yellow">Meet Our Team</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              {team.map((member, index) => (
                <div key={index} className="gaming-card p-6 text-center">
                  <div className="w-16 h-16 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full flex items-center justify-center mx-auto mb-4">
                    <span className="text-xl font-bold text-white">{member.avatar}</span>
                  </div>
                  <h3 className="font-semibold mb-1">{member.name}</h3>
                  <p className="text-sm text-gray-400">{member.role}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Stats */}
          <div className="gaming-card p-6 mb-8">
            <h2 className="text-2xl font-bold gaming-font mb-6 text-center text-gaming-green">Platform Stats</h2>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 text-center">
              <div>
                <div className="text-3xl font-bold text-gaming-purple mb-2">10K+</div>
                <div className="text-gray-400">Active Players</div>
              </div>
              <div>
                <div className="text-3xl font-bold text-gaming-blue mb-2">1M+</div>
                <div className="text-gray-400">Games Played</div>
              </div>
              <div>
                <div className="text-3xl font-bold text-gaming-yellow mb-2">50K+</div>
                <div className="text-gray-400">Coins Earned</div>
              </div>
            </div>
          </div>

          {/* Contact */}
          <div className="text-center">
            <h2 className="text-2xl font-bold gaming-font mb-4 text-gaming-blue">Get In Touch</h2>
            <p className="text-gray-400 mb-6">
              Have questions or feedback? We'd love to hear from you!
            </p>
            <div className="space-x-4">
              <button className="gaming-button px-6 py-3 font-semibold">
                Contact Us
              </button>
              <button className="px-6 py-3 bg-white/10 hover:bg-white/20 rounded-lg transition-colors">
                Join Discord
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AboutPage;