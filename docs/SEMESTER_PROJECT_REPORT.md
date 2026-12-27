# YaadFlow: An Offline-First Bilingual Spaced-Repetition Mobile Learning System Powered by FSRS-5

**Technical Report — IEEE Format (IT-603 Semester Project / Complex Computing Problem)**  
**Author / Roll No:** `2023-uam-4635`  
**Department:** Department of AI & Data Science, Faculty of Computing  
**Institution:** MNS University of Agriculture, Multan  
**Course:** IT-603 Mobile Application Development (Fall 2026)

---

## Abstract
Conventional student flashcard prototypes typically suffer from poor retention efficacy, ephemeral in-memory state, English-only layouts, and cluttered user interfaces. This report presents **YaadFlow (یاد فلو)**, a production-oriented, offline-first Android flashcard learning application engineered with Kotlin, Jetpack Compose, Material 3, relational SQLite storage, and the **FSRS-5 (Free Spaced Repetition Scheduler v5)** cognitive memory model. To support Pakistani university learners and low-resource devices, YaadFlow provides full bilingual **English (LTR) ↔ Urdu (RTL)** rendering, offline Android `TextToSpeech` pronunciation, three active-recall modes (3D perspective flip, cloze deletion, and dynamic same-deck MCQ quiz), custom `Canvas` learning telemetry (28-day heatmap, 7-day forecast, and forgetting-curve plotter), `WorkManager` daily reminders, and `AndroidKeyStore` AES-256-GCM backup encryption. Both **FSRS-5** and classic **SM-2** are implemented behind a unified interface for empirical side-by-side comparison. The resulting system operates completely offline, avoids heavy third-party dependencies to preserve low-end device compatibility, and passes automated JUnit unit tests and GitHub Actions CI verification.

**Keywords—** *Active Recall, Spaced Repetition, FSRS-5, SM-2, Jetpack Compose, Offline-First Android, Urdu RTL, Mobile Learning, OWASP MASVS.*

---

## I. Introduction and Problem Statement
University students memorizing technical CS/Data Science terminology and bilingual academic vocabulary frequently rely on passive re-reading or simplistic flashcard tools that lack adaptive scheduling. In South Punjab and similar academic environments, learners also face intermittent mobile connectivity, budget Android devices (2–4 GB RAM), late-night study glare, and a scarcity of polished Urdu-English (RTL/LTR) educational tools.

### Core Problems Addressed
1. **Inefficient Review Scheduling:** Manual next/previous decks treat easy and forgotten concepts identically, wasting study time.
2. **Lack of Offline Durability:** Starter prototypes lose bookmarks, counters, and review history on process termination.
3. **Poor Bilingual & Accessibility Support:** Mixed Urdu/English strings break punctuation direction without explicit BiDi handling (`TextDirection.Content`) and RTL mirroring.
4. **High Friction & Poor UI Ergonomics:** Utilitarian layouts place grading buttons outside the natural mobile thumb zone and offer no feedback loops to sustain daily habits.

---

## II. Stakeholder Analysis and Requirements

### A. Stakeholders
| Stakeholder | Primary Needs | Design Response in YaadFlow |
|---|---|---|
| **University Students** | Fast active recall, bilingual EN/UR cues, streaks, dark mode for night study | 3D flip + Cloze + MCQ, instant EN/UR toggle, OLED Dark theme, daily goal ring |
| **Course Instructors / Evaluators** | Rigorous engineering, documented trade-offs, automated tests, CI evidence | FSRS-5 vs SM-2 lab, normalized SQLite + migration, JUnit + UI tests, MASVS controls |
| **Low-End Device Users** | Small APK size, smooth 60 fps animations, offline reliability | Zero `material-icons-extended` bloat, SQLite WAL-safe local queries, native TTS |
| **Privacy-Conscious Learners** | No mandatory cloud login, encrypted backups | 100% local-first, `allowBackup="false"`, cleartext blocked, Keystore AES-256-GCM |

