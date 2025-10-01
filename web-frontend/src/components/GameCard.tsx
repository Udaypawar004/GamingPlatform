import { useEffect, useRef } from 'react';
import { gsap } from 'gsap';

interface GameCardProps {
  title: string;
  description: string;
  icon: React.ReactNode;
  onClick?: () => void;
  className?: string;
}

export default function GameCard({ title, description, icon, onClick, className = '' }: GameCardProps) {
  const cardRef = useRef<HTMLDivElement>(null);
  const iconRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!cardRef.current) return;

    const card = cardRef.current;
    const iconEl = iconRef.current;

    const handleMouseEnter = () => {
      gsap.to(card, { y: -8, duration: 0.3, ease: 'power2.out' });
      gsap.to(iconEl, { scale: 1.1, rotation: 5, duration: 0.3, ease: 'power2.out' });
    };

    const handleMouseLeave = () => {
      gsap.to(card, { y: 0, duration: 0.3, ease: 'power2.out' });
      gsap.to(iconEl, { scale: 1, rotation: 0, duration: 0.3, ease: 'power2.out' });
    };

    card.addEventListener('mouseenter', handleMouseEnter);
    card.addEventListener('mouseleave', handleMouseLeave);

    return () => {
      card.removeEventListener('mouseenter', handleMouseEnter);
      card.removeEventListener('mouseleave', handleMouseLeave);
    };
  }, []);

  return (
    <div
      ref={cardRef}
      onClick={onClick}
      className={`gaming-card p-6 cursor-pointer group ${className}`}
    >
      <div ref={iconRef} className="mb-4 text-gaming-purple">
        {icon}
      </div>
      <h3 className="text-xl font-bold gaming-font mb-2 group-hover:text-gaming-purple transition-colors">
        {title}
      </h3>
      <p className="text-gray-400 group-hover:text-gray-300 transition-colors">
        {description}
      </p>
    </div>
  );
}