import { useEffect, useRef } from 'react';
import { gsap } from 'gsap';

interface FullPageLoaderProps {
  isLoading: boolean;
  onComplete?: () => void;
}

export default function FullPageLoader({ isLoading, onComplete }: FullPageLoaderProps) {
  const loaderRef = useRef<HTMLDivElement>(null);
  const logoRef = useRef<HTMLDivElement>(null);
  const textRef = useRef<HTMLDivElement>(null);
  const progressRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!loaderRef.current) return;

    if (isLoading) {
      // Entrance animation
      gsap.set(loaderRef.current, { opacity: 1, pointerEvents: 'all' });
      gsap.fromTo(logoRef.current, 
        { scale: 0, rotation: -180 },
        { scale: 1, rotation: 0, duration: 1, ease: 'back.out(1.7)' }
      );
      gsap.fromTo(textRef.current,
        { opacity: 0, y: 30 },
        { opacity: 1, y: 0, duration: 0.8, delay: 0.5 }
      );
      gsap.fromTo(progressRef.current,
        { scaleX: 0 },
        { scaleX: 1, duration: 2, ease: 'power2.inOut', delay: 0.8 }
      );
    } else {
      // Exit animation
      gsap.to(loaderRef.current, {
        opacity: 0,
        duration: 0.5,
        ease: 'power2.inOut',
        onComplete: () => {
          if (loaderRef.current) {
            loaderRef.current.style.pointerEvents = 'none';
          }
          onComplete?.();
        }
      });
    }
  }, [isLoading, onComplete]);

  return (
    <div
      ref={loaderRef}
      className="fixed inset-0 z-50 flex items-center justify-center"
      style={{
        background: 'linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 50%, #16213e 100%)',
        opacity: 0,
        pointerEvents: 'none'
      }}
    >
      <div className="text-center">
        {/* Animated Logo */}
        <div ref={logoRef} className="mb-8">
          <div className="w-24 h-24 mx-auto relative">
            <div className="absolute inset-0 bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full animate-spin-slow"></div>
            <div className="absolute inset-2 bg-gray-900 rounded-full flex items-center justify-center">
              <div className="text-3xl font-bold gaming-font text-transparent bg-clip-text bg-gradient-to-r from-gaming-purple to-gaming-blue">
                G
              </div>
            </div>
          </div>
        </div>

        {/* Loading Text */}
        <div ref={textRef} className="mb-8">
          <h1 className="text-4xl font-bold gaming-font text-glow mb-2">
            GAMING PLATFORM
          </h1>
          <p className="text-gray-400 text-lg">Loading your gaming experience...</p>
        </div>

        {/* Progress Bar */}
        <div className="w-64 h-2 bg-gray-800 rounded-full mx-auto overflow-hidden">
          <div
            ref={progressRef}
            className="h-full bg-gradient-to-r from-gaming-purple to-gaming-blue rounded-full origin-left"
            style={{ transform: 'scaleX(0)' }}
          ></div>
        </div>

        {/* Floating Particles */}
        <div className="absolute inset-0 overflow-hidden pointer-events-none">
          {[...Array(20)].map((_, i) => (
            <div
              key={i}
              className="absolute w-2 h-2 bg-gaming-purple rounded-full opacity-30 animate-float"
              style={{
                left: `${Math.random() * 100}%`,
                top: `${Math.random() * 100}%`,
                animationDelay: `${Math.random() * 3}s`,
                animationDuration: `${3 + Math.random() * 3}s`
              }}
            ></div>
          ))}
        </div>
      </div>
    </div>
  );
}