### B. Functional Requirements (FR)
- **FR-1:** Pre-seeded bilingual deck library with custom Deck & Card CRUD (`Create`, `Read`, `Update/Bookmark`, `Delete`).
- **FR-2:** Adaptive spaced-repetition scheduling using **FSRS-5** (`Again`, `Hard`, `Good`, `Easy`) with live interval previews and **SM-2** switchability.
- **FR-3:** Three active-recall study modes: 3D Flip Card, Cloze Deletion (`{{c1::term}}`), and Dynamic 4-Option MCQ Quiz (same-deck distractors).
- **FR-4:** Undo stack reverting both UI state and SQLite `review_logs` / `sync_queue` transactionally.
- **FR-5:** Full bilingual English (LTR) / Urdu (RTL) interface mirroring and offline TTS speech synthesis (`en-US`, `ur-PK`).
- **FR-6:** Analytics dashboard with 28-day activity heatmap, 7-day due forecast, forgetting curve, and deck mastery breakdown.
- **FR-7:** Offline JSON backup export via Android Share Intent and daily `WorkManager` reminder notifications.

### C. Non-Functional Requirements (NFR)
- **NFR-1 Offline-First:** 100% core functionality with zero network dependency.
- **NFR-2 Performance:** GPU-accelerated `graphicsLayer` flips; database I/O strictly on `Dispatchers.IO`.
- **NFR-3 Footprint:** Lean dependency graph avoiding heavy icon/ORM codegen bloat.
- **NFR-4 Security:** OWASP MASVS baseline — no cleartext HTTP, disabled auto-backup, hardware-backed AES-256-GCM.
- **NFR-5 Maintainability:** Layered MVVM / UDF architecture with deterministic, unit-testable schedulers.

---

## III. Related Work and Research Synthesis

| Product / Model | Strengths | Gaps / Lessons Applied to YaadFlow |
|---|---|---|
| **Anki (Classic)** | Gold-standard SRS (now supports FSRS), powerful customizability | Steep learning curve, dated mobile ergonomics → *YaadFlow adopts FSRS-5 inside a calm, modern Material 3 UI* |
| **Quizlet** | Approachable multi-mode learning (flashcards + quiz) | Paywalls & cloud reliance → *YaadFlow keeps flip, cloze, and smart MCQ 100% offline and free* |
| **RemNote** | Cloze deletion & structured knowledge organization | Heavy web-wrapper footprint → *YaadFlow implements native Kotlin `{{c1::...}}` parsing with zero overhead* |
| **Duolingo** | Habit loops, bite-sized progress bars, streaks, dopamine feedback | Aggressive loss aversion & online dependency → *YaadFlow uses gentle opt-in streaks, XP, and daily goal rings* |
| **SM-2 (1987)** | Simple 3-variable heuristic (`reps`, `interval`, `EF`) | Vulnerable to "ease factor hell" (stuck at 1.3), lacks retention tuning → *Included strictly as comparative baseline* |
| **FSRS-5 (2024–2025)** | Cognitive DSR power-law model (19 weights), ~20–30% fewer reviews at same retention | Requires careful math & same-day short-term stability handling → *Implemented verbatim and unit-tested* |

---

## IV. Mathematical Foundation: FSRS-5 Scheduler

YaadFlow implements the official **19-parameter FSRS-5 model** ($w_0 \dots w_{18}$) based on the **DSR (Difficulty, Stability, Retrievability)** memory framework:

1. **Power-Law Forgetting Curve (Retrievability $R$):**
   $$R(t, S) = \left(1 + \frac{19}{81} \cdot \frac{t}{S}\right)^{-0.5}$$
   By design, when elapsed days $t = S$, recall probability evaluates to exactly $R(S, S) = 0.90$ (90%).

2. **Optimal Next Interval for Desired Retention $r$:**
   $$I(S, r) = \frac{S}{19/81} \cdot \left(r^{-2} - 1\right)$$

3. **Initial Difficulty & Stability (New Card, Grade $G \in \{1,2,3,4\}$):**
   $$D_0(G) = \text{clamp}\!\left(w_4 - e^{w_5 (G-1)} + 1,\; 1,\; 10\right), \quad S_0(G) = \max(0.1,\; w_{G-1})$$

4. **Mean-Reverting Difficulty Update:**
   $$D_{\text{next}} = \text{clamp}\!\left(w_7 \cdot D_0(4) + (1 - w_7)\cdot \left(D - w_6(G - 3)\cdot \frac{10 - D}{9}\right),\; 1,\; 10\right)$$

