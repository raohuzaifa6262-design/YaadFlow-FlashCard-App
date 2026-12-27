# YaadFlow (یاد فلو) — Offline-First Spaced-Repetition Flashcard Learning App

**Course:** IT-603 Mobile Application Development (Semester Project / CCP)  
**Institution:** MNS University of Agriculture, Multan — Department of AI & Data Science (Faculty of Computing)  
**Program:** BS Data Science · Semester VII · Session 2023  
**Roll No:** `2023-uam-4635`  
**Package:** `pk.edu.mnsuam.yaadflow`  
**Version:** `1.0.0`

---

## Why YaadFlow Is Not a Basic Flashcard App

Most beginner flashcard apps hardcode 9 cards in memory, use a plain dropdown, have no persistence, and rely on manual clicking with no memory model. **YaadFlow** is engineered from the ground up as a **research-backed, offline-first cognitive learning platform**:

| Dimension | Starter / Basic Flashcard App | YaadFlow (Semester Project) |
|---|---|---|
| **Scheduling Engine** | Manual Next/Previous only | **FSRS-5** (19-parameter DSR power-law forgetting curve) + **SM-2** baseline toggle for live trade-off comparison |
| **Persistence** | In-memory arrays (lost on close) | Normalized **SQLite** (v1→v2 migration): `decks`, `cards`, `review_logs`, `sync_queue` outbox + JSON export |
| **Active Recall Modes** | Static tap reveal | **3D Perspective Flip** (gesture drag + spring physics + haptic feedback), **Cloze Deletion (`{{c1::...}}`)**, and **Dynamic 4-Option MCQ Quiz** (same-deck distractors) |
| **Bilingual & Accessibility** | Minimal text swap | Full **English (LTR) ↔ Urdu (RTL)** layout mirroring (`LocalLayoutDirection`), `values-ur/strings.xml`, `TextDirection.Content` BiDi safety, offline **Text-to-Speech** (`en-US` / `ur-PK`) |
| **Visual Design & UX** | Generic flat template | Bespoke **Warm Ivory Daylight + OLED Dark Slate** Material 3 design system, editorial typography, thumb-zone FSRS grade pills showing live next intervals (`1m`, `10m`, `4d`, `11d`) |
| **Analytics & Telemetry** | Simple integer counters | Custom Compose `Canvas` **Daily Goal Ring**, **28-Day Study Heatmap**, **7-Day Due Forecast**, **Power-Law Forgetting Curve**, and **FSRS-5 vs SM-2 Algorithm Lab** |
| **Background & Security** | None | **WorkManager** daily reminder (`battery-not-low`), **AndroidKeyStore AES-256-GCM** encryption self-test, `allowBackup="false"`, cleartext disabled (OWASP MASVS) |
| **Verification** | No tests | **JUnit 4 unit tests** (FSRS-5 math, SM-2 progression, Cloze/Quiz), **Compose UI tests**, and **GitHub Actions CI** |

---

## Architecture

