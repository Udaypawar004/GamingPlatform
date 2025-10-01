import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/router';
import { multiplayerAPI } from '../../utils/api';

const JoinRoomPage: React.FC = () => {
  const router = useRouter();
  const { roomCode } = router.query;
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const joinRoom = async () => {
      const token = localStorage.getItem('token');
      if (!token) {
        router.push('/login');
        return;
      }

      if (!roomCode || typeof roomCode !== 'string') {
        return;
      }

      try {
        await multiplayerAPI.joinRoom(roomCode);
        router.push('/multiplayer');
      } catch (error: any) {
        setError(error.response?.data?.error || 'Failed to join room');
        setIsLoading(false);
      }
    };

    joinRoom();
  }, [roomCode, router]);

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="text-xl mb-4">Joining room {roomCode}...</div>
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-500 mx-auto"></div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen flex items-center justify-center">
      <div className="text-center">
        <div className="text-red-500 text-xl mb-4">❌ {error}</div>
        <button
          onClick={() => router.push('/multiplayer')}
          className="bg-blue-500 text-white py-2 px-4 rounded hover:bg-blue-600"
        >
          Go to Multiplayer
        </button>
      </div>
    </div>
  );
};

export default JoinRoomPage;