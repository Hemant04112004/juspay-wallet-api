# Custom Domain Setup for GitHub Pages

This guide will help you configure a custom domain for your Juspay Wallet API documentation.

## Table of Contents
1. [Quick Setup](#quick-setup)
2. [DNS Configuration](#dns-configuration)
3. [GitHub Pages Settings](#github-pages-settings)
4. [HTTPS/SSL Setup](#httpssl-setup)
5. [Verification](#verification)
6. [Troubleshooting](#troubleshooting)

---

## Quick Setup

**Prerequisites:**
- A registered domain (e.g., `walletapi.dev`, `juspayapi.com`)
- Access to your domain's DNS settings
- Your GitHub repository set up

**Time required:** 5-10 minutes to configure, 24-48 hours for DNS propagation

---

## DNS Configuration

### Option 1: Using Subdomain (Easier - Recommended for Getting Started)

If you want to use: `api.yourdomain.com`

**1. Get your GitHub Pages IP address:**

Your GitHub Pages site is hosted at:
- `hemant04112004.github.io` (free tier)

**2. Add CNAME record to your DNS:**

Go to your domain registrar (GoDaddy, Namecheap, Route 53, etc.) and add:

```
Type:  CNAME
Name:  api                          (or subdomain name)
Value: hemant04112004.github.io     (your GitHub Pages URL)
TTL:   3600 (or default)
```

**Example for different registrars:**

**GoDaddy:**
1. Go to DNS Management
2. Add Record → CNAME
3. Name: `api`
4. Points to: `hemant04112004.github.io`
5. Save

**Namecheap:**
1. Go to Advanced DNS
2. Add New Record → CNAME
3. Host: `api`
4. Value: `hemant04112004.github.io`
5. Save

**Route 53 (AWS):**
```
Name: api.yourdomain.com
Type: CNAME
Value: hemant04112004.github.io
TTL: 300
```

---

### Option 2: Using Root Domain (Advanced)

If you want to use: `yourdomain.com` (without `www`)

**1. Get GitHub's IP addresses:**

GitHub Pages uses these IPs:
```
185.199.108.153
185.199.109.153
185.199.110.153
185.199.111.153
```

**2. Add A records to your DNS:**

```
Type:  A
Name:  @  (or leave blank for root)
Value: 185.199.108.153
TTL:   3600

Type:  A
Name:  @
Value: 185.199.109.153

Type:  A
Name:  @
Value: 185.199.110.153

Type:  A
Name:  @
Value: 185.199.111.153
```

**3. Also add AAAA records (IPv6):**

```
Type:  AAAA
Name:  @
Value: 2606:50c0:8000::153

Type:  AAAA
Name:  @
Value: 2606:50c0:8001::153

Type:  AAAA
Name:  @
Value: 2606:50c0:8002::153

Type:  AAAA
Name:  @
Value: 2606:50c0:8003::153
```

**4. (Optional) Add www subdomain:**

```
Type:  CNAME
Name:  www
Value: yourdomain.com
```

---

### Option 3: Using www Subdomain (Easiest)

If you want to use: `www.yourdomain.com`

**1. Add CNAME record:**

```
Type:  CNAME
Name:  www
Value: hemant04112004.github.io
TTL:   3600
```

**2. (Optional) Add root domain redirect:**

Add an A record for root to redirect to www (varies by registrar).

---

## GitHub Pages Settings

### Step 1: Create CNAME File in Repository

Add a `CNAME` file to your repository root:

**File:** `CNAME`
```
walletapi.yourdomain.com
```

Or commit via command line:

```powershell
cd c:\Users\Admin\Downloads\juspay_project

# Create CNAME file
"api.yourdomain.com" | Out-File CNAME -Encoding UTF8

# Commit and push
git add CNAME
git commit -m "docs: Add custom domain configuration"
git push origin main
```

### Step 2: Configure in GitHub Settings

1. Go to your repository on GitHub
2. Click **Settings** → **Pages**
3. Under **Custom domain**, enter your domain:
   - Example: `api.yourdomain.com`
4. Click **Save**
5. GitHub will automatically check DNS configuration

---

## HTTPS/SSL Setup

### Automatic Setup (Recommended)

After adding your custom domain, GitHub Pages will automatically provide HTTPS via Let's Encrypt!

**Steps:**

1. Navigate to repository Settings → Pages
2. You should see: "Your site is published at `https://api.yourdomain.com`"
3. Wait 5 minutes, then GitHub will enable **"Enforce HTTPS"** option
4. Check the **"Enforce HTTPS"** checkbox to ensure all traffic uses HTTPS

### Manual HTTPS (If Needed)

If HTTPS doesn't activate automatically after 24 hours:

1. Remove the custom domain
2. Wait 5 minutes
3. Add it back
4. GitHub will re-verify and enable HTTPS

---

## Verification

### Check DNS Propagation

**Online Tools:**
- [MXToolbox DNS Lookup](https://mxtoolbox.com/nslookup.aspx)
- [DNS Checker](https://dnschecker.org/)
- [WhatIsMyIP Domain Checker](https://whatismyipaddress.com/dns-lookup)

**Command Line:**

```powershell
# Check CNAME record
nslookup api.yourdomain.com

# Check A records
nslookup yourdomain.com

# Use Google's DNS
nslookup -server 8.8.8.8 api.yourdomain.com

# Using DIG (if available)
dig api.yourdomain.com CNAME
```

**Expected output for CNAME:**
```
api.yourdomain.com    CNAME    hemant04112004.github.io
```

### Test Your Domain

Once DNS propagates (can take 24-48 hours):

```powershell
# Test domain accessibility
curl -I https://api.yourdomain.com

# Or open in browser
Start-Process "https://api.yourdomain.com"
```

---

## Domain Registrar Instructions

### **GoDaddy**

1. Log in to GoDaddy
2. Go to **My Products** → **Domains**
3. Select your domain → **Manage DNS**
4. Add/Edit record:
   - **Type:** CNAME
   - **Name:** api (or your subdomain)
   - **Data:** hemant04112004.github.io
   - **TTL:** 3600

### **Namecheap**

1. Log in to Namecheap
2. Go to **Domain List** → Select domain
3. Click **Manage**
4. Go to **Advanced DNS**
5. Add/Edit host record:
   - **Type:** CNAME Record
   - **Host:** api
   - **Value:** hemant04112004.github.io
   - **TTL:** 3600

### **Route 53 (AWS)**

```powershell
# Using AWS CLI
aws route53 change-resource-record-sets \
  --hosted-zone-id YOUR_ZONE_ID \
  --change-batch '{
    "Changes": [{
      "Action": "CREATE",
      "ResourceRecordSet": {
        "Name": "api.yourdomain.com",
        "Type": "CNAME",
        "TTL": 300,
        "ResourceRecords": [{"Value": "hemant04112004.github.io"}]
      }
    }]
  }'
```

### **Cloudflare**

1. Log in to Cloudflare
2. Select your domain
3. Go to **DNS**
4. Add new record:
   - **Type:** CNAME
   - **Name:** api
   - **Target:** hemant04112004.github.io
   - **Proxy status:** DNS only (or Proxied)
   - **TTL:** Auto

### **BlueHost**

1. Log in to BlueHost
2. Go to **Domains** → **DNS Zone Editor**
3. Find your domain
4. Add/Update CNAME record:
   - **Name:** api.yourdomain.com
   - **Record Type:** CNAME
   - **Points to:** hemant04112004.github.io

---

## Troubleshooting

### ❌ "Domain is not properly configured"

**Causes & Solutions:**

1. **DNS not propagated yet**
   - Wait 24-48 hours
   - Use `nslookup` to verify DNS records

2. **Incorrect DNS record**
   - Verify the CNAME/A record is correct
   - Check for typos in domain or GitHub URL
   - Ensure TXT/MX records aren't conflicting

3. **GitHub Pages not seeing CNAME file**
   - Ensure `CNAME` file is in repository root
   - File should be exactly named `CNAME` (no extension)
   - Commit and push the file

**Fix:**

```powershell
# Verify CNAME file exists and is correct
cd c:\Users\Admin\Downloads\juspay_project
Get-Content CNAME

# Should output your domain, e.g.:
# api.yourdomain.com

# If not, create/update it
"api.yourdomain.com" | Out-File CNAME -Encoding UTF8

# Push changes
git add CNAME
git commit -m "Fix: Update CNAME configuration"
git push origin main
```

### ❌ "HTTPS is not available"

**Solutions:**

1. Wait 24 hours (Let's Encrypt takes time)
2. Remove and re-add custom domain in GitHub settings
3. Clear browser cache and try HTTPS URL directly
4. Check GitHub Pages status: https://www.githubstatus.com/

### ❌ "Domain points to wrong site"

1. Verify you're using the correct GitHub username in CNAME:
   - Should be: `hemant04112004.github.io`
   - Check your actual GitHub username

2. Verify DNS record points to GitHub:
   ```powershell
   nslookup api.yourdomain.com
   # Should show: hemant04112004.github.io
   ```

### ❌ "Getting SSL certificate error"

1. Ensure you're using HTTPS: `https://api.yourdomain.com`
2. DNS must be propagated first
3. Try from different network/browser
4. Clear SSL cache

---

## Advanced Setup: www and Apex Domain

If you want both `yourdomain.com` and `www.yourdomain.com` to work:

**Option 1: Use www (Simpler)**

DNS Records:
```
CNAME  www  →  hemant04112004.github.io
A      @    →  185.199.108.153
AAAA   @    →  2606:50c0:8000::153
```

GitHub Pages: `www.yourdomain.com`

Users can access via:
- `https://www.yourdomain.com` ✅
- `https://yourdomain.com` (may redirect to www)

**Option 2: Use Apex Domain (More Complex)**

DNS Records:
```
A      @    →  185.199.108.153
A      @    →  185.199.109.153
A      @    →  185.199.110.153
A      @    →  185.199.111.153
AAAA   @    →  2606:50c0:8000::153
AAAA   @    →  2606:50c0:8001::153
AAAA   @    →  2606:50c0:8002::153
AAAA   @    →  2606:50c0:8003::153
CNAME  www  →  yourdomain.com
```

GitHub Pages: `yourdomain.com`

---

## After Setup: Next Steps

1. **Share your custom domain:**
   - In resume: "Wallet API Documentation: https://api.yourdomain.com"
   - In portfolio: Link to your custom domain
   - In interviews: "Visit my project at https://api.yourdomain.com"

2. **Monitor your site:**
   - Check GitHub status page
   - Monitor DNS records
   - Test HTTPS and HTTP redirect

3. **Optional: Add domain email:**
   - Set up email forwarding for your domain
   - Send from `hello@yourdomain.com`

4. **SEO (Optional):**
   - Add `robots.txt`
   - Add `sitemap.xml`
   - Submit to Google Search Console

---

## Quick Reference: DNS Records Needed

### For Subdomain (Recommended for Start)
```
api.yourdomain.com

Record:   CNAME
Name:     api
Value:    hemant04112004.github.io
TTL:      3600
```

### For Apex Domain (yourdomain.com)
```
yourdomain.com

Records:  4x A + 4x AAAA
A:        185.199.108.153, 185.199.109.153, 185.199.110.153, 185.199.111.153
AAAA:     2606:50c0:8000::153, 2606:50c0:8001::153, 2606:50c0:8002::153, 2606:50c0:8003::153
```

### Optional: www Redirect
```
www.yourdomain.com

Record:   CNAME
Name:     www
Value:    yourdomain.com (or hemant04112004.github.io)
TTL:      3600
```

---

## Cost & Timeline

| Step | Time | Cost |
|------|------|------|
| Get domain | Instant | $10-15/year |
| Configure DNS | 5 min | Free |
| GitHub Pages setup | 5 min | Free |
| DNS propagation | 24-48 hours | - |
| HTTPS activation | 5-30 min | Free |
| **Total** | **~24-48 hours** | **$10-15/year** |

---

## Popular Domain Registrars

| Registrar | Price | Support | Best For |
|-----------|-------|---------|----------|
| **Namecheap** | $8-12/yr | ⭐⭐⭐⭐ | Cheap, reliable |
| **GoDaddy** | $10-15/yr | ⭐⭐⭐ | Popular, easy UI |
| **Google Domains** | $12/yr | ⭐⭐⭐⭐ | Clean UI, Google integration |
| **Route 53** | $0.50/mo | ⭐⭐⭐⭐ | AWS integration |
| **Cloudflare** | Free-$20/yr | ⭐⭐⭐⭐⭐ | Advanced features, fast DNS |

---

## Example: Complete Setup for `walletapi.dev`

### Step 1: Buy Domain
- Go to Namecheap → Search `walletapi.dev` → Buy ($10/yr)

### Step 2: DNS Configuration (at Namecheap)
```
Type:  CNAME
Host:  @  (or leave blank)
Value: hemant04112004.github.io
TTL:   3600
```

### Step 3: GitHub CNAME File
```powershell
cd c:\Users\Admin\Downloads\juspay_project
"walletapi.dev" | Out-File CNAME -Encoding UTF8
git add CNAME
git commit -m "docs: Configure custom domain"
git push
```

### Step 4: GitHub Settings
- Go to repository Settings → Pages
- Custom domain: `walletapi.dev`
- Click Save
- Check "Enforce HTTPS" after 5 minutes

### Step 5: Verify
```powershell
nslookup walletapi.dev
# Should return GitHub's IP

# Test website (after 24-48 hours)
Start-Process "https://walletapi.dev"
```

---

**Your custom domain is now ready!** 🎉

Questions? Check GitHub's official guide: https://docs.github.com/en/pages/configuring-a-custom-domain-for-your-github-pages-site