5. **Long-Term Recall Stability ($G \ge 2$), Lapse Stability ($G = 1$), and Short-Term Same-Day Stability:**
   Implemented verbatim in [`SpacedRepetition.kt`](../app/src/main/java/pk/edu/mnsuam/yaadflow/scheduler/SpacedRepetition.kt) including hard penalty ($w_{15}$), easy bonus ($w_{16}$), and same-day scaling ($w_{17}, w_{18}$).

---

## V. System Architecture and Data Layer

YaadFlow strictly enforces **Unidirectional Data Flow (UDF)** and separation of concerns:
- **UI Layer (`ui/screens`, `ui/components`, `ui/theme`):** Stateless Compose screens rendering `YaadFlowUiState` collected with `collectAsStateWithLifecycle()`.
- **State Layer (`YaadFlowViewModel`):** Orchestrates study queues, undo stack, search/filter state, scheduler previews, and settings mutations.
- **Domain Layer (`scheduler/`):** Pure Kotlin, zero-Android-dependency FSRS-5, SM-2, Cloze parser, and MCQ distractor generator.
- **Data Layer (`data/`):** `FlashcardRepository` dispatching all SQLite queries on `Dispatchers.IO`.

### Relational SQLite Schema (Version 2)
- `decks` (`id`, `title`, `title_ur`, `subtitle`, `accent_hex`, `icon_key`, `is_built_in`, `created_at_ms`)
- `cards` (`id`, `deck_id FK`, bilingual front/back/example, `phonetic`, `cloze_template`, `card_type`, `tags`, `is_saved`, FSRS state fields, SM-2 baseline fields, `sync_state`)
- `review_logs` (append-only telemetry: `rating`, `scheduler_used`, `elapsed_days`, `scheduled_days`, `stability_after`, `difficulty_after`, `duration_ms`, `reviewed_at_ms`, `sync_state`)
- `sync_queue` (outbox pattern added via **v1 → v2 migration** preserving existing user records)
- Indexes: `idx_cards_deck_due(deck_id, due_at_ms)` and `idx_logs_reviewed_at(reviewed_at_ms)`

---

## VI. Design Trade-offs and Alternatives Evaluated

| Decision Area | Chosen Approach | Alternative Evaluated | Rationale & Trade-off |
|---|---|---|---|
| **Scheduling Engine** | FSRS-5 (+ SM-2 toggle) | SM-2 only | Higher cognitive accuracy & user-tunable retention (80–97%); slightly more math, mitigated by 7 unit tests. |
| **Local Storage** | `SQLiteOpenHelper` (v1→v2) | Room / KSP | Zero annotation-processor build overhead, identical SQLite ACID guarantees & explicit SQL migration mastery; less compile-time query checking. |
| **Iconography** | Custom `ImageVector` (`YaadIcons`) | `material-icons-extended` | Saves several MB of APK size for low-end 2 GB RAM devices; requires maintaining a focused ~20-icon file. |
| **Charts** | Custom Compose `Canvas` | Third-party chart library | Exact theme/dark-mode cohesion, zero external deps, full control of forgetting-curve dash line & heatmap palette. |
| **Speech** | Native offline `TextToSpeech` | Cloud TTS API | Zero internet/API key needed, preserves privacy; Urdu voice quality depends on device voice-pack installation. |
| **Framework** | Native Kotlin + Jetpack Compose | Flutter starter | Matches IT-603 curriculum, direct `AndroidKeyStore`/`WorkManager` access, crisp native 3D GPU flips. |

---

