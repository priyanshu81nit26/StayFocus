# 🛡️ Content Guard - Chrome Extension

A Chrome extension designed to protect children and youth from vulgar/inappropriate content by adding friction (puzzles + reflection) before accessing blocked sites.

## How It Works

```
User visits blocked site
        |
        v

┌────────────────────┐──── Fail 3 times ──── 🔒 30-min LOCKOUT
│ 3 Math Puzzles     │                         (all browsing frozen)
│ (must solve all)   │
└────────────────────┘
        |
       Pass
        v

┌────────────────────┐──── "No, go back" ──── ✅ Praised for
│ 3 Reflection       │                         good choice
│ Questions          │
│ "Do you really     │
│ want to do this?"  │
└────────────────────┘
        |
     "Yes" x3
        v

┌────────────────────┐
│ 10-minute access   │
│ pass granted       │
└────────────────────┘
...
```

## Features

- **Blocked Sites List** — Add any domain to restrict access
- **Puzzle Challenge** — 3 randomized math puzzles (addition, subtraction, multiplication, sequences, word problems)
- **Reflection Questions** — 3 thought-provoking questions to discourage access
- **30-Minute Lockout** — Failed puzzles freeze all browsing for 30 minutes
- **Incognito Protection** — Blocks incognito browsing when enabled
- **30-Day Removal Cooldown** — Sites can only be removed from blocklist after 30 days
- **Session Passes** — Solving challenges grants a 10-minute window

## Installation

1. **Generate Icons** (optional):
   - Open `icons/generate-icons.html` in Chrome
   - Right-click each canvas → "Save image as..."
   - Save as `icon16.png`, `icon48.png`, `icon128.png` in the `icons/` folder

2. **Load Extension**:
   - Open Chrome and go to `chrome://extensions/`
   - Enable **Developer mode** (toggle in top-right)
   - Click **Load unpacked**
   - Select this folder (`chromeex`)

3. **Enable Incognito** (recommended):
   - On `chrome://extensions/`, find Content Guard
   - Click **Details**
   - Enable **Allow in Incognito**

## Usage

1. Click the extension icon in Chrome toolbar
2. Go to **Sites** tab → add domains to block (e.g., `example.com`)
3. Try visiting that site → you'll face the puzzle challenge
4. Failed attempts trigger a 30-minute lockout

## File Structure

```
chromeex/
├── manifest.json          # Extension configuration
├── background.js          # Service worker (core logic)
├── challenge/
│   ├── challenge.html     # Puzzle + confirmation UI
│   └── challenge.js       # Puzzle generation & validation
├── lockout/
│   └── lockout.html       # 30-minute lockout screen
├── popup/
│   ├── popup.html         # Extension popup (site management)
│   └── popup.js           # Popup logic
├── styles/
│   └── common.css         # Shared styles
├── icons/
│   ├── generate-icons.html # Icon generator tool
│   └── create-icons.js
└── README.md
```

## Limitations

- Cannot prevent Chrome from opening incognito windows at the OS level; can only intercept if extension is enabled in incognito mode
- Determined users could disable the extension from `chrome://extensions/` — for stronger protection, consider Chrome Enterprise policies or parental control software alongside this extension
- The 30-day cooldown is stored locally and could be reset by clearing extension data

## For Stronger Protection

Pair this extension with:
- **Chrome Enterprise policies** to prevent extension removal
- **OS-level parental controls** (Windows Family Safety, etc.)
- **Router-level DNS filtering** (OpenDNS, CleanBrowsing)