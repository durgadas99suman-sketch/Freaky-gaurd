# FreakyGuard — Android Meme Protection App

FreakyGuard is a strictly on-device, humorous keyword-detection Android application built with Kotlin, Jetpack Compose, and a custom `InputMethodService` keyboard. It catches flagged search terms locally, fires a lightning-and-flash meme intervention, and sends the user to an exaggerated "Caught in 4K" apology screen—without internet access, hidden surveillance, or third-party keyboard monitoring claims.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The architectural plan below incorporates all four product decisions confirmed during clarification and stays 100% compliant with Android background launch, keyboard privacy, and Play permission guidelines.

- **Confirmed Decision 1 — Preloaded Editable Keywords**: Ships with a starter pack of common adult/NSFW search terms seeded locally on first launch; users can toggle, add, edit, or remove any keyword anytime.
- **Confirmed Decision 2 — Optional System Flash Overlay**: Requests optional *Display over other apps* (`SYSTEM_ALERT_WINDOW`) permission—clearly explained on the Permissions screen—to fire an instant full-screen white flash directly over the active keyboard/browser, with automatic fallback to an in-app white flash inside the Punishment screen if not granted.
- **Confirmed Decision 3 — Full QWERTY Keyboard**: Custom `InputMethodService` provides a responsive dark-themed QWERTY layout with Shift/Caps, `?123` symbols & numbers layer, Space, Backspace, Enter/Search action, haptic feedback, and key-press popups, while strictly skipping all password and sensitive input fields.
- **Confirmed Decision 4 — Clean Streak & Strike Counter**: The Guard dashboard displays a live *Clean Streak* timer alongside a *Total Strikes* counter and recent detections, adding humorous progression without cluttering the classic punishment flow.

---

## 1. Overview & Core Concept

- **What It Does**: Provides a real, usable custom Android keyboard (`FreakyGuard Keyboard`) that scans locally typed words in real time against a user-configurable keyword list. When a match occurs (outside of password/sensitive fields), FreakyGuard triggers a dramatic sequence: plays the user's bundled lightning strike audio, flashes the screen white, posts a `"YOU FREAKY AHH!!!"` notification, and routes the user to the Punishment screen where they must submit `"I'll behave"` before returning to their previous app.
- **Target Audience**: Users looking for a funny, self-imposed meme accountability app—and friends pranking or challenging each other with a genuinely functional Android keyboard guard.
- **Key Value & Boundaries**: Transparent, local-only protection ("The internet's least forgiving bodyguard" by Suman). Explicitly states it only inspects text typed through the FreakyGuard keyboard itself (never Gboard or other keyboards) and never uploads, shares, or stores raw typed sentences.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **First Launch & Onboarding Checklist**:
   - User lands on the **Guard** dashboard showing setup readiness steps: (1) Enable FreakyGuard Keyboard in Android Settings, (2) Switch active keyboard to FreakyGuard, (3) Grant Notification permission (Android 13+), and (4) Optional Screen Flash Overlay permission.
   - Users can tap **"Test Detection"** anytime—even before switching keyboards—to experience the full lightning sound, white flash, notification, and Punishment screen.
2. **Typing & Real-Time Local Detection**:
   - While typing in any search bar or text box using **FreakyGuard Keyboard**, an unobtrusive top guard strip indicates `GUARD ARMED` (amber dot) or `SHIELDED FIELD` (when a password/sensitive input type is detected and scanning is bypassed).
   - Typing a flagged keyword triggers the 4-step Detection Sequence:
     1. **Lightning Audio**: Plays the bundled `lightning_strike` MP3 via `MediaPlayer` with transient audio focus and user-configured volume.
     2. **White Flash**: Displays a brief (~350 ms) full-screen white flash via overlay window (if permitted) and/or Punishment activity entrance.
     3. **Meme Notification**: Posts a high-priority `"YOU FREAKY AHH!!!"` / `"CAUGHT IN 4K 💀"` notification with a tap/full-screen action.
     4. **Foreground Intervention**: Launches the Punishment screen when allowed by Android's background launch rules (e.g., when overlay permission or foreground eligibility applies); otherwise, the high-priority notification immediately opens it on tap.
3. **Punishment & Apology Flow**:
   - Opens with an intense white-to-obsidian flash reveal, animated Canvas lightning bolts, `"YOU FREAKY AHH!!!"` headline, and `"CAUGHT IN 4K 💀"` badge.
   - Displays FreakyGuard's own apology text field prefilled with `"I'll behave"` (never modifying any external app's text box).
   - Tapping the oversized **"I'LL BEHAVE ✓"** button locks in the apology, reveals `"Good. We are watching. 💀"`, marks the strike as apologized in local history, resets the Clean Streak timer, and offers a **"Return to Previous App"** button.
