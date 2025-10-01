import React, { useState } from 'react';
import { useRouter } from 'next/router';
import { ArrowLeft, Search, ChevronDown, ChevronRight } from 'lucide-react';

const HelpPage: React.FC = () => {
  const router = useRouter();
  const [searchQuery, setSearchQuery] = useState('');
  const [expandedFaq, setExpandedFaq] = useState<number | null>(null);

  const faqs = [
    {
      question: "How do I play the timer game?",
      answer: "Start the timer and try to stop it as close as possible to the target time. The closer you get, the more coins you win!"
    },
    {
      question: "How does the multiplayer mode work?",
      answer: "Create or join a room with friends. In offline mode, players take turns. In online mode, everyone plays simultaneously."
    },
    {
      question: "What are free attempts?",
      answer: "You get 3 free attempts daily to play without betting coins. Use them to practice or when you're low on coins."
    },
    {
      question: "How do I earn more coins?",
      answer: "Win games by accurate timing, watch ads for free coins, or participate in daily challenges and achievements."
    },
    {
      question: "What do the different levels mean?",
      answer: "Levels (Beginner to Elite) determine your margin of error. Higher levels have smaller margins but better rewards."
    },
    {
      question: "How do I invite friends to multiplayer?",
      answer: "Create a room and share the room code or direct link with your friends. They can join instantly."
    }
  ];

  const filteredFaqs = faqs.filter(faq =>
    faq.question.toLowerCase().includes(searchQuery.toLowerCase()) ||
    faq.answer.toLowerCase().includes(searchQuery.toLowerCase())
  );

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
          <h1 className="text-3xl font-bold gaming-font text-glow mb-8">Help Center</h1>

          {/* Search */}
          <div className="relative mb-8">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
            <input
              type="text"
              placeholder="Search for help..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full pl-10 pr-4 py-3 bg-white/10 border border-white/20 rounded-lg text-white placeholder-gray-400 focus:border-gaming-blue focus:outline-none"
            />
          </div>

          {/* Quick Links */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
            <div className="gaming-card p-4 text-center hover:bg-white/10 transition-colors cursor-pointer">
              <h3 className="font-semibold text-gaming-purple mb-2">Game Rules</h3>
              <p className="text-sm text-gray-400">Learn how to play and win</p>
            </div>
            <div className="gaming-card p-4 text-center hover:bg-white/10 transition-colors cursor-pointer">
              <h3 className="font-semibold text-gaming-blue mb-2">Multiplayer Guide</h3>
              <p className="text-sm text-gray-400">Play with friends online</p>
            </div>
            <div className="gaming-card p-4 text-center hover:bg-white/10 transition-colors cursor-pointer">
              <h3 className="font-semibold text-gaming-green mb-2">Troubleshooting</h3>
              <p className="text-sm text-gray-400">Fix common issues</p>
            </div>
          </div>

          {/* FAQs */}
          <div>
            <h2 className="text-2xl font-bold gaming-font mb-6 text-gaming-yellow">Frequently Asked Questions</h2>
            <div className="space-y-4">
              {filteredFaqs.map((faq, index) => (
                <div key={index} className="gaming-card">
                  <button
                    onClick={() => setExpandedFaq(expandedFaq === index ? null : index)}
                    className="w-full p-4 text-left flex items-center justify-between hover:bg-white/5 transition-colors"
                  >
                    <span className="font-medium">{faq.question}</span>
                    {expandedFaq === index ? (
                      <ChevronDown className="w-5 h-5 text-gaming-purple" />
                    ) : (
                      <ChevronRight className="w-5 h-5 text-gray-400" />
                    )}
                  </button>
                  {expandedFaq === index && (
                    <div className="px-4 pb-4 text-gray-300 border-t border-white/10 pt-4">
                      {faq.answer}
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>

          {/* Contact Support */}
          <div className="mt-8 gaming-card p-6 text-center">
            <h3 className="text-xl font-semibold gaming-font mb-4 text-gaming-blue">Still need help?</h3>
            <p className="text-gray-400 mb-4">Contact our support team for personalized assistance</p>
            <button className="gaming-button px-6 py-3 font-semibold">
              Contact Support
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};

export default HelpPage;