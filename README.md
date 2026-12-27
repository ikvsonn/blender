<!--
Keep this document short & concise,
linking to external resources instead of including content in-line.
See 'release/text/readme.html' for the end user read-me.
-->

Blender
=======

Blender is the free and open source 3D creation suite.
It supports the entirety of the 3D pipeline—modeling, rigging, animation, simulation, rendering, compositing,
motion tracking and video editing.

![Blender screenshot](https://code.blender.org/wp-content/uploads/2018/12/springrg.jpg "Blender screenshot")

Project Pages
-------------

- [Main Website](https://www.blender.org)
- [Reference Manual](https://docs.blender.org/manual/en/latest/index.html)
- [User Community](https://www.blender.org/community/)

Development
-----------

- [Build Instructions](https://developer.blender.org/docs/handbook/building_blender/)
- [Code Review & Bug Tracker](https://projects.blender.org)
- [Developer Forum](https://devtalk.blender.org)
- [Developer Documentation](https://developer.blender.org/docs/)


License
-------

Blender as a whole is licensed under the GNU General Public License, Version 3.
Individual files may have a different but compatible license.

See [blender.org/about/license](https://www.blender.org/about/license) for details.


---

# The Last Second — JavaFX 3D Story Pipeline

Java 17+ / Maven application: JavaFX renders a 10-second 1280×720, 30 fps 3D sequence; whisper.cpp creates SRT subtitles from narration; FFmpeg combines frames, narration and burned-in subtitles into `final_story.mp4`. All project code is Java. No Python files or Python runtime are used.

## Visual story
1. **The clock:** a glowing golden clock floats alone in a dark galaxy.
2. **The ring:** crystal shards orbit in spinning rings as stars accelerate.
3. **The portal:** the ring fades apart and the camera pushes into a bright doorway. The clock is the central character; no human character is needed for this cosmic fable.

## Requirements
- JDK 17+ and Maven 3.9+
- Desktop graphics environment with JavaFX 3D support
- whisper.cpp native CLI (`whisper-cli`) and a compatible model file
- FFmpeg with `libx264` and the `subtitles` filter (libass)
- Narration audio file

## Build and run
Place narration audio and a whisper.cpp model in accessible local paths, then run from the repository root:

```bash
mvn -q clean compile
mvn javafx:run -Djavafx.args="--audio narration.wav --model models/ggml-base.en.bin"
```

Custom executable paths and output directory:

```bash
mvn javafx:run -Djavafx.args="--audio narration.wav --model models/ggml-base.en.bin --whisper /absolute/path/to/whisper-cli --ffmpeg /absolute/path/to/ffmpeg --output build/story-output"
```

Alternatively set `WHISPER_CPP`, `WHISPER_MODEL`, and `FFMPEG` environment variables. The audio and model are required and validated at startup.

## Generated files
- `build/story-output/frames/frame_00000.png` through `frame_00299.png`
- `build/story-output/story.srt`
- `build/story-output/final_story.mp4`

There are 300 frames at 30 fps (10 seconds). FFmpeg uses `-shortest`; narration shorter than 10 seconds shortens the final file.

## How the connected repositories are used
- **This Blender mirror** is the home of the JavaFX project and its 3D scene implementation. Blender itself is not invoked: the requested renderer is JavaFX 3D.
- **[Whisper repository](https://github.com/ikvsonn/whisper)** documents OpenAI Whisper, but it is not whisper.cpp. The Java app invokes the separate native [whisper.cpp CLI](https://github.com/ggml-org/whisper.cpp). No Python is run.
- **[FFmpeg repository](https://github.com/ikvsonn/FFmpeg)** is the upstream source mirror for the native FFmpeg executable invoked by Java `ProcessBuilder`. A source repository is not a prebuilt executable.

## Troubleshooting
- JavaFX 3D needs a working desktop graphics stack; headless servers may require a virtual display and suitable rendering drivers.
- If FFmpeg lacks the `subtitles` filter, use an FFmpeg build with libass enabled.
- If whisper-cli is not on PATH, pass its full path with `--whisper`; the model must be compatible with whisper.cpp.

## Commit and push
```bash
git add pom.xml src/main/java/com/story/MainAnimator.java src/main/resources/story.txt README.md
git commit -m "Build JavaFX 3D Last Second animation pipeline"
git push origin main
```
