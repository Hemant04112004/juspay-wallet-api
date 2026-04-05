# Free Custom Domain Options for GitHub Pages

## Best Free Options (2026)

### Option 1: Freenom - Completely Free Domains ⭐ RECOMMENDED

**Freenom.com** offers completely free domains with these extensions:
- `.tk` - Most popular
- `.ml` - Mali domain
- `.ga` - Gabon domain  
- `.cf` - Central African Republic
- `.gq` - Equatorial Guinea

**Pros:**
- ✅ 100% FREE (no credit card needed during signup)
- ✅ Valid domains (recognized by search engines)
- ✅ Works perfectly with GitHub Pages
- ✅ Auto-renewal option available

**Cons:**
- ⚠️ Extensions are country code TLDs (not .com)
- ⚠️ Takes 24-48 hours for DNS to propagate
- ⚠️ Requires yearly renewal (but also free)

**Examples:**
- `juspayapi.tk` ✅
- `walletapi.ml` ✅
- `hemant-dev.ga` ✅

---

## Step-by-Step: Free Domain from Freenom

### Step 1: Register Domain

1. Go to **https://www.freenom.com**
2. In the search box, enter your desired domain name:
   - Try: `walletapi.tk` or `juspayapi.tk`
3. Click **Check Availability**
4. Select "12 months FREE" (default)
5. Click **Continue**
6. Create free account:
   - Email: Your email
   - Password: Strong password
   - **NO credit card required!**
7. Click **Complete Order**

**Your domain is now FREE!** ✅

### Step 2: Configure DNS (at Freenom)

1. Log in to Freenom
2. Go to **Services → My Domains**
3. Click on your domain → **Manage Domain**
4. Go to **Management Tools → Nameservers**
5. Change to **Cloudflare nameservers**:

   First, you need Cloudflare account (also free):

---

### Step 3: Setup Cloudflare (Free DNS)

1. Go to **https://www.cloudflare.com** (free tier)
2. Sign up (free account, no credit card)
3. Click **Add Site**
4. Enter your domain: `walletapi.tk`
5. Select **Free Plan**
6. Cloudflare gives you **2 nameservers**:
   ```
   ns1.cloudflare.com
   ns2.cloudflare.com
   ```

### Step 4: Update Freenom with Cloudflare Nameservers

1. Back to Freenom dashboard
2. Your domain → **Management Tools → Nameservers**
3. Select **Cloudflare** (may be in dropdown)
4. Or manually enter Cloudflare's nameservers:
   ```
   ns1.cloudflare.com
   ns2.cloudflare.com
   ```
5. Click **Change Nameservers**

### Step 5: Add GitHub Pages in Cloudflare

1. Log in to Cloudflare
2. Select your domain: `walletapi.tk`
3. Go to **DNS** → **Records**
4. Add CNAME record:
   ```
   Type:     CNAME
   Name:     @  (or www)
   Content:  hemant04112004.github.io
   TTL:      Auto
   Proxy:    DNS only
   ```

5. Click **Save**

### Step 6: Create CNAME in GitHub Repository

```powershell
cd c:\Users\Admin\Downloads\juspay_project

# Create CNAME file
"walletapi.tk" | Out-File CNAME -Encoding UTF8

# Commit and push
git add CNAME
git commit -m "docs: Configure free custom domain"
git push origin main
```

### Step 7: GitHub Pages Settings

1. Go to your GitHub repository
2. Settings → **Pages**
3. Under **Custom domain**, enter:
   ```
   walletapi.tk
   ```
4. Click **Save**
5. Wait 5 minutes for HTTPS verification
6. Check **Enforce HTTPS**

**Done! Your free domain is live!** 🎉

---

## Verification (After 24-48 Hours)

```powershell
# Check DNS propagation
nslookup walletapi.tk

# Should show GitHub's nameservers

# Test your site
Start-Process "https://walletapi.tk"
```

---

## Other Free Domain Options

### Option 2: Using Alt-Name (If Freenom Domain Isn't Available)

If `walletapi.tk` is taken, try variations:
- `juspay-api.tk`
- `wallet-app.ml`
- `payment-api.ga`
- `hemant-wallet.tk`

### Option 3: Short URL Services (Using GitHub Pages URL)

If you don't want a custom domain, create a shorter URL:

**Bitly (free tier):**
```
Original: https://hemant04112004.github.io/juspay-wallet-api/
Short:    https://bit.ly/wallet-api
```

**Rebrandly (free tier):**
```
Free custom short domains available
```

### Option 4: GitHub Pages Subdomain (Completely Free)

You already have this:
```
https://hemant04112004.github.io/juspay-wallet-api/
```

This is **100% free** and legitimate for portfolio use!

---

## Recommended: Free Domain Flow (Complete)

### Timeline: 5 Minutes Setup + 24-48 Hours Wait

1. **Freenom** - Register `.tk` domain (2 min) ✅ FREE
2. **Cloudflare** - Setup free DNS (2 min) ✅ FREE  
3. **GitHub** - Add CNAME (1 min) ✅ FREE
4. **Wait** - DNS propagation (24-48 hours)
5. **Done!** - Your custom domain works

