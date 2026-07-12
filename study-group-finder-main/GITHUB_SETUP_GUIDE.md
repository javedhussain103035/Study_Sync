# GitHub Upload Guide for Study Group Finder

## Step 1: Create a Repository on GitHub

1. Go to [GitHub](https://github.com)
2. Click the "+" icon in the top right corner
3. Select "New repository"
4. Fill in the details:
   - **Repository name**: `study-group-finder`
   - **Description**: "A platform to help students find and join study groups"
   - **Visibility**: Choose Public or Private
   - **DO NOT** initialize with README, .gitignore, or license (we already have these)
5. Click "Create repository"

## Step 2: Initialize Git in Your Project (if not already done)

Open your terminal and navigate to your project directory:

```bash
cd /path/to/your/study-group-finder
```

Initialize Git (skip if already initialized):

```bash
git init
```

## Step 3: Add the Files to Git

```bash
# Add all files to staging
git add .

# Or add files selectively
git add README.md .gitignore
git add src/
git add package.json
# ... etc
```

## Step 4: Make Your First Commit

```bash
git commit -m "Initial commit: Study Group Finder project"
```

## Step 5: Connect to GitHub Repository

Replace `YOUR_USERNAME` with your actual GitHub username:

```bash
git remote add origin https://github.com/YOUR_USERNAME/study-group-finder.git
```

To verify the remote was added:

```bash
git remote -v
```

## Step 6: Push to GitHub

For the first push:

```bash
git branch -M main
git push -u origin main
```

**Note**: If you're using an older Git version, the default branch might be `master` instead of `main`. Adjust accordingly.

## Step 7: Verify Upload

1. Go to your GitHub repository: `https://github.com/YOUR_USERNAME/study-group-finder`
2. You should see all your files uploaded!

---

## Future Updates

After the initial setup, whenever you make changes:

```bash
# Check what files have changed
git status

# Add changed files
git add .

# Commit with a descriptive message
git commit -m "Add feature: group chat functionality"

# Push to GitHub
git push
```

---

## Troubleshooting

### Authentication Issues

If you encounter authentication errors, you may need to use a Personal Access Token:

1. Go to GitHub Settings → Developer settings → Personal access tokens
2. Generate a new token with `repo` scope
3. Use the token as your password when pushing

Or set up SSH keys:

```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
# Follow the prompts
# Add the SSH key to your GitHub account
```

### Branch Name Issues

If your default branch is `master` instead of `main`:

```bash
git branch -M main
```

Or work with `master`:

```bash
git push -u origin master
```

### Large Files

If you have large files (>100MB), consider using Git LFS:

```bash
git lfs install
git lfs track "*.psd"  # example for large files
git add .gitattributes
```

---

## Optional: Add More Documentation

Consider adding these files to your repository:

- **LICENSE**: Choose a license (MIT, Apache, GPL, etc.)
- **CONTRIBUTING.md**: Guidelines for contributors
- **.env.example**: Template for environment variables
- **CHANGELOG.md**: Track version changes

---

## Quick Reference

```bash
# Clone your repo (for others or on a new machine)
git clone https://github.com/YOUR_USERNAME/study-group-finder.git

# Check status
git status

# Add all changes
git add .

# Commit
git commit -m "Your message"

# Push
git push

# Pull latest changes
git pull

# Create a new branch
git checkout -b feature-name

# Switch branches
git checkout main

# Merge branch
git merge feature-name
```

---

**Congratulations! Your Study Group Finder is now on GitHub! 🎉**
