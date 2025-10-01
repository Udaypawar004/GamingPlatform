# Gaming Platform Frontend

A modern, coin-based quiz gaming platform with GSAP animations and responsive design.

## Features

### 🎮 Gaming System
- **Coin-based Economy**: Earn and spend coins instead of real money
- **Quiz Game**: 5-question quiz with multiple choice answers
- **Skill-based Rewards**: Higher accuracy = more coins (1.3x to 2.5x multiplier)
- **Free Attempts**: 3 free games to start
- **Ad Rewards**: Watch mock ads to earn 50 coins

### 🎨 UI/UX
- **Gaming Theme**: Dark theme with purple/blue gradients
- **GSAP Animations**: Smooth transitions and hover effects
- **Responsive Design**: Works on all devices
- **Full Page Loader**: Animated loading screen
- **Professional Components**: Cards, modals, and interactive elements

### 📱 Pages
- **Landing Page**: Hero section with features
- **Login/Register**: Authentication with Google OAuth
- **Dashboard**: User stats and game access
- **Game**: Playable quiz with timer
- **Leaderboard**: Player rankings
- **History**: Game records and statistics

### 🔧 Technical
- **Next.js 14** with TypeScript
- **GSAP** for animations
- **Tailwind CSS** for styling
- **Axios** for API calls
- **React Hot Toast** for notifications

## Setup

```bash
cd web-frontend
npm install
npm run dev
```

## Game Flow

1. **Register/Login** - Create account or sign in
2. **Dashboard** - View coins and stats
3. **Watch Ads** - Earn free coins (mock implementation)
4. **Play Game** - Bet coins on quiz performance
5. **Earn Rewards** - Get coins based on accuracy
6. **Leaderboard** - Compete with other players

## Coin System

- **Starting Coins**: 100 (can be configured)
- **Free Attempts**: 3 games without coin cost
- **Ad Rewards**: 50 coins per ad watched
- **Game Rewards**: 1.3x to 2.5x coins based on accuracy
- **Minimum Bet**: 10 coins

## API Integration

All backend endpoints are integrated:
- Authentication (login, register, OTP, Google)
- User profile management
- Game play and history
- Mock ad system (ready for real ads)
- Leaderboard functionality

The frontend is ready for production with a complete gaming experience!