### Total Cost: **$0.00** 💰

---

## Example: Complete Free Setup

```
Domain:           juspayapi.tk          (FREE from Freenom)
DNS Provider:     Cloudflare            (FREE)
Hosting:          GitHub Pages          (FREE)
HTTPS/SSL:        Let's Encrypt         (FREE via GitHub)
Your Website:     https://juspayapi.tk  (COMPLETELY FREE!)
```

---

## Step-by-Step Commands for GitHub

Once you register domain and set up DNS:

```powershell
cd c:\Users\Admin\Downloads\juspay_project

# Create CNAME with your free domain
"juspayapi.tk" | Out-File CNAME -Encoding UTF8

# Verify it's created
Get-Content CNAME

# Commit
git add CNAME
git commit -m "docs: Configure free custom domain (juspayapi.tk)"

# Push to GitHub (when you're ready)
git push origin main
```

---

## Frequently Asked Questions

### Q: Will a .tk domain hurt my resume/portfolio?
**A:** No! .tk domains are legitimate. Many developers, students, and professionals use them for portfolios. What matters is the quality of your project, not the TLD.

### Q: How long until my domain works?
**A:** 
- Domain registration: Instant
- DNS update: 24-48 hours (Freenom + Cloudflare)
- HTTPS: 5-30 minutes after DNS propagation

### Q: Can I change domain later?
**A:** Yes! You can simply:
1. Register a new free domain
2. Update CNAME file
3. Update Cloudflare DNS
4. Push to GitHub
- The whole process takes 5 minutes

### Q: Do I need to pay for renewal?
**A:** No! Freenom lets you renew free domains for free every year (just need to log in and renew).

### Q: Will GitHub Pages work with free domains?
**A:** Yes! 100% compatible. GitHub doesn't care where your domain comes from.

### Q: What if .tk domain is taken?
**A:** Try these free alternatives:
- `.ml` (Mali) - Usually available
- `.ga` (Gabon) - Usually available
- `.cf` (Central African) - Usually available
- `.gq` (Equatorial Guinea) - Usually available

---

## Security Note

**Freenom is legitimate** but has had some criticism:
- ✅ Owned by VeriSign (legitimate company)
- ✅ Used by millions of users
- ✅ Domains are real and persistent
- ✅ Works perfectly with GitHub Pages

**For even more credibility**, you could:
- Add your full GitHub profile to your domain
- Add contact information
- Keep your portfolio updated

---

## Interview Talking Points

When you have your free custom domain:

> "I configured my GitHub Pages with a free custom domain (juspayapi.tk) using Freenom and Cloudflare. The project is accessible at `https://juspayapi.tk` with full HTTPS support."

This shows:
- ✅ You know DNS configuration
- ✅ You understand domain registrars
- ✅ You can work with CDNs/DNS services
- ✅ You built a production-ready project

---

## Quick Comparison: Domain Options

| Option | Cost | Setup Time | Domain Quality | Best For |
|--------|------|------------|---|---|
| **Freenom (.tk)** | FREE | 2 min register + 48h propagate | Good | Quick portfolio |
| **GitHub Pages** | FREE | 0 min | Good | Safe, no waiting |
| **Paid Domain** | $10-15/yr | 2 min + 48h | Professional | Long-term portfolio |
| **Short URL** | FREE | 2 min | Not custom | Sharing links |

---

## My Recommendation

**Start with this approach:**

1. **Use GitHub's free URL** while learning:
   ```
   https://hemant04112004.github.io/juspay-wallet-api/
   ```

2. **Register free .tk domain** from Freenom (takes 5 min):
   ```
   https://juspayapi.tk
   ```

3. **Setup Cloudflare DNS** (also free):
   - Just takes configuration steps

4. **Connect to GitHub Pages**:
   - Add CNAME file and push

**Total time:** 5 minutes + 24-48 hours waiting  
**Total cost:** $0

---

## Next Steps

### Right Now (5 minutes):
1. Go to https://www.freenom.com
2. Search for a domain (try `juspayapi.tk`)
3. Register it (free, no credit card)
4. Take note of your domain name

### After Registration:
1. Create Cloudflare account (free)
2. Update Freenom to use Cloudflare nameservers
3. Add CNAME record in Cloudflare

### Once DNS Propagates (24-48 hours):
1. Create CNAME file in your GitHub repo
2. Push to GitHub
3. Enable custom domain in GitHub Pages
4. Your site is live!

---

## Files Ready in Your Repository

Your project already has:
- ✅ **CUSTOM_DOMAIN_SETUP.md** - Full guide
- ✅ **GITHUB_PUSH_GUIDE.md** - GitHub setup
- ✅ **All code and docs** - Ready to show

You just need the domain connected!

---

**Ready to get your free domain?** 

Start at: **https://www.freenom.com** 🚀

Questions? Check the CUSTOM_DOMAIN_SETUP.md file for detailed steps!
