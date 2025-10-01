# Google Authentication Fix Guide

## 🚨 **Current Error**
```
Access blocked: Authorisation error
Error 401: invalid_client
no registered origin
```

## 🔧 **Solution Steps**

### **1. Google Cloud Console Setup**

1. **Go to Google Cloud Console**:
   - Visit: https://console.cloud.google.com/
   - Select your project or create a new one

2. **Enable Google+ API**:
   - Go to "APIs & Services" → "Library"
   - Search for "Google+ API" 
   - Click "Enable"

3. **Configure OAuth Consent Screen**:
   - Go to "APIs & Services" → "OAuth consent screen"
   - Choose "External" user type
   - Fill required fields:
     - App name: "Gaming Platform"
     - User support email: your email
     - Developer contact: your email
   - Save and continue through all steps

### **2. OAuth Client Configuration**

1. **Go to Credentials**:
   - "APIs & Services" → "Credentials"
   - Click "Create Credentials" → "OAuth 2.0 Client IDs"

2. **Configure Application Type**:
   - Application type: "Web application"
   - Name: "Gaming Platform Web Client"

3. **Add Authorized Origins**:
   ```
   http://localhost:3000
   http://127.0.0.1:3000
   https://yourdomain.com (for production)
   ```

4. **Add Authorized Redirect URIs**:
   ```
   http://localhost:3000
   http://localhost:3000/login
   http://localhost:3000/register
   ```

5. **Save and Copy Client ID**

### **3. Update Environment Variables**

Update your `.env.local` file:
```env
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
NEXT_PUBLIC_GOOGLE_CLIENT_ID=your_new_client_id_here
```

### **4. Restart Development Server**

```bash
npm run dev
```

## 🔍 **Quick Fix for Current Client ID**

If you want to fix the existing client ID `591199363253-95ljhs7pldp5el6cplfca1msaaavjg3k.apps.googleusercontent.com`:

1. Go to Google Cloud Console
2. Find this OAuth client in Credentials
3. Edit it and add these authorized origins:
   - `http://localhost:3000`
   - `http://127.0.0.1:3000`
4. Add authorized redirect URIs:
   - `http://localhost:3000`
   - `http://localhost:3000/login`
   - `http://localhost:3000/register`

## 🧪 **Test the Fix**

1. Clear browser cache and cookies
2. Restart your Next.js dev server
3. Try Google authentication again
4. Should work without the "invalid_client" error

## 📝 **Common Issues & Solutions**

### **Issue**: Still getting "invalid_client"
**Solution**: 
- Wait 5-10 minutes after making changes (Google needs time to propagate)
- Clear browser cache completely
- Try incognito/private browsing mode

### **Issue**: "redirect_uri_mismatch"
**Solution**: 
- Add exact redirect URI to Google Console
- Make sure URIs match exactly (including trailing slashes)

### **Issue**: "access_denied"
**Solution**: 
- Check OAuth consent screen is properly configured
- Make sure app is not in "Testing" mode with restricted users

## 🚀 **Production Setup**

For production deployment:

1. **Add Production Origins**:
   ```
   https://yourdomain.com
   https://www.yourdomain.com
   ```

2. **Add Production Redirect URIs**:
   ```
   https://yourdomain.com/login
   https://yourdomain.com/register
   ```

3. **Update Environment Variables**:
   ```env
   NEXT_PUBLIC_GOOGLE_CLIENT_ID=your_client_id
   NEXT_PUBLIC_API_BASE_URL=https://your-api-domain.com
   ```

## ✅ **Verification**

After fixing, you should see:
- Google sign-in popup opens correctly
- No "invalid_client" or "unauthorized" errors
- Successful authentication and redirect to dashboard
- User profile data populated correctly

The Google authentication should now work seamlessly with your gaming platform!