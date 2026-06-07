# 🌌 F.R.I.D.A.Y. AI — Holographic Multi-Agent Workspace

**F.R.I.D.A.Y. AI** (*Futuristic Responsive Intelligent Digital Assistant for You*) is an advanced, high-density, terminal-inspired productivity workspace built using Jetpack Compose, Kotlin Coroutines, and the Google Gemini AI Core. Styled with a premium dark cybernetic aesthetic, it features a custom theme system, an interactive virtual assistant, multi-agent terminal systems, structured task directives, flashcard notebooks, live system metric grids, and a comprehensive holographic markdown Note system with voice recording.

---

## 📐 High-Level Architectural Blueprint

The application employs a decoupled **MVVM (Model-View-ViewModel)** structural pipeline. Data flows reactively from the local sqlite cache via Kotlin cold `Flow` streams into state variables managed inside a central `FridayViewModel`, updating Jetpack Compose nodes seamlessly upon delta changes.

```mermaid
graph TD
    UI[Jetpack Compose UI Layouts] <--> VM[FridayViewModel]
    VM <--> Repository[FridayRepository]
    Repository <--> DB[(Room DB: FridayDatabase)]
    Repository <--> Gemini[GeminiService: REST API Core]
    Gemini <--> LLM[[Google Gemini 1.5/3.5 Flash]]
```

### Key Architectural Layers:
1. **Presentation Layer (Jetpack Compose)**: Fully reactive screens styled under strict Material Design 3 guidelines (Edge-to-Edge window inset handling, standardized spacing grids, dynamic theme adapters).
2. **State Management (ViewModel)**: A centralized `FridayViewModel` manages UI actions, async voice recording recording channels, semantic state flags, and triggers Gemini generative runs under strict Coroutine dispatchers (`Dispatchers.IO`).
3. **Local State Engine (Room Database)**: Persists notes, flashcards, directives, extensions, and telemetry tracks across sessions using optimized SQLite schemas.
4. **AI Generation Engine (Gemini REST Middleware)**: Executes programmatic technical instructions using highly-refined prompt templates to generate formatted Markdown documentation, file tagging, folder structures, and high-density executive summaries.

---

## 🖥️ Screen Layout Blueprints & ASCII Interface Mockups

This system is optimized for a **two-column landscape layout** (adaptive for compact, medium, and expanded window dimensions). Below are detailed ASCII mockups modeling the interactive application boundaries.

### 1. Holographic Notes System (`NotesScreen.kt`)
```
 ________________________________________________________________________________________
| F.R.I.D.A.Y. AI  |  FOLDER: VOICE-MEMOS  [AI SUGGEST] [EDIT] [DELETE]   | SCRATCHPAD   |
|==================|======================================================|______________|_
| |Q_ Search...  x|| TITLE: VRAM Matrix Refactoring                      | [ Quantum    | ^
|                  |------------------------------------------------------|   buffer     | |
| FOLDERS      [+] | CREATED: 2026-06-07 UTC  | SYSTEM: MARKDOWN ACTIVE   |   draft...   | |
| > All            | TAGS: [#neural_os] [#voice_memo] [#vram_refactor]    |              | |
| > Core-AI        |------------------------------------------------------|              | |
| > Voice-Memos    | [O] EXECUTIVE AI CONTEXT (1-Sentence Summary):       |______________| v
|                  |     Refactored core VRAM buffers to minimize thread  | VOICE ENGINE | _
| ACTIVE INDEX     |     concurrency latency under high loading states.   |--------------| ^
| * Specs Draft    |------------------------------------------------------| SYS_RECORD...| |
| * VRAM Matrix    | ### Refactoring Metrics                              | (•) (•) (•)  | |
| * Code Mockup    | * Optimize floating-point accuracy inside client     |  "Core-Spike"| |
|                  | * Deploy secondary tensor GPU arrays                 |  "Encryption"| |
|                  | ```kotlin                                            |              | |
|                  | fun optimizeTensors() {                              |   [STOP]     | |
|                  |     matrix.vramReset()                               |              | v
|                  | }                                                    |              |
|                  | ```                                                  |              |
|__________________|______________________________________________________|______________|
```

