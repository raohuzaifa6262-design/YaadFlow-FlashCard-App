# YaadFlow — CCP Milestones, Risk Register & Viva Guide

## 1. IT-603 Semester Project Milestones (Weeks 3–15)

| Week | Milestone | Weight | YaadFlow Evidence / Artifact |
|---|---|---|---|
| **3** | Proposal | 10% | Problem statement, bilingual student stakeholders, FSRS-5 research review, Git repo created |
| **6** | Design Review | 15% | UDF/MVVM architecture, SQLite 4-table schema + v1→v2 migration plan, Risk Register, Test Plan |
| **8** | Mid-Term Prototype | 20% | Working Compose UI (Today + Study 3D Flip + SQLite seed corpus + EN/UR RTL toggle) |
| **12** | Integration & Testing | 15% | Cloze & Quiz modes, Insights Canvas charts, WorkManager + Keystore AES-256-GCM, JUnit + CI |
| **15** | Final Demonstration | 40% | Live demo, IEEE Technical Report (`SEMESTER_PROJECT_REPORT.md`), README, verified screenshots, Viva |

---

## 2. Risk Register & Mitigation Matrix

| ID | Risk | Likelihood | Impact | Mitigation Implemented |
|---|---|---|---|---|
| R1 | Urdu TTS voice pack missing on user phone | High | Low | `TtsManager` checks `isLanguageAvailable(Locale("ur", "PK"))` and degrades gracefully with clear toast message |
| R2 | Mixed Urdu/English punctuation reverses | Medium | Medium | Explicit `LocalLayoutDirection` + `TextDirection.Content` on every bilingual text field |
| R3 | Losing user study progress on schema update | Low | High | SQLite `onUpgrade(oldVersion < 2)` adds `sync_state` + `sync_queue` without dropping `cards`/`decks` |
| R4 | Database work causing UI frame drops (jank) | Medium | High | Every SQLite call runs inside `withContext(Dispatchers.IO)` in `FlashcardRepository` |
| R5 | Accidental grading mistake during fast study | High | Low | Transactional `undoStack` restores exact previous FSRS card state and removes the `review_logs` + `sync_queue` row |
| R6 | Large APK bloat on 2 GB RAM devices | Medium | Medium | Custom ~20-icon `YaadIcons` vector pack instead of `material-icons-extended`; R8 shrink enabled |
| R7 | Unencrypted backup / secret leakage | Low | High | `allowBackup="false"`, cleartext disabled, `AndroidKeyStore` AES-256-GCM cipher helper |

---

## 3. Test Plan Summary

| Layer | File | What It Verifies |
|---|---|---|
| Unit (JVM) | `FsrsSchedulerTest.kt` | Forgetting curve $R(S,S)=0.90$, $D_0$ bounds, $S_0$ weights, recall/lapse stability, retention monotonicity, interval formatting |
| Unit (JVM) | `Sm2SchedulerTest.kt` | Classic `1d → 6d → EF` progression, EF minimum clamp `1.3` |
| Unit (JVM) | `ClozeAndQuizTest.kt` | `{{c1::...}}` extraction, unique 4 MCQ options, same-deck distractor preference |
| UI (Android) | `YaadFlowUiTest.kt` | Today → Insights navigation, Study flip reveal & FSRS-5 grading buttons |
| Security (Runtime) | `BackupCipher.runSelfTest()` | Live AndroidKeyStore AES-256-GCM encrypt/decrypt round-trip inside Settings screen |
| CI Automation | `.github/workflows/android.yml` | Runs `testDebugUnitTest assembleDebug --no-daemon` on every push |

---

## 4. Viva Preparation Q&A

1. **Why FSRS-5 instead of SM-2?**  
   SM-2 uses a single fixed Ease Factor heuristic that easily drops to `1.3` ("ease hell"), creating unnecessary daily reviews. FSRS-5 models memory via three grounded variables — Difficulty ($D$), Stability ($S$), and Retrievability ($R$) — with a power-law forgetting curve calibrated so $R(S,S) = 0.90$, allowing users to tune desired retention directly (80–97%).

2. **How does the 3D flip avoid mirrored back-side text?**  
   The card container rotates from `0°` to `180°` using `graphicsLayer { rotationY = ...; cameraDistance = 14f * density }`. Once the normalized angle crosses `90°`, we swap to the Back layout and apply a counter-rotation of `rotationY = 180f` so text reads normally.

3. **How is the app offline-first yet ready for cloud sync?**  
   SQLite is the single source of truth; the UI never waits on a network request. Every deck creation, card update, and review rating atomically writes a record into the `sync_queue` outbox table with `sync_state = 'pending'`. A future sync worker can push these idempotently when connectivity returns.

4. **Why did you implement custom `YaadIcons` and `Canvas` charts?**  
   To honor low-end device constraints (small APK, low RAM footprint, zero external dependency risk) while maintaining exact visual cohesion with both the Warm Ivory Daylight and OLED Dark themes.

5. **How did you fix the issues in the original starter FlashCard prototype?**  
   The original Flutter starter stored 9 hardcoded cards in memory, lost counters on restart, had a broken quiz where only `"شکریہ"` was marked correct, and had no spaced repetition. YaadFlow replaces every part with persistent SQLite (5 decks, 45 bilingual cards), true FSRS-5/SM-2 scheduling, smart same-deck MCQ distractor generation, Undo, Cloze drill, TTS, RTL mirroring, WorkManager reminders, AES-256-GCM Keystore security, and automated tests.
