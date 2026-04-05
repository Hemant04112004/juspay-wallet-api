# GitHub Push Setup Guide

## Step 1: Create a GitHub Repository

1. Go to [GitHub.com](https://github.com)
2. Click **"New Repository"** (or the **+** icon)
3. Fill in the details:
   - **Repository name**: `juspay-wallet-api`
   - **Description**: `Production-ready Transaction/Wallet Management API built with Spring Boot 3.2, featuring JWT authentication, idempotent transactions, Docker deployment, and comprehensive documentation.`
   - **Visibility**: Public (for portfolio showcase)
   - **Add a README**: ❌ Uncheck (we already have one)
   - **Add .gitignore**: ❌ Uncheck (we already have one)
   - **Choose a license**: MIT License (recommended)

4. Click **"Create repository"**

---

## Step 2: Add Remote and Push to GitHub

Once your repository is created, GitHub will show you a URL. Run these commands in PowerShell:

```powershell
cd c:\Users\Admin\Downloads\juspay_project

# Add the remote (replace YOUR_USERNAME with your GitHub username)
git remote add origin https://github.com/YOUR_USERNAME/juspay-wallet-api.git

# Rename the branch to main
git branch -M main

# Push to GitHub
git push -u origin main
```

**Example** (if your GitHub username is "john-developer"):
```powershell
git remote add origin https://github.com/john-developer/juspay-wallet-api.git
git branch -M main
git push -u origin main
```

---

## Step 3: Enable GitHub Pages (for Documentation)

GitHub Pages will automatically host your markdown files as a website.

1. Go to your repository on GitHub
2. Click **Settings** (gear icon in top right)
3. Scroll down to **"Pages"** section
4. Under **"Source"**, select:
   - **Branch**: `main`
   - **Folder**: `/ (root)`
5. Click **"Save"**

Your documentation will be available at: `https://YOUR_USERNAME.github.io/juspay-wallet-api/`

---

## Step 4: Customize GitHub Pages (Optional)

Create a `docs/_config.yml` file for GitHub Pages customization:

```yaml
title: Juspay Wallet API
description: Production-ready Transaction/Wallet Management API
github:
  is_project_page: true
  zip_url: https://github.com/YOUR_USERNAME/juspay-wallet-api/archive/refs/heads/main.zip
  tar_url: https://github.com/YOUR_USERNAME/juspay-wallet-api/archive/refs/heads/main.tar.gz
theme: jekyll-theme-minimal
```

---

## Step 5: Update Git Author Information

Update the local Git config with your actual GitHub info:

```powershell
cd c:\Users\Admin\Downloads\juspay_project

# Set your GitHub email
git config user.email "your-github-email@example.com"

# Set your GitHub username
git config user.name "Your GitHub Username"

# Amend the initial commit
git commit --amend --author="Your Name <your-github-email@example.com>" --no-edit
git push -u origin main --force
```

---

## Step 6: Create Additional Branches (Optional)

For a professional workflow:

```powershell
# Create develop branch
git checkout -b develop
git push -u origin develop

# Create feature branches for future work
git checkout -b feature/add-caching
# ... make changes ...
# git push -u origin feature/add-caching
```

---

## Verification

After pushing, verify everything is on GitHub:

1. Visit `https://github.com/YOUR_USERNAME/juspay-wallet-api`
2. Check that all files are there
3. Check that GitHub Pages is enabled (look for "Pages" in Settings)
4. Visit the GitHub Pages URL to see your documentation

---

## Portfolio Links to Share

Once everything is set up, you can share these links:

- **GitHub Repository**: `https://github.com/YOUR_USERNAME/juspay-wallet-api`
- **Documentation Site**: `https://YOUR_USERNAME.github.io/juspay-wallet-api/`
- **Live API Docs**: Will be at `/api/swagger-ui.html` when deployed

---

## Adding SSH Keys (Optional, for Passwordless Auth)

Instead of entering your password each time, you can use SSH:

```powershell
# Check if you have SSH keys
type $env:USERPROFILE\.ssh\id_rsa.pub

# If not, generate them
ssh-keygen -t rsa -b 4096 -f $env:USERPROFILE\.ssh\id_rsa -N ""

# Copy the public key
type $env:USERPROFILE\.ssh\id_rsa.pub | clip

# Go to GitHub Settings > SSH and GPG keys > New SSH key
# Paste the key and save
```

Then use SSH URLs:
```powershell
git remote set-url origin git@github.com:YOUR_USERNAME/juspay-wallet-api.git
```

---

## Troubleshooting

### Authentication Issues
```powershell
# If you get authentication errors, use GitHub CLI
# Install: https://cli.github.com

# Login with GitHub
gh auth login

# Create repo directly
gh repo create juspay-wallet-api --public --source=. --remote=origin --push
```

### "Repository Not Found" Error
- Verify the URL matches exactly: `https://github.com/USERNAME/juspay-wallet-api.git`
- Make sure your GitHub repository exists (revisit step 1)
- Check your GitHub username is correct

### "Permission Denied" Error
- Your GitHub account lacks permissions
- Try using GitHub CLI instead (`gh auth login`)
- Or generate a Personal Access Token (GitHub Settings > Developer Settings > Personal Access Tokens)

---

## Next Steps After Pushing

1. ✅ Add repository to your resume
2. ✅ Share link in interviews: "Check out my Wallet API on GitHub"
3. ✅ During interviews, discuss:
   - Why you chose Spring Boot
   - How you handled concurrent transactions
   - Your testing strategy
   - DevOps approach (Docker, CI/CD)
   - Idempotency implementation
4. ✅ Keep it updated with improvements
5. ✅ Add issues/projects for future features

---

**Your project is ready to showcase!** 🚀
