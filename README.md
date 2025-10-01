# Gaming Platform

A complete gaming platform with Spring Boot REST API backend, Next.js web frontend, and React Native mobile app featuring a stopwatch challenge game with level-based progression and achievements.

## 🎮 Features

- **Stopwatch Challenge Game**: Test your timing precision with random target times
- **Level-based Progression**: 6 levels (BEGINNER → EASY → MEDIUM → HARD → PROFESSIONAL → ELITE)
- **Achievement System**: Track gaming milestones and earn rewards
- **Ad Rewards**: Watch ads to earn coins
- **Payment Integration**: Razorpay payment gateway for coin purchases
- **User Management**: Registration, login, profile management with JWT authentication
- **Real-time Updates**: Live balance and progress tracking

## 🏗️ Project Structure

```
gaming-platform/
├── backend/          # Spring Boot REST API
├── web-frontend/     # Next.js web application
├── mobile-app/       # React Native mobile application (future)
└── README.md
```

## 🎯 Game Rules

- **Free Attempts**: 3 free attempts per user
- **Minimum Bet**: ₹10 for paid games
- **Level-based Difficulty**: Margin of error decreases with level progression
- **Rewards Based on Accuracy**:
  - Perfect timing (within margin): 150% bonus
  - Close timing (1.5x margin): 100% bonus
  - Good timing (2x margin): 80% bonus
  - Acceptable timing (3x margin): 30% bonus

## 🚀 Quick Start

### Prerequisites

- **Java 17+**
- **Maven 3.6+**
- **Node.js 18+**
- **MongoDB 4.4+**

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd gaming-platform/backend
   ```

2. **Configure application settings**
   ```bash
   cp src/main/resources/example.application.yml src/main/resources/application.yml
   ```
   
   Edit `application.yml` with your actual credentials:
   - MongoDB URI
   - Gmail SMTP credentials
   - Google OAuth credentials
   - Razorpay API keys
   - JWT secret key

3. **Install dependencies and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   Backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd ../web-frontend
   ```

2. **Configure environment**
   ```bash
   cp .env.example .env.local
   ```
   
   Edit `.env.local` if needed (default API URL is already set)

3. **Install dependencies and run**
   ```bash
   npm install
   npm run dev
   ```

   Frontend will start on `http://localhost:3000`

### Database Setup

1. **Install MongoDB**
   - Download and install MongoDB Community Edition
   - Start MongoDB service

2. **Database Configuration**
   - Database name: `gaming_platform`
   - Collections will be created automatically
   - Default achievements will be initialized on first run

## 🔧 Configuration

### Required Environment Variables

#### Backend (`application.yml`)
```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/gaming_platform
  mail:
    username: your-email@gmail.com
    password: your-app-password
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: your-google-client-id
            client-secret: your-google-client-secret

jwt:
  secret: your-jwt-secret-key-minimum-32-characters

razorpay:
  key-id: your-razorpay-key-id
  key-secret: your-razorpay-key-secret
```

#### Frontend (`.env.local`)
```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
```

### Third-party Service Setup

#### Gmail SMTP
1. Enable 2-factor authentication on your Gmail account
2. Generate an App Password
3. Use the App Password in the configuration

#### Google OAuth
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable Google+ API
4. Create OAuth 2.0 credentials
5. Add `http://localhost:8080/login/oauth2/code/google` to redirect URIs

#### Razorpay
1. Sign up at [Razorpay](https://razorpay.com)
2. Get API keys from dashboard
3. Add keys to configuration

## 📚 API Endpoints

### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/send-otp` - Send OTP for registration
- `POST /api/auth/verify-otp` - Verify OTP and complete registration
- `POST /api/auth/google` - Google OAuth login

### User Management
- `GET /api/user/profile` - Get user profile
- `PUT /api/user/profile` - Update user profile

### Game
- `POST /api/game/start` - Start new game (get target time)
- `POST /api/game/play` - Submit game result
- `GET /api/game/history` - Get game history
- `GET /api/game/leaderboard` - Get leaderboard

### Achievements
- `GET /api/achievements` - Get user achievements

### Ads
- `POST /api/ads/reward` - Claim ad reward

### Payment
- `POST /api/payment/create-order` - Create Razorpay order
- `POST /api/payment/verify` - Verify payment
- `GET /api/payment/history` - Get payment history

## 🎨 Frontend Pages

- **Dashboard**: Main hub with game stats and navigation
- **Game**: Stopwatch challenge gameplay
- **History**: View past game results
- **Leaderboard**: Top players ranking
- **Achievements**: Track gaming milestones
- **Profile**: Manage account settings

## 🏆 Achievement System

- **First Steps**: Play your first game (10 coins)
- **Getting Started**: Play 5 games (25 coins)
- **Regular Player**: Play 25 games (100 coins)
- **Game Master**: Play 100 games (500 coins)
- **Precision Rookie**: Achieve 80% accuracy (50 coins)
- **Sharp Shooter**: Achieve 90% accuracy (100 coins)
- **Perfect Aim**: Achieve 95% accuracy (200 coins)
- **Coin Collector**: Earn 1000 coins (100 coins)
- **Wealthy Player**: Earn 5000 coins (250 coins)
- **Millionaire**: Earn 10000 coins (500 coins)

## 🔒 Security Features

- JWT-based authentication
- Password encryption with BCrypt
- CORS configuration
- Input validation
- SQL injection prevention
- XSS protection

## 🧪 Testing

### Backend Testing
```bash
cd backend
mvn test
```

### Test Backend Endpoints
```bash
node test-backend.js
```

## 📱 Mobile App (Future)

The mobile app using React Native is planned for future development and will share the same backend API.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Troubleshooting

### Common Issues

1. **MongoDB Connection Error**
   - Ensure MongoDB is running
   - Check connection string in `application.yml`

2. **Email Not Sending**
   - Verify Gmail App Password
   - Check SMTP configuration

3. **Google OAuth Not Working**
   - Verify client ID and secret
   - Check redirect URI configuration

4. **Frontend API Calls Failing**
   - Ensure backend is running on port 8080
   - Check CORS configuration

### Support

For issues and questions, please create an issue in the repository.