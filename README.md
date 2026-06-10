# Real-Time Tournament Leaderboard Architecture (Lead Android Assignment)

An enterprise-grade, highly optimized, and modular real-time leaderboard engine built for competitive mobile gaming platforms. The architecture showcases strict separation of concerns, multi-module setup, high-performance reactive streams (Kotlin Flow), lifecycle awareness, and production-ready scalability.

---

## 🛠️ Architecture Overview & Modularity

The project is intentionally decoupled into three distinct modules to mimic a real-world enterprise production environment, preventing tight coupling and ensuring absolute testability.

### Module Topology
* *:core-score-engine* ➔ Independent Pure Kotlin/Java Engine (Exposes Cold Flow Stream)
* *:feature-leaderboard* ➔ Core Business Logic & Domain Consumer (Exposes StateFlow State)
* *:app* ➔ Presentation Layer Module (RecyclerView / DiffUtil Layout Rendering)

### 1. :core-score-engine (Pure Kotlin / UI-Agnostic)
* *Responsibility:* Simulates the live gameplay match backend engine.
* *Tech Stack:* Kotlin Coroutines + Flow.
* *Core Logic:* Dynamically maintains a predefined pool of users and continuously emits ScoreUpdate events at randomized intervals (500ms - 2000ms). It guarantees that scores only increment monotonically and behave deterministically during a specific gameplay session.

### 2. :feature-leaderboard (Core Business & Domain Layer)
* *Responsibility:* Consumes the raw score stream, coordinates the single source of truth for state management, and applies complex business ranking rules.
* *Business Logic (Rank-Skipping Algorithm):* Implements a dedicated sorting pipeline where players with identical scores receive the exact same rank. Subsequent ranks are mathematically skipped based on the size of the tied peer group (e.g., if two players share Rank 1, the next player is assigned Rank 3).
* *Reactive Stream:* Exposes a read-only StateFlow<List<LeaderboardUser>> to the UI layer, preventing external data corruption or unsolicited mutation.

### 3. :app (Presentation Layer)
* *Responsibility:* Renders the leaderboard and handles complex Android framework layout interactions.
* *Tech Stack:* XML with high-performance CoordinatorLayout, AppBarLayout, CollapsingToolbarLayout, and custom responsive layout boundaries that lock top titles while transitioning core stats smoothly on scroll interactions.

---

## 🏎‍🟀 Performance & Lifecycle Thinking

### 1. Thread Optimization & UI Block Prevention
* *Offloading Main Thread:* All active random emissions from :core-score-engine and heavy sorting/ranking calculations in :feature-leaderboard are strictly confined to Dispatchers.Default (optimized for CPU-intensive tasks).
* *Zero UI Interruption:* The UI thread (Dispatchers.Main) is strictly utilized for structural vector rendering and layout configuration updates, ensuring a steady 60fps/120fps frame rendering without layout freezes.

### 2. Preventing Memory Leaks & Unnecessary Recomputations
* *Lifecycle-Aware Collection:* In the View layer, the reactive state flow is collected utilizing repeatOnLifecycle(Lifecycle.State.STARTED) or flowWithLifecycle.
* *Automatic Background Suspension:* When the app transitions to the background, the coroutine scope automatically cancels collection. This instantly cascades up, pausing the background engine emission, saving critical device battery and CPU cycles. Collection safely resumes the moment the app becomes visible again.
* *Configuration Changes (Screen Rotation):* Leaderboard data is cached internally inside a standard architecture ViewModel using a StateFlow backed by stateIn(sharingStarted = SharingStarted.WhileSubscribed(5000)). This guarantees that screen rotations do not trigger heavy recalculations or cause list flickering.

### 3. High-Performance UI Rendering
* *DiffUtil Mastery:* To completely eliminate whole-list flickering and redundant row re-bindings under hyper-active live data streams, the RecyclerView uses ListAdapter powered by DiffUtil.ItemCallback. It calculates structural mutations on a background thread and applies surgical pixel updates exclusively to updated values.

---

## 📈 Scaling to 1K & 100K Concurrent Users

To scale this system seamlessly in production, the following architectural adjustments are strategized:

### Scaling to 1K Users (Incremental Optimization)
* *DiffUtil Optimization:* Direct background thread diff-calculation handles 1,000 items easily.
* *Window Throttle:* Introduce a .sample(100ms) or .debounce() operator on the score emission flow. Instead of re-sorting the list every single millisecond on individual events, updates are bundled and sorted periodically in micro-batches.

