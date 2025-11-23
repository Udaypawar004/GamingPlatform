import axios from 'axios';

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
    console.log('API Request:', config.method?.toUpperCase(), config.url, 'with token:', token.substring(0, 20) + '...');
  } else {
    console.warn('No token found for API request:', config.method?.toUpperCase(), config.url);
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 403 || error.response?.status === 401) {
      console.error('Authentication failed:', error.response.status, error.response.data);
    }
    return Promise.reject(error);
  }
);

export const authAPI = {
  login: (email: string, password: string) =>
    api.post('/api/auth/login', { email, password }),
  
  register: (name: string, email: string, password: string) =>
    api.post('/api/auth/register', { name, email, password }),
  
  sendOTP: (email: string, name: string) =>
    api.post('/api/auth/send-otp', { email, name }),
  
  verifyOTP: (email: string, name: string, password: string, otp: string) =>
    api.post('/api/auth/verify-otp', { email, name, password, otp }),
  
  googleAuth: (googleToken: string) =>
    api.post('/api/auth/google', { googleToken }),
};

export const userAPI = {
  getProfile: () => api.get('/api/user/profile'),
  updateProfile: (data: any) => api.put('/api/user/profile', data),
};

export const gameAPI = {
  start: () => api.post('/api/game/start'),
  
  play: (betAmount: number, targetTime: number, actualTime: number) =>
    api.post('/api/game/play', { betAmount, targetTime, actualTime }),
  
  getHistory: () => api.get('/api/game/history'),
  
  getLeaderboard: () => api.get('/api/game/leaderboard'),
};

export const achievementAPI = {
  getAchievements: () => api.get('/api/achievements'),
};

// Ad rewards disabled in direct payment mode

export const paymentAPI = {
  createWalletOrder: (amount: number) =>
    api.post('/api/payment/create-wallet-order', { amount }),
  
  verifyPayment: (orderId: string, paymentId: string, signature: string) =>
    api.post('/api/payment/verify', { orderId, paymentId, signature }),
  
  getHistory: () => api.get('/api/payment/history'),
};

export const multiplayerAPI = {
  createRoom: (gameMode: string, maxPlayers: number) =>
    api.post('/api/multiplayer/create-room', { gameMode, maxPlayers }),
  
  joinRoom: (roomCode: string) =>
    api.post('/api/multiplayer/join-room', { roomCode }),
  
  toggleReady: (roomId: string) =>
    api.post(`/api/multiplayer/toggle-ready/${roomId}`),
  
  startGame: (roomId: string) =>
    api.post(`/api/multiplayer/start-game/${roomId}`),
  
  playTurn: (roomId: string, actualTime: number) =>
    api.post('/api/multiplayer/play', { roomId, actualTime }),
  
  getRoomResults: (roomId: string) =>
    api.get(`/api/multiplayer/room/${roomId}/results`),
  
  getUserRooms: () => api.get('/api/multiplayer/my-rooms'),
};

export default api;