```
app/src/main/java/pk/edu/mnsuam/yaadflow/
├── model/Models.kt                  # Immutable domain models, enums, analytics & settings DTOs
├── scheduler/
│   ├── SpacedRepetition.kt          # SpacedRepetitionScheduler interface, FSRS-5 (w0..w18) & SM-2
│   └── ClozeAndQuiz.kt              # Inline {{c1::...}} parser & smart same-deck MCQ generator
├── data/
│   ├── SeedCorpus.kt                # 5 core decks, 45 bilingual EN/UR cards + 13-day sample logs
│   ├── NsctCorpus.kt                # 10 HEC NSCT core subjects + Part B AI Prompting (88 EN/UR cards)
│   ├── YaadFlowDatabase.kt          # SQLiteOpenHelper (v1->v2->v3 migrations, 4 tables, indexes, JSON export)
│   ├── PreferencesStore.kt          # SharedPreferences for settings, streak/retention config & XP
│   └── FlashcardRepository.kt       # Offline-first repository on Dispatchers.IO + streak calculation
├── util/
│   ├── TtsManager.kt                # Offline Android TextToSpeech (EN + UR voice-pack detection)
│   ├── ReminderWorker.kt            # WorkManager 24h periodic reminder + Android 13+ notification channel
│   └── BackupCipher.kt              # Hardware-backed AndroidKeyStore AES-256-GCM encryption utility
├── ui/
│   ├── theme/YaadFlowTheme.kt       # Warm Ivory Daylight & True-OLED Dark Slate semantic tokens
│   ├── components/
│   │   ├── YaadFlowIcons.kt         # Lightweight custom ImageVector pack (replaces icons-extended)
│   │   └── Charts.kt                # Canvas DailyGoalRing, StudyHeatmap28, ForecastBarChart, ForgettingCurve
│   ├── viewmodel/YaadFlowViewModel.kt # Unidirectional Data Flow (StateFlow) + Undo stack
│   └── screens/
│       ├── TodayScreen.kt           # Priority Due Queue hero, goal ring, quick modes, deck summary
│       ├── StudyScreen.kt           # Fullscreen 3D flip, Cloze drill, MCQ quiz, FSRS rating bar, summary
│       ├── DecksScreen.kt           # Live search, filters, Deck detail FSRS metrics, Deck/Card CRUD
│       ├── InsightsScreen.kt        # KPIs, 28-day heatmap, 7-day forecast, curve, FSRS-5 vs SM-2 lab
│       └── SettingsScreen.kt        # Engine switch, retention slider, theme, EN/UR RTL, TTS, Keystore
└── MainActivity.kt                  # Edge-to-edge host, bottom nav, BackHandler, TTS lifecycle, permissions
```

---

## Pre-Seeded Bilingual Corpus (16 Decks · 133 Cards)

### General Academic & IT-603 Decks (5 Decks · 45 Cards)
1. **IT-603 Mobile Dev (10 cards)** — Compose, UDF, StateFlow, Offline-First, WorkManager, Keystore, RTL, `graphicsLayer`, SQLite migrations, OWASP MASVS.
2. **Data Science & AI (9 cards)** — FSRS DSR model, Stability, Active Recall, Overfitting, Precision/Recall, Gradient Descent, Self-Attention, Bayes' Theorem, Vector Embeddings.
3. **Daily English → Urdu (8 cards)** — Practical bilingual phrases with Urdu script, Roman Urdu phonetics, and example dialogues.
4. **Academic Vocabulary (8 cards)** — Research and viva vocabulary with IPA pronunciation, Urdu meanings, and usage sentences.
5. **Tech & Systems (10 cards)** — Algorithms, ACID, Idempotency, DB Indexes, AES-256-GCM, Outbox Pattern, Race Conditions, CI/CD, SemVer, LRU Cache.

### HEC NSCT — 23 Jan 2027 Preparation Decks (11 Decks · 88 Cards)
Aligned with the **Higher Education Commission (HEC) National Skill Competency Test (NSCT)** blueprint for 7th/8th-semester computing students (Part A Computing Core = 75% + Part B AI Prompt-Writing = 30 min, 300–600 words):
1. **NSCT · Problem Solving (20%)** — 8 cards
2. **NSCT · Programming & OOP (10%)** — 8 cards
3. **NSCT · DSA & Algorithms (10%)** — 10 cards
4. **NSCT · Databases & SQL (10%)** — 8 cards
5. **NSCT · Software Engineering (10%)** — 8 cards
6. **NSCT · Web Development (10%)** — 8 cards
7. **NSCT · Networks & Cloud (10%)** — 8 cards
8. **NSCT · AI, ML & Data (10%)** — 8 cards
9. **NSCT · Operating Systems (5%)** — 8 cards
10. **NSCT · Cyber Security (5%)** — 8 cards
11. **NSCT Part B · AI Prompting** — 6 cards (C1–C5 rubric & 5-block blueprint)

