# Gemini Live on Quest

An Android application that integrates with Google's Gemini Live API (free tier) to provide real-time AI interactions on Meta Quest devices.
This is a custom version of https://github.com/rikturnbull/android-quest-gemini-live that demonstrates tooling using Mapbox to provide an immersive mapping experience.
Click play on the wrist menu then say: "Take me to <place>".

## Requirements

- **Android Studio Narwhal 3 Feature Drop | 2025.1.3 RC 2** or later
- **Gemini Live API Key** from Google AI Studio
- **Mapbox Access Token** from Mapbox and **Mapbox Download Token** - the download token is created the same except with download scope.
- **Meta Quest 3**

> **Note**: You can obtain a Gemini Live API key from [Google AI Studio](https://aistudio.google.com/app/apikey) and Mapbox Access key via [Mapbox](https://console.mapbox.com/)

## Setup

### 1. API Key Configuration

1. For build, create a .gradle/gradle.properties file in your home directory containing your MAPBOX_DOWNLOADS_TOKEN.
  ```bash
  MAPBOX_DOWNLOADS_TOKEN=sl.ey..........
  ```
2. For running, copy the example secrets file:
   ```bash
   cp secrets.properties.example secrets.properties
   ```

3. Open `secrets.properties` and add your Gemini Live API key:
   ```properties
   GEMINI_API_KEY=your_api_key_here
   MAPBOX_ACCESS_TOKEN=your_access_token_here
   ```


### 2. System Prompt Customization

To modify the AI's behavior and responses, edit the system prompt in:

```
app/src/main/res/values/strings.xml
```

Look for the `prompt` string resource and customize it according to your needs:

```xml
<string name="prompt">Your custom system prompt here...</string>
```
You can also configure the `gemini_url` and `gemini_model`.

## Features

- Real-time video streaming to Gemini Live API
- Audio input and output processing
- Tool calling
- Mapbox integration

## Demo

Demo available: https://youtube.com/shorts/i7ffwL8TSZY?feature=share

![Screenshot](screenshot.png)

## References

Gemini Live API: https://ai.google.dev/gemini-api/docs/live
Mapbox Android SDK: https://docs.mapbox.com/android/maps/guides/

This project uses Camera access code from the [Meta Spatial Scanner](https://github.com/meta-quest/Meta-Spatial-SDK-Samples/tree/main/Showcases/meta_spatial_scanner) (c) Meta Platforms, Inc. and affiliates. Confidential and proprietary.
