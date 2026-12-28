# Minecraft Cinema — Forge 1.12.2

A standalone Minecraft Forge mod for a personal in-game cinema. Intended for testing on Android launchers such as Zalith Launcher.

## Media folders

The mod creates the following folders in the Minecraft game directory:

- Cinema/videos — MP4 video files (100 MiB per file by default)
- Cinema/music — MP3 audio files (20 MiB per file by default)

Default library limits: 20 videos, 50 audio tracks and 500 MiB combined. Settings are configurable in config/cinema.cfg.

## Playback implementation

- MP3 decoding: JLayer (pure Java), streamed to the Minecraft OpenAL audio device.
- MP4 decoding: JCodec (pure Java H.264/MP4 support), frames displayed on the Cinema Screen block.
- Video settings: recommended maximum 1280x720 at 15 FPS for Android devices.

Not every MP4 codec/profile is supported. High-resolution video decoding can be CPU intensive. Compatibility depends on the Android runtime and LWJGL/OpenAL build supplied by the launcher; the Zalith device test is still required.

## Controls

Craft or obtain the Cinema Screen block, then right-click it to open the media library. Select a video or audio track. The GUI has paging, refresh, pause/resume and stop controls.

## Build

The GitHub Actions workflow builds with Java 8 and Gradle 4.10.3 using ForgeGradle 2.3. Download the minecraft-cinema JAR from the workflow's Artifacts section after a successful build.

This project does not include films or music. Add only media you own or have permission to use.
