import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/router';
import MultiplayerGame from '../components/MultiplayerGame';
import FullPageLoader from '../components/FullPageLoader';

const MultiplayerPage: React.FC = () => {
  const router = useRouter();
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const checkAuth = async () => {
      const token = localStorage.getItem('token');
      if (!token) {
        router.push('/login');
        return;
      }
      
      // Add a small delay for smooth loading transition
      await new Promise(resolve => setTimeout(resolve, 1000));
      setIsAuthenticated(true);
      setIsLoading(false);
    };
    
    checkAuth();
  }, [router]);

  if (isLoading) {
    return <FullPageLoader isLoading={true} onComplete={() => {}} />;
  }

  if (!isAuthenticated) {
    return null;
  }

  return <MultiplayerGame />;
};

export default MultiplayerPage;