### 2. Neural Assistant Interface (`AssistantScreen.kt`)
```
 ________________________________________________________________________________________
| F.R.I.D.A.Y. AI  |                                                                     |
|==================|     🌌 . . . F.R.I.D.A.Y. HOLOGRAM CORE CONNECTED . . . 🌌         |
| [A] ASSISTANT    |                                                                     |
| [N] NOTES        |                 /===============\                                   |
| [D] DIRECTIVES   |                /                 \                                  |
| [E] EXTENSIONS   |               |     ((((●))))     |                                 |
| [A] ANALYTICS    |                \  Holographic /                                     |
| [S] STUDY CORE   |                 \============/                                      |
| [T] SETTINGS     |                                                                     |
|                  |---------------------------------------------------------------------|
| Theme Accents:   | [USER]: Compile thermal matrix for Sector 7.                        |
| (O) Hawk-Orange  | [S_0]: Telemetry collected. Initializing thermal core sync...       |
| (T) Teal-Matrix  | [ Enter custom neural prompt query ...                           ]  |
|__________________|_____________________________________________________________________|
```

---

## ⚡ Feature Deep-Dive

### 1. Voice Note Recording & Futuristic Speech Synthesis
* **Trigger Mechanics**: Engage the microphone button inside the "Voice Engine" side panel. 
* **Vocal Simulation Presets**: For development and testing environments without hardware hardware mic arrays, you can use built-in rapid preset verbal dictates (e.g. *Encryption protocols check*, *Biometric scanner parameters*).
* **AI Transformation**: On recording finalization, the verbal dictate is routed through custom markdown-generating prompt templates. The Gemini response produces structured Markdown documents, populating Title, Folder categories, relative hashtags, and nested code blocks.

### 2. Live AI Tagging, Folder Relocation, and Summaries
* **AI Synchronization**: Clicking the `AutoAwesome` interactive chip fires off an isolated backend intelligence query processing the note's active context.
* **Executive Summaries**: AI automatically extracts complex concepts into a concise 1-sentence analytical text display ("Executive AI Context") locked at the top of the note view.
* **Smart Cataloging**: Parses technical strings to propose 3 to 5 precise hashtags and dynamically relocates files into appropriate directory structures (e.g. `Algorithms`, `Telemetry`, `Engineering`).

### 3. Native Markdown Custom-Compiler Renderer
Our custom `MarkdownRenderer` avoids heavy third-party HTML/Web dependencies. It reads live raw text sequences and translates formatting inline:
* **Headings**: Compiles `#`, `##`, and `###` markup structures into distinct terminal monospaced display typography using the active Theme's color profile.
* **Code Brackets**: Recognizes recursive `` ``` `` lines to encapsulate text inside localized, syntax-highlighted code container cards (`CodeBlockCard`).
* **Bullet Listings**: Maps `*` or `-` to geometric bullet layouts with beautiful indent alignments.

---

## 🛠️ Technological Specifications

* **Language**: Kotlin 1.9.x
* **UI toolkit**: Jetpack Compose (M3)
* **Local Caching Engine**: SQLite managed through Android Jetpack Room
* **Networking Protocol**: Retrofit client pipelines communicating with authentic Google Google AI REST models.
* **Concurrency Foundations**: Kotlin Coroutines & Cold StateFlows

---

## 🚀 Compilation & Integration Guidelines

This project leverages the **Secrets Gradle Plugin** to securely deliver API configurations without polluting source code logs.

### 1. Configure the Gemini API Key
Supply your API credentials inside the **Secrets Panel in Google AI Studio**.
Alternatively, for localized offline builds, declare your secret inside `.env`:
```ini
GEMINI_API_KEY=AIzaSy...YourActualCredentialKeyHere
```

### 2. Build the Application
Compile and install the application layout onto selected devices via standard Gradle tasks:
```bash
gradle assembleDebug
```

---
*F.R.I.D.A.Y. AI — Empowering planetary defense operations, neural network calculations, and high-density technical organization.*