4. **Management & Transparency**:
   - **Keywords Tab**: Toggle individual preloaded keywords, add custom words/phrases, delete entries, or restore defaults.
   - **History Tab**: View timestamped strike events (keyword label + apologized status only, never full typed queries) and clear all history with confirmation.
   - **Settings & Info Tab**: Toggle protection on/off, toggle sound & adjust volume slider with audio preview, open the **Permission Explanation** page, and read the **Privacy & About** page.

### Visual Identity & Theme

- **Aesthetic Direction**: **High-Voltage Tactical Meme Guard** — sleek dark obsidian hardware paired with blinding electric orange and lightning amber accents, bold poster typography, and crisp Material 3 surface layering.
- **Color Palette & Tokens**:
  - `background`: Deep Obsidian (`#0A0A0E`)
  - `surface` / `surfaceVariant`: Smoked Slate (`#14141B` / `#1D1D28`)
  - `primary`: Electric Orange (`#FF6D00`) with bright highlight (`#FF9100`)
  - `secondary`: Lightning Amber (`#FFC400`)
  - `error`: Caught-in-4K Crimson (`#FF3B30`)
  - `onBackground` / `onSurface`: Crisp Chalk (`#F5F5FA`) and Muted Steel (`#9B9BA8`)
- **Typography & Hierarchy**:
  - **Display / Headlines**: *Space Grotesk* (bold, high-impact geometric headlines for `"YOU FREAKY AHH!!!"`, streak counters, and section titles).
  - **Body / Controls**: *Plus Jakarta Sans* (clean, legible readability for settings, permission explanations, and privacy copy).
  - **Technical / Badges**: *JetBrains Mono* (streak timers, keyword chips, and status indicators).
- **Component Styling & Motion**:
  - Custom Canvas lightning bolt hero banner and subtle radial amber glow behind the Guard Shield.
  - Spring-driven pulse animations on the armed shield, haptic key feedback on the custom keyboard, and crisp white flash alpha-decay animation on detection.
  - Full `enableEdgeToEdge()` and `WindowInsets` support across phone and tablet layouts (`NavigationBar` on compact screens, `NavigationRail` on expanded screens).

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Local-Only Room Storage (Zero Internet Permission)**
  - *Chosen Approach*: Store flagged keywords, detection history (matched keyword label + timestamp + apology flag), and streak/strike stats in a local Room database paired with DataStore/SharedPreferences for instantaneous keyboard-service flag reads. Omit `INTERNET` permission completely from the manifest.
  - *Why*: Directly fulfills the strict privacy guarantee—no typed text or history can ever leave the device, and keyword lookup remains instant offline.
  - *Alternatives Considered*: Cloud sync via Firestore (rejected because privacy rules forbid uploading user data and require zero unnecessary internet permissions).

- **Decision 2 — Android-Compliant Foreground Launch & Dual-Path White Flash**
  - *Chosen Approach*: When a keyword is detected inside `InputMethodService`, play the bundled lightning MP3 immediately, flash via `WindowManager` overlay if `SYSTEM_ALERT_WINDOW` is granted, always post a high-priority notification with a `PendingIntent` + `FullScreenIntent`, and attempt `startActivity` only under Android-supported conditions (fallback gracefully to the notification if restricted on Android 10–15+). Always replay a crisp white-flash entrance inside the Punishment screen itself.
  - *Why*: Guarantees reliable operation across all Android versions without violating background activity launch restrictions or forcing mandatory restricted permissions.
  - *Alternatives Considered*: Unconditional background activity launching or force-stopping other apps (rejected as unsupported and policy-violating on modern Android).

- **Decision 3 — In-Memory Rolling Word Buffer with Strict Password Exclusion**
  - *Chosen Approach*: Keep a small volatile character buffer in the `InputMethodService` for the active word/phrase only, clear it on delimiters (`Space`, `Enter`), field focus changes, or deletion, and completely disable buffering/matching whenever `EditorInfo.inputType` indicates password, PIN, or hidden input.
  - *Why*: Ensures zero typed text is logged to disk and sensitive credentials are never inspected.
  - *Alternatives Considered*: Full-session sentence caching (rejected due to privacy footprint).

---

## 4. Technical Architecture & Data Strategy *(Technical Reference)*

### Architecture & Component Diagram