Every NSCT card includes bilingual English/Urdu front & back, worked example, `{{c1::...}}` cloze template, and `nsct` tag. Use the **HEC NSCT Exam • 23 Jan** countdown banner on Today or the **NSCT** filter chip in Decks to drill exam topics directly.

---

## Build, Run & Test Instructions

### Requirements
- Android Studio 2026.2+ (or JDK 17+)
- Gradle `9.3.1` · AGP `9.1.0` · Kotlin `2.2.10`
- Android SDK: `compileSdk = 36`, `targetSdk = 35`, `minSdk = 24`

### Run in Android Studio
1. Open this repository folder (`YaadFlow-FlashCard-App/`) in Android Studio.
2. Wait for Gradle sync to finish.
3. Choose an emulator or USB-debugging Android device and click **Run ▶**.

### Run Tests via CLI
```bash
gradle testDebugUnitTest assembleDebug --no-daemon
```

### Run Instrumented Compose UI Tests (device/emulator connected)
```bash
gradle connectedDebugAndroidTest --no-daemon
```

---

## Verified Build & Test Results
- **Unit Tests (`testDebugUnitTest`):** **14 / 14 passing** (0 failures, 0 errors, `0.144s` total)
  - `FsrsSchedulerTest`: 7/7 passing (`0.030s`)
  - `Sm2SchedulerTest`: 2/2 passing (`0.004s`)
  - `ClozeAndQuizTest`: 3/3 passing (`0.096s`)
  - `NsctCorpusTest`: 2/2 passing (`0.014s` — verifies all 11 NSCT decks, 133 total cards, EN/UR, Cloze, tags)
- **Compose UI Test Compilation (`compileDebugAndroidTestKotlin`):** **PASSED**
- **Debug APK (`assembleDebug`):** `9.92 MB` (`10,406,342 bytes`) — 0 compiler warnings
- **Release APK (`assembleRelease`, R8 minified & shrunk, unsigned):** **`1.30 MB`** (`1,360,993 bytes`) — 74% below the IT-603 5 MB budget
- **Emulator Screenshots Note:** The local `Medium_Phone_API_37.0` AVD could not start during automated capture due to low free disk space (`C:` 3.52 GB, `H:` 1.33 GB). Install `app-debug.apk` on a connected Android phone (e.g., Redmi Note 9S) or free ~5 GB disk space to capture screenshots into `screenshots/` and run `connectedDebugAndroidTest`.

---

## Documentation
- **[IEEE Technical Report](docs/SEMESTER_PROJECT_REPORT.md)** — Full research review, architecture, trade-off analysis (FSRS-5 vs SM-2, SQLite vs Room, custom vectors vs icons-extended), security, testing, and ethics.
- **[CCP Milestones, Risk Register & Viva Guide](docs/CCP_MILESTONES_AND_VIVA_GUIDE.md)** — Week 3–15 milestones, risk mitigation matrix, test plan, and viva preparation.

---

## References
1. Open Spaced Repetition — *FSRS-5 (Free Spaced Repetition Scheduler)* default 19-parameter model: https://github.com/open-spaced-repetition/fsrs4anki
2. SuperMemo SM-2 algorithm specification (Piotr Woźniak, 1987).
3. Android Developers — *Guide to App Architecture* & *Jetpack Compose*: https://developer.android.com/develop/ui/compose
4. OWASP Mobile Application Security Verification Standard (MASVS): https://mas.owasp.org/

## Academic Integrity & AI Assistance Disclosure
In accordance with the IT-603 Laboratory Manual (p. 6), architecture scaffolding, FSRS-5 Kotlin implementation, UI composition, unit test authoring, automated build verification, and technical documentation were assisted by an AI coding assistant (Antigravity). All formulas, code paths, security settings, and viva explanations should be reviewed and verified by the student prior to LMS submission.
