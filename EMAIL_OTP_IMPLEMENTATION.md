# Email & OTP Implementation Guide

## Features Added

### 1. SMTP Email Service
- **HTML Email Templates**: Beautiful, responsive email templates
- **OTP Verification**: 6-digit OTP with 10-minute expiry
- **Welcome Emails**: Sent on registration completion and login
- **Professional Design**: Gradient backgrounds, modern styling

### 2. Registration Flow with OTP
1. User fills registration form
2. System generates 6-digit OTP
3. OTP email sent to user
4. User verifies OTP on verification page
5. Registration completed + welcome email sent

### 3. Email Templates

#### OTP Email Features:
- Gaming platform branding
- Clear OTP display with large, bold numbers
- 10-minute expiry notice
- Professional gradient design
- Mobile-responsive

#### Welcome Email Features:
- Personalized greeting
- Game rules explanation
- Reward system breakdown
- Call-to-action button to start playing
- Professional branding

## Backend Implementation

### New Files Created:
1. **EmailService.java** - SMTP email service with HTML templates
2. **OtpVerification.java** - OTP data model
3. **OtpVerificationRepository.java** - OTP database operations
4. **VerifyOtpRequest.java** - OTP verification DTO
5. **MailConfig.java** - SMTP configuration

### Updated Files:
1. **pom.xml** - Added spring-boot-starter-mail dependency
2. **application.yml** - Added SMTP configuration
3. **AuthController.java** - Added OTP endpoints
4. **UserService.java** - Added OTP logic and email integration

### New API Endpoints:
- `POST /api/auth/verify-otp` - Verify OTP code
- `POST /api/auth/complete-registration` - Complete registration after OTP

## Frontend Implementation

### New Files Created:
1. **verify-otp.tsx** - OTP verification page with 6-digit input

### Updated Files:
1. **register.tsx** - Modified to handle OTP flow
2. **AuthContext.tsx** - Updated register method

### OTP Verification Page Features:
- 6 individual input boxes for OTP digits
- Auto-focus next input on digit entry
- Backspace navigation between inputs
- Real-time validation
- Animated design matching app theme

## Configuration Required

### Email Setup (application.yml):
```yaml
mail:
  smtp:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password  # Use App Password for Gmail
    auth: true
    starttls:
      enable: true
  from: your-email@gmail.com
  from-name: Gaming Platform
```

### Gmail App Password Setup:
1. Enable 2-Factor Authentication on Gmail
2. Go to Google Account Settings
3. Security → App passwords
4. Generate app password for "Mail"
5. Use this password in application.yml

## Database Collections

### New Collection: `otp_verifications`
```json
{
  "_id": "ObjectId",
  "email": "user@example.com",
  "otp": "123456",
  "createdAt": "2024-01-01T10:00:00",
  "expiresAt": "2024-01-01T10:10:00",
  "verified": false
}
```

## Security Features

1. **OTP Expiry**: 10-minute automatic expiry
2. **Single Use**: OTP marked as verified after use
3. **Email Validation**: Proper email format validation
4. **Rate Limiting**: Prevents OTP spam (can be enhanced)

## User Experience Flow

### Registration:
1. User enters details → "OTP sent to your email!"
2. User checks email → Beautiful OTP email received
3. User enters OTP → "Email verified successfully!"
4. Registration completed → Welcome email sent
5. User redirected to dashboard

### Login:
1. User logs in successfully
2. Welcome email sent (can be disabled if needed)
3. User redirected to dashboard

## Email Template Preview

### OTP Email:
- Purple/pink gradient header with gaming controller icon
- "Gaming Platform" branding
- Large, centered OTP code
- Clear expiry information
- Professional footer

### Welcome Email:
- Same branding as OTP email
- Personalized welcome message
- Game features overview
- Reward system explanation
- "Start Playing Now" button
- Professional design

## Testing

### Test OTP Flow:
1. Register with valid email
2. Check email for OTP
3. Enter OTP on verification page
4. Verify registration completion
5. Check for welcome email

### Test Email Templates:
- Emails render properly in Gmail, Outlook, Apple Mail
- Mobile-responsive design
- All links and buttons work
- Professional appearance

## Production Considerations

1. **Email Provider**: Consider using SendGrid, AWS SES, or Mailgun for production
2. **Rate Limiting**: Implement OTP request rate limiting
3. **Email Queue**: Use message queue for email sending
4. **Monitoring**: Add email delivery monitoring
5. **Templates**: Store templates in database for easy updates

## Customization Options

1. **OTP Length**: Currently 6 digits, easily configurable
2. **Expiry Time**: Currently 10 minutes, configurable
3. **Email Design**: HTML templates can be customized
4. **Branding**: Colors, logos, and text easily changeable
5. **Languages**: Templates support internationalization