```
┌───────────────────────────────────────────────────────────────────────────┐
│                         FREAKYGUARD ANDROID APP                           │
├─────────────────────────────┬─────────────────────────────────────────────┤
│  SYSTEM / SERVICE LAYER     │  UI LAYER (JETPACK COMPOSE + MATERIAL 3)    │
│                             │                                             │
│  ┌───────────────────────┐  │  ┌───────────────────────────────────────┐  │
│  │ FreakyGuardImeService │  │  │ MainActivity (Adaptive Nav Shell)     │  │
│  │ (InputMethodService)  │  │  │  ├─ GuardScreen (Status, Streak, Test)│  │
│  │  - QWERTY + Symbols   │  │  │  ├─ KeywordsScreen (Starter + Custom) │  │
│  │  - Password Bypass    │  │  │  ├─ HistoryScreen (Strikes & Clear)   │  │
│  │  - Local Word Matcher │  │  │  └─ SettingsScreen (+ Permissions,    │  │
│  └──────────┬────────────┘  │  │                     Privacy Pages)    │  │
│             │ triggers      │  └──────────────────┬────────────────────┘  │
│             ▼               │                     │ Test Detection        │
│  ┌───────────────────────┐  │                     ▼                       │
│  │ DetectionOrchestrator │◄─┴─────────────────────┘                       │
│  │  1. LightningAudio    │     plays res/raw/lightning_strike.mp3         │
│  │  2. FlashOverlayMgr   │     optional WindowManager white flash         │
│  │  3. MemeNotifier      │     "YOU FREAKY AHH!!!" notification + intent  │
│  │  4. PunishmentLaunch  │─────► ┌─────────────────────────────────────┐  │
│  └──────────┬────────────┘       │ PunishmentActivity                  │  │
│             │ logs strike        │  - In-App White Flash Reveal        │  │
│             ▼                    │  - "YOU FREAKY AHH!!!" / "CAUGHT..."  │  │
│  ┌───────────────────────┐       │  - Local "I'll behave" TextField    │  │
│  │ GuardRepository       │       │  - "I'LL BEHAVE ✓" -> Return Flow   │  │
│  │  ├─ Room DB (DAOs)    │◄──────┤                                     │  │
│  │  │   ├─ KeywordEntity │       └─────────────────────────────────────┘  │
│  │  │   └─ StrikeEntity  │                                                │
│  │  └─ GuardPreferences  │  (Protection toggle, Sound, Volume, Streak)    │
│  └───────────────────────┘                                                │
└───────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

- **Flagged Keyword (`KeywordEntity`)**: `id`, normalized `term`, `isEnabled`, `isDefaultStarter`, `createdAt`. Seeded once on database creation with a curated starter list; exposed via reactive `Flow<List<KeywordEntity>>`.
- **Detection Event (`StrikeEntity`)**: `id`, `matchedKeyword` (stores only the matched rule label, never raw surrounding input), `timestamp`, `apologized` boolean. Exposed via reactive `Flow<List<StrikeEntity>>`.
- **Preferences (`GuardPreferences`)**: `isProtectionEnabled`, `isSoundEnabled`, `soundVolume` (`0.0f`–`1.0f`), `lastStrikeTimestamp` (used to compute the live Clean Streak), and `totalStrikes`.
- **ViewModel UI States**: Sealed/structured state flows for Guard Dashboard (keyboard enabled/selected status, permission flags, streak & strikes), Keywords list & filter, History list, and Settings/Sound preview.

### Interactive Component & State Mapping

- **FreakyGuard Keyboard**: Handles printable keys, Shift (single-tap/caps lock), `?123` symbols toggle, Backspace (repeatable), Space, and IME action (`SEARCH`/`GO`/`SEND`/`DONE`), updating the `InputConnection` cleanly while running `LocalKeywordDetector` on non-sensitive fields.
- **Detection Orchestrator**: Deduplicates rapid triggers with a brief cooldown window, acquires `AudioManager` transient ducking focus before playing `res/raw/lightning_strike.mp3` via `MediaPlayer` at the configured volume, invokes `FlashOverlayManager` if overlay permission is granted, dispatches the notification channel alert, and launches `PunishmentActivity` safely.
- **Punishment Activity**: Plays the entrance flash + lightning graphics, renders the isolated `"I'll behave"` apology input, locks in `"Good. We are watching. 💀"` upon button press while marking the strike apologized in Room, and finishes cleanly so Android returns the user to their previous app.
- **Setup & Permissions / Privacy Screens**: Live-checks `InputMethodManager` enabled/active status, `POST_NOTIFICATIONS` runtime permission, and `Settings.canDrawOverlays`, opening exact system settings screens when tapped and transparently documenting all limitations.
