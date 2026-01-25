# Leaderboard Flappy Bird

[![](https://jitpack.io/v/itayost/leaderboard-sdk-android.svg)](https://jitpack.io/#itayost/leaderboard-sdk-android)

A Flappy Bird clone demonstrating the Leaderboard Game SDK integration.

## Features

- Classic Flappy Bird gameplay with responsive touch controls
- Automatic score submission to global leaderboard
- Real-time leaderboard display with player rankings
- Anonymous player identification with persistent device ID
- Seamless SDK integration with minimal setup

## Screenshots

<p align="center">
  <img src="screenshots/menu.png" width="200" alt="Main menu">
  <img src="screenshots/gameplay.png" width="200" alt="Gameplay">
  <img src="screenshots/gameover.png" width="200" alt="Game over">
  <img src="screenshots/leaderboard.png" width="200" alt="Leaderboard">
</p>

*Main menu | Gameplay | Game Over | Leaderboard*

## Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/itayost/leaderboard-flappy-bird.git
   cd leaderboard-flappy-bird
   ```

2. Create `local.properties` and add your API key:
   ```properties
   sdk.dir=/path/to/your/android/sdk
   LEADERBOARD_API_KEY=your_api_key_here
   ```

3. Build and run:
   ```bash
   ./gradlew :app:installDebug
   ```

## SDK Integration

This app demonstrates the Leaderboard Game SDK for anonymous player scoring:

```kotlin
// Initialize the SDK
val leaderboardSDK = LeaderboardGameSDK.Builder(context)
    .setApiKey(BuildConfig.LEADERBOARD_API_KEY)
    .build()

// Submit a score
leaderboardSDK.submitScore(score, object : LeaderboardCallback<ScoreResponse> {
    override fun onSuccess(result: ScoreResponse) {
        // Score submitted successfully
    }
    override fun onError(error: LeaderboardError) {
        // Handle error
    }
})

// Fetch leaderboard
leaderboardSDK.getLeaderboard(object : LeaderboardCallback<List<LeaderboardEntry>> {
    override fun onSuccess(result: List<LeaderboardEntry>) {
        // Display leaderboard entries
    }
    override fun onError(error: LeaderboardError) {
        // Handle error
    }
})
```

## Related Repositories

| Repository | Description |
|------------|-------------|
| [leaderboard-sdk-android](https://github.com/itayost/leaderboard-sdk-android) | Android SDK (Game SDK + Hub SDK) |
| [leaderboard-api](https://github.com/itayost/leaderboard-api) | Flask REST API backend |
| [leaderboard-flappy-bird](https://github.com/itayost/leaderboard-flappy-bird) | Flappy Bird demo (Game SDK) |
| [leaderboard-developer-hub](https://github.com/itayost/leaderboard-developer-hub) | Developer Hub demo (Hub SDK) |

## License

MIT License - see [LICENSE](LICENSE) for details.
