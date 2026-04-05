# 🔧 Juspay OTP Setup Instructions

## 📧 Email OTP (Gmail)

### Free Setup with Gmail App Password

1. **Enable 2-Factor Authentication:**
   - Visit: https://myaccount.google.com/security
   - Find "2-Step Verification" → Enable it

2. **Generate App Password:**
   - Go to: https://myaccount.google.com/security
   - Find "App passwords" (appears after 2FA is enabled)
   - Select **Mail** and **Windows Computer** (or your device)
   - Click **Generate**
   - Copy the **16-character password** (ignore spaces)

3. **Update application.yml:**
   Edit `src/main/resources/application.yml` and replace:
   ```yaml
   spring:
     mail:
       username: your-email@gmail.com     # Your Gmail address
       password: xxxx xxxx xxxx xxxx      # Your 16-character App Password
   ```

4. **Example:**
   ```yaml
   spring:
     mail:
       username: myemail@gmail.com
       password: abcd efgh ijkl mnop       # From Google (16 chars, spaces OK)
   ```

## 📱 SMS OTP (Complete Free - Log-based)

For development and testing, SMS OTP is logged to console/Docker logs.

When you send an OTP:
- The OTP is **generated** and stored in-memory (5-minute expiry)
- The OTP **appears in logs** in a nice formatted box:
  ```
  ╔════════════════════════════════════════╗
  ║     SMS OTP SENT (TEST/FREE MODE)     ║
  ╠════════════════════════════════════════╣
  ║ Phone: +919999999999                   ║
  ║ OTP:   123456                          ║
  ║ Expires In: 5 minutes                  ║
  ╚════════════════════════════════════════╝
  ```

- Check Docker logs: `docker logs wallet-api-app`
- Or check app console output in Docker Desktop

## 🧪 Testing OTP Flow

### Test Email OTP:
1. Navigate to your app
2. Click "Send Email OTP"
3. Enter email, click "Send"
4. Check your inbox for the email with OTP
5. Enter OTP and verify

### Test SMS OTP:
1. Click "Send Mobile OTP" in the UI
2. Enter phone number (+919999999999 format)
3. Check Docker logs for OTP: `docker logs wallet-api-app | grep "SMS OTP SENT"`
4. Use the OTP from logs to verify

## 🚀 Production Upgrade Path

To replace the log-based SMS with real SMS delivery, integrate any of these (free tiers available):
- **Twilio:** Free trial with $15.50/month credits
- **Fast2SMS:** India-based, affordable
- **AWS SNS:** Free tier available
- **Nexmo:** Free developer account

Update `SmsService.java` to call their API instead of logging.

## ✅ Restart Application

After updating credentials:
```bash
docker-compose down
docker-compose up -d
# Or if building locally:
docker-compose up --build -d
```

Check status:
```bash
docker logs wallet-api-app
```

Look for this log line:
```
Started WalletApiApplication
```