## VII. Security, Privacy, and OWASP MASVS Controls
- **MASVS-STORAGE:** `android:allowBackup="false"` prevents silent cloud extraction; sensitive backups support **AndroidKeyStore AES-256-GCM** authenticated encryption (`BackupCipher.kt`).
- **MASVS-NETWORK:** `network_security_config.xml` sets `cleartextTrafficPermitted="false"`; app performs zero unintended outbound network calls.
- **MASVS-PLATFORM:** Runtime `POST_NOTIFICATIONS` permission check on Android 13+; `PendingIntent.FLAG_IMMUTABLE` enforced for reminder notifications.
- **MASVS-CODE:** Release builds enable R8 minification & resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`).

---

## VIII. Testing, Verification, and CI
- **Unit Tests (JUnit 4, pure JVM) — 14/14 PASSING (`0.144s`):**
  - `FsrsSchedulerTest` (7/7 passing, `0.030s`): forgetting curve $R(S,S)=0.90$, difficulty clamping $[1,10]$, $S_0$ exact weights, recall stability growth, lapse stability drop, monotonic desired-retention intervals, formatter boundaries.
  - `Sm2SchedulerTest` (2/2 passing, `0.004s`): `1d → 6d → EF` progression, ease-factor floor `1.3` under repeated failures.
  - `ClozeAndQuizTest` (3/3 passing, `0.096s`): `{{c1::...}}` extraction, MCQ unique 4-option guarantee, same-deck distractor priority.
  - `NsctCorpusTest` (2/2 passing, `0.014s`): verifies all 10 HEC NSCT Core Subjects + Part B AI Prompt-Writing deck (11 decks, 88 cards; 133 total cards across 16 decks), bilingual EN/UR completeness, `{{c1::...}}` markup, and `nsct` tag.
- **SQLite Migration:** Non-destructive `v1 → v2` (outbox `sync_queue` & `sync_state`) and `v2 → v3` (appends HEC NSCT 23 Jan decks without losing existing progress).
- **Instrumented UI Tests (`YaadFlowUiTest`):** Compiles cleanly (`compileDebugAndroidTestKotlin` PASSED); validates Today → Insights navigation, Study session flip reveal, and FSRS-5 grading controls via `createAndroidComposeRule<MainActivity>()`.
- **Measured Footprint:** Debug APK = `9.92 MB` (`10,406,342 B`); R8-shrunk unsigned Release APK = **`1.30 MB`** (`1,360,993 B`) — 74% below the 5 MB IT-603 constraint.
- **CI/CD:** GitHub Actions (`.github/workflows/android.yml`) executes `gradle testDebugUnitTest assembleDebug --no-daemon` on every push/PR to `main`.
- **Verification Limitation:** Automated emulator boot (`Medium_Phone_API_37.0`) was blocked by host free disk space (`C:` 3.52 GB, `H:` 1.33 GB); runtime visual screenshots and `connectedDebugAndroidTest` should be executed on a physical Android device or after freeing disk space.

---

## IX. Ethics, Sustainability, and Societal Impact
- **Educational Equity:** Completely free, offline-first bilingual Urdu/English design removes data-cost and language barriers for students in rural South Punjab.
- **Digital Well-being:** Calm editorial palette, OLED dark mode for reduced eye strain and power draw, and gentle streak messaging avoid manipulative dark-pattern notifications.
- **Sustainability:** Compact native Kotlin APK and `battery-not-low` `WorkManager` constraints minimize battery and storage waste on older student smartphones.
- **Privacy:** Zero behavioral tracking, zero ads, zero third-party analytics SDKs.

---

## X. Limitations and Future Work
1. **Live Cloud Sync:** The `sync_queue` outbox table is ready; wiring it to a FastAPI/Firebase endpoint with last-write-wins/CRDT conflict resolution is the next milestone.
2. **On-Device FSRS Optimizer:** Personalized gradient fitting of $w_0 \dots w_{18}$ once a learner accumulates ≥ 500 `review_logs`.
3. **Image Occlusion & Voice Input:** Extending cards for anatomical/diagram occlusion and offline speech-to-text active recall.
4. **Urdu Nastaliq Font Bundling:** Adding subsetted *Noto Nastaliq Urdu* in `res/font/` for even richer Urdu typography.

---

## References
1. Open Spaced Repetition, *FSRS-5 Algorithm Specification*, https://github.com/open-spaced-repetition/fsrs4anki
2. P. Woźniak, *Optimization of learning (SM-2)*, SuperMemo World, 1987.
3. Google Android Developers, *Guide to App Architecture & Jetpack Compose*, https://developer.android.com/develop/ui/compose
4. OWASP Foundation, *Mobile Application Security Verification Standard (MASVS)*, https://mas.owasp.org/
5. MNSUAM, *IT-603 Mobile Application Development Laboratory Manual v2.0*, Oct. 2026.
