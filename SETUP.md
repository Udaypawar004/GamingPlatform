# Gaming Platform Setup Guide

## 🚀 Quick Setup (5 minutes)

### 1. Clone and Configure

```bash
git clone <your-repo-url>
cd gaming-platform
```

### 2. Backend Setup

```bash
cd backend
cp src/main/resources/example.application.yml src/main/resources/application.yml
```

**Edit `application.yml` with your credentials:**
- Replace `your-email@gmail.com` with your Gmail
- Replace `your-app-password` with Gmail App Password
- Replace `your-google-client-id` and `your-google-client-secret`
- Replace `your-razorpay-key-id` and `your-razorpay-key-secret`
- Replace `your-jwt-secret-key-minimum-32-characters` with a secure key

```bash
mvn spring-boot:run
```

### 3. Frontend Setup

```bash
cd ../web-frontend
cp .env.example .env.local
npm install
npm run dev
```

### 4. Database Setup

- Install and start MongoDB
- Database will be created automatically

## 🔑 Getting Required Credentials

### Gmail App Password
1. Enable 2FA on Gmail
2. Go to Google Account settings
3. Security → App passwords
4. Generate password for "Mail"

### Google OAuth
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create project → Enable Google+ API
3. Credentials → Create OAuth 2.0 Client ID
4. Add redirect URI: `http://localhost:8080/login/oauth2/code/google`

### Razorpay
1. Sign up at [razorpay.com](https://razorpay.com)
2. Dashboard → Settings → API Keys
3. Generate Test/Live keys

## ✅ Verification

- Backend: http://localhost:8080
- Frontend: http://localhost:3000
- Test registration and login
- Play a game to verify functionality

## 🆘 Common Issues

**MongoDB Connection**: Ensure MongoDB is running on port 27017
**Port Conflicts**: Change ports in configuration if needed
**CORS Issues**: Verify frontend URL in backend CORS settings