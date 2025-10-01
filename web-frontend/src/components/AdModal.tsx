import { useState, useEffect, useRef } from 'react';
import { gsap } from 'gsap';
import toast from 'react-hot-toast';
import { X, Play, Coins } from 'lucide-react';

interface AdModalProps {
  isOpen: boolean;
  onClose: () => void;
  onComplete: (reward: number) => void;
}

export default function AdModal({ isOpen, onClose, onComplete }: AdModalProps) {
  const [adState, setAdState] = useState<'loading' | 'playing' | 'completed'>('loading');
  const [countdown, setCountdown] = useState(30);
  const [reward] = useState(50); // Mock reward
  
  const modalRef = useRef<HTMLDivElement>(null);
  const adRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (isOpen && modalRef.current) {
      gsap.fromTo(modalRef.current,
        { opacity: 0, scale: 0.9 },
        { opacity: 1, scale: 1, duration: 0.3 }
      );
      
      // Simulate ad loading
      setTimeout(() => {
        setAdState('playing');
        startCountdown();
      }, 2000);
    }
  }, [isOpen]);

  const startCountdown = () => {
    const timer = setInterval(() => {
      setCountdown(prev => {
        if (prev <= 1) {
          clearInterval(timer);
          setAdState('completed');
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
  };

  const handleComplete = async () => {
    try {
      const response = await fetch('/api/ads/reward', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('token')}`,
          'Content-Type': 'application/json'
        }
      });
      
      if (response.ok) {
        const result = await response.json();
        onComplete(result.reward);
      } else {
        onComplete(reward); // Fallback to frontend reward
      }
    } catch (error) {
      onComplete(reward); // Fallback to frontend reward
    }
    
    onClose();
    setAdState('loading');
    setCountdown(30);
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 bg-black/80 flex items-center justify-center z-50 p-4">
      <div ref={modalRef} className="gaming-card w-full max-w-md p-6">
        <div className="flex justify-between items-center mb-6">
          <h3 className="text-xl font-bold gaming-font">Watch Ad for Coins</h3>
          <button 
            onClick={() => {
              if (adState === 'playing') {
                const closeAd = () => {
                  onClose();
                  setAdState('loading');
                  setCountdown(30);
                };
                toast((t) => (
                  <div className="flex items-center space-x-3">
                    <span>Close ad? You will lose the coin reward!</span>
                    <button
                      onClick={() => {
                        toast.dismiss(t.id);
                        closeAd();
                      }}
                      className="px-3 py-1 bg-red-600 text-white rounded text-sm"
                    >
                      Close
                    </button>
                    <button
                      onClick={() => toast.dismiss(t.id)}
                      className="px-3 py-1 bg-gray-600 text-white rounded text-sm"
                    >
                      Cancel
                    </button>
                  </div>
                ), { duration: 5000 });
              } else {
                onClose();
                setAdState('loading');
                setCountdown(30);
              }
            }} 
            className="text-gray-400 hover:text-white transition-colors"
          >
            <X className="w-6 h-6" />
          </button>
        </div>

        <div ref={adRef} className="text-center">
          {adState === 'loading' && (
            <div className="py-12">
              <div className="gaming-loader mx-auto mb-4"></div>
              <p className="text-gray-400">Loading advertisement...</p>
            </div>
          )}

          {adState === 'playing' && (
            <div className="py-12">
              <div className="w-full h-48 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-lg flex items-center justify-center mb-4">
                <div className="text-center">
                  <Play className="w-16 h-16 text-white mx-auto mb-4" />
                  <p className="text-white text-lg font-semibold">Mock Advertisement</p>
                  <p className="text-white/80">Gaming Platform Promo</p>
                </div>
              </div>
              <div className="text-2xl font-bold text-gaming-yellow mb-2">
                {countdown}s
              </div>
              <p className="text-gray-400">Please wait for the ad to complete</p>
            </div>
          )}

          {adState === 'completed' && (
            <div className="py-12">
              <div className="w-16 h-16 bg-gaming-yellow rounded-full flex items-center justify-center mx-auto mb-4 animate-bounce">
                <Coins className="w-8 h-8 text-black" />
              </div>
              <h4 className="text-2xl font-bold text-gaming-yellow mb-2">
                +{reward} Coins Earned!
              </h4>
              <p className="text-gray-400 mb-6">
                Great job! Your coins have been added to your account.
              </p>
              <button
                onClick={handleComplete}
                className="gaming-button px-8 py-3 font-semibold"
              >
                Collect Reward
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}