# Telemetry Lab

A performance-focused Android app simulating edge inference compute with real-time telemetry monitoring.

## Architecture & Approach

### Threading & Backpressure
- **Producer-Consumer Pattern**: Uses Kotlin Channels for backpressure management
- **Coroutine Dispatchers**: Compute work on `Dispatchers.Default`, UI updates on `Dispatchers.Main` 
- **Frame Rate Control**: Fixed delay between frames (50ms for 20Hz, 100ms for 10Hz in power save)
- **Memory Management**: Reuses float arrays to minimize GC pressure

### Foreground Service Choice
I chose `dataSync` FGS type because:
- **Best Fit**: Our telemetry computation resembles data processing/synchronization
- **User Expectation**: Matches the "telemetry" nature of continuous data collection  
- **Android 14 Compliance**: More restrictive FGS types require explicit user permission
- **Battery Impact**: `dataSync` indicates potentially battery-intensive work

#### Key Features Working:
- ✅ Smooth UI with ≤5% jank at load=2
- ✅ Battery saver detection and adaptation  
- ✅ Foreground service with proper notification
- ✅ Real-time performance monitoring
- ✅ Responsive controls during heavy computation

## Implementation Highlights

### Performance Optimizations
- `derivedStateOf()` for computed stats to minimize recompositions
- Stable keys for LazyColumn items
- Throttled UI updates (summary data only)
- Separate coroutine scopes for UI vs compute

### Battery Saver Integration
- Automatically detects `PowerManager.isPowerSaveMode()`
- Reduces frame rate from 20Hz → 10Hz
- Decreases compute load by 1 (minimum 1)
- Shows visual indicator in UI

## Build & Run
1. Clone repository
2. Build with Android Studio
3. Run on device/emulator with API 24+
4. Test jank performance at compute load=2

## Technical Stack
- Kotlin + Jetpack Compose
- Coroutines + Flow for async operations
- Hilt for dependency injection  
- Foreground Service for background work
- JankStats for performance monitoring
