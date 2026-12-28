# Minecraft Cinema — Forge 1.12.2

Cinema furniture and a media player for Minecraft Forge 1.12.2. Intended for desktop and Android launchers such as Zalith; Android runtime testing is still required.

## Furniture and TV remote

- **TV de Cinema:** place the TV block and right-click it to open the media library.
- **Controle remoto:** use it on the TV to open the library. Sneak + use the remote to toggle the TV off/on. Using the remote on a powered-off TV turns it on.
- **Sofá de Cinema:** right-click to sit; press the normal dismount key (Space by default) to stand.
- Turning off or removing the active TV stops its playback on the client.

## Media folders

The mod creates folders in the Minecraft game directory:

- `Cinema/videos` — MP4 files, 100 MiB per video by default.
- `Cinema/music` — MP3 files, 20 MiB per track by default.

Library defaults: 20 videos, 50 tracks, 500 MiB total. Configure limits in `config/cinema.cfg`.

## Playback and compatibility

- MP3 decoding uses JLayer and the Minecraft OpenAL output.
- MP4 decoding uses JCodec core (without the desktop-only AWT module) and displays decoded frames on the active TV.
- Video support is limited to formats/codecs supported by JCodec, principally AVC/H.264 inside MP4. Not every MP4 is supported.
- Suggested maximum: 1280x720 at 15 FPS. High resolution can be very slow on phones.
- Android support depends on the Java runtime, OpenGL and OpenAL provided by the launcher. Removing the AWT dependency addresses a known Android incompatibility, but does not certify every Zalith version/device.

## Verification

GitHub Actions compiles and packages the mod with Java 8, Gradle 4.10.3 and Forge 1.12.2. A green CI build confirms compilation and packaging only. It does not replace in-game tests of the GUI, sofa mounting, remote, MP4 and MP3 on the target device.

This project does not include films or music. Only add files you own or are allowed to use.