### Scaling to 100K Users (Enterprise-Grade Strategy)
* *UI Windowing / Pagination:* Avoid loading 100K nodes into the device memory. Utilize the Jetpack *Paging 3 Library* or a customized virtual window viewport model. The client UI will only render the top 100 players, plus a personalized sticky window anchoring the current user's localized position (e.g., Target User ± 5 ranks).
* *Chunked Batch Processing:* The core sorting logic shifts from O(N log N) full-sorts to localized insertion models or offloads localized cluster index updates.
* *Server-Driven Sorting:* Transition from a raw event-stream engine to an optimized Redis Sorted Sets (ZSET) architecture on the backend, delivering pre-sorted partitioned snapshots to the mobile client via WebSockets or gRPC channels.

---

## 🧑‍✈️ Leadership & Ownership Simulation

### 1. 7-Day Sprint Strategy (Feature Shipment)

If this high-frequency leaderboard must ship to production within exactly 7 days, the scope would be partitioned strategically:

#### 🔴 Non-Negotiable (Core Deliverables)
* High-Performance Multi-module Architecture Setup.
* Thread-safe Core Sorting and Rank-Skipping Business Logic.
* Robust Lifecycle-aware Flow Collection (Zero background leaks).
* Fluid list updates via DiffUtil without UI freezing.

#### 🟡 Deferrable / Cut for V1.2
* High-fidelity structural rank translation animations (Can use basic cross-fades initially).
* Persistent local database caching (Room DB offline capability can be deferred).
* Deep structural anti-cheat validation checks on the client side.

#### 📋 Task Delegation Model
* *Lead Engineer:* Establish structural framework modules, implement core asynchronous reactive flow channels, write thread-orchestration layer, and author the core rank-skipping business algorithm.
* *Mid-Level Developer:* Implement localized ViewModel bindings, write core unit tests for calculation algorithms, orchestrate DiffUtil tracking adapters, and configure Lifecycle-Aware Collectors.
* *Junior Developer:* Construct design layout components, manage base XML style configurations, implement back-button behaviors, static titles, and static sub-header components.

---

## 🔍 Code Review Simulation (Mid-Level Developer PR)

Below is a simulated critique of standard architectural pitfalls often introduced by mid-level engineers when dealing with reactive streams:

1. *🔴 [MUST FIX] - Business Logic Leakage in UI Layer*
    * Code: viewModel.scores.collect { list -> val sorted = list.sortedBy { it.score } ... }
    * Reasoning: Business rules (Sorting/Ranking) must never live in the UI or base ViewModel scopes. It breaks the clean architecture boundary. Move this calculation sequence into an isolated Domain Layer / Repository executing on Dispatchers.Default before exposing data.

2. *🔴 [MUST FIX] - Main Thread Blocking Operations*
    * Code: Running loop calculation sequences or sorting collections of users inside the main actor scope without setting explicit worker threads.
    * Reasoning: Sorting blocks UI frames. All transformation streams must be bound explicitly via .flowOn(Dispatchers.Default).

3. *🔴 [MUST FIX] - Coroutine Collection Leak in Background*
    * Code: Launching a global coroutine scope or utilizing lifecycleScope.launch directly to collect tournament flow packets.
    * Reasoning: Standard launch configurations keep collecting updates even when the app is minimized, causing massive resource depletion. Must be refactored to use repeatOnLifecycle(Lifecycle.State.STARTED).

4. *🟡 [IMPROVEMENT] - Use of Hardcoded Magic Threshold Strings*
    * Code: if (Math.abs(offset) >= 230) inside scroll behavior listeners.
    * Reasoning: Hardcoded padding bounds break on varied device screen densities (DP/UX scaling). Transition to dynamic threshold evaluations using layout bounds calculation models (appBar.totalScrollRange).

5. *🟡 [IMPROVEMENT] - Exposing Mutable References Externally*
    * Code: val liveDataList = MutableStateFlow<List<User>>() exposed as public visibility.
    * Reasoning: Violates encapsulate boundaries. External classes can inject corrupted structural entities. Always expose backing read-only properties: val liveDataList = _internalState.asStateFlow().

6. *🔵 [TECH DEBT] - Missing Data Stream Sampling*
    * Code: Triggering complete structural mutation events on the layout vector adapter for every single high-frequency micro-second payload emission.
    * Reasoning: High frequency updates overload the main thread main loop queue. Introduce a structured sampling window (.sample(150ms)) to optimize resource consumption.

---

## 🧪 Verification & Testing

### Running Unit Tests
A strict deterministic local unit test suite verified the core rank calculation algorithm, tie handling, and rank-skipping logic as demanded in the assignment instructions.

To execute via command line:
```bash
./gradlew :feature-leaderboard:testDebugUnitTest