import React, { useState, useEffect } from 'react';
import { multiplayerAPI } from '../utils/api';

interface Room {
  id: string;
  roomCode: string;
  gameMode: string;
  status: string;
  createdAt: string;
  playerNames: string[];
}

const RoomHistory: React.FC = () => {
  const [rooms, setRooms] = useState<Room[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadRooms();
  }, []);

  const loadRooms = async () => {
    try {
      const response = await multiplayerAPI.getUserRooms();
      setRooms(response.data);
    } catch (error) {
      console.error('Error loading rooms:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'COMPLETED': return 'text-green-500';
      case 'IN_PROGRESS': return 'text-yellow-500';
      case 'WAITING': return 'text-blue-500';
      default: return 'text-gray-500';
    }
  };

  if (loading) {
    return <div className="text-center py-8">Loading room history...</div>;
  }

  return (
    <div className="max-w-4xl mx-auto p-6">
      <h2 className="text-2xl font-bold mb-6">Your Multiplayer Rooms</h2>
      
      {rooms.length === 0 ? (
        <div className="text-center py-8 text-gray-500">
          No multiplayer rooms found. Create or join a room to get started!
        </div>
      ) : (
        <div className="space-y-4">
          {rooms.map((room) => (
            <div key={room.id} className="bg-white rounded-lg shadow p-6 border">
              <div className="flex justify-between items-start mb-4">
                <div>
                  <h3 className="text-lg font-semibold">Room: {room.roomCode}</h3>
                  <p className="text-sm text-gray-600">
                    {room.gameMode} Mode • {room.playerNames.length} players
                  </p>
                </div>
                <span className={`px-3 py-1 rounded-full text-sm font-medium ${getStatusColor(room.status)}`}>
                  {room.status}
                </span>
              </div>
              
              <div className="flex flex-wrap gap-2 mb-4">
                {room.playerNames.map((name, index) => (
                  <span key={index} className="bg-gray-100 px-2 py-1 rounded text-sm">
                    {name}
                  </span>
                ))}
              </div>
              
              <p className="text-sm text-gray-500">
                Created: {new Date(room.createdAt).toLocaleDateString()}
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default RoomHistory;