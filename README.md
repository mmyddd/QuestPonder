<div align="center">

<img src="src/main/resources/icon.png" width="256" height="256" alt="Quest Ponder">

# Quest Ponder

**Play interactive Ponder scenes directly between paragraphs in FTB Quests.**

English | [简体中文](README.zh_CN.md)

</div>

## Quick start

Put `{ponder:create:belt/directions}` on its own line in a quest description. With Create installed, this embeds a belt demonstration with four keyframes. In a chapter `.snbt` file, the same description looks like this:

```snbt
description: [
    "Which shafts can a mechanical belt connect?"
    "{ponder:create:belt/directions}"
    "Select a marker on the timeline to revisit a connection."
]
```

See the [complete example chapter](examples/questponder.snbt).

## Installation

Install Quest Ponder on the **Minecraft 1.20.1 Forge** client alongside:

- FTB Quests `>= 2001.4.18, < 2002` and its dependencies.
- The mod that registers the scenes you reference, such as Create for the belt example.

Ponder and Flywheel are bundled. You do not need to install them separately. Quest Ponder does not require CTNH or GregTech. It displays registered scenes, not recordings or standalone structure files.

## Scene references

Use the **schematic ID** registered with Ponder, not the item ID or translation key. For example, `assets/create/ponder/belt/directions.nbt` maps to `create:belt/directions`. Omit `assets/`, `ponder/` and `.nbt`. If several storyboards share a schematic, the first matching registration is used.

```text
{ponder:create:belt/directions width:85% ratio:16:9 autoplay:false loop:true showText:false}
```

Separate options with spaces. Names are case-sensitive. Use `true` or `false` for switches.

| Option | Default | Meaning |
| --- | --- | --- |
| `width` | `100%` | 10–100% of the description width, with a minimum of 64 GUI units where space permits. |
| `ratio` | `16:9` | Width to height, using whole numbers. Ratios from `1:2` to `3:1` are accepted. |
| `autoplay` | `true` | Start playing when the preview becomes visible. |
| `loop` | `true` | Replay the scene after a short pause at the end. |
| `showText` | `true` | Show Ponder text windows. Set to `false` to use quest prose instead. |

## Controls

| Action | Result |
| --- | --- |
| Click the scene or the left control | Pause or resume. |
| Drag the scene | Rotate the camera. |
| Click or drag the timeline | Seek and stay paused after release. |
| Hover over a keyframe | Highlight it. Seeking nearby snaps to the exact step. |
| Double-click the scene or click the right control | Open the full Ponder screen at the current position. |

The white segment shows playback progress. The gray segment is the remaining time. Short ticks appear only where the storyboard defines keyframes.

## Troubleshooting

**The quest shows `{ponder:...}` as text.** Check that the marker occupies a whole line. Try removing all options, then verify the schematic ID and confirm that the scene provider is loaded on the client. For the example above, Ponder alone is not enough: Create registers the belt scene.

## Development

Use JDK 17 and the included Gradle wrapper. On Windows, replace `./gradlew` with `.\gradlew.bat`.

```sh
./gradlew build
./gradlew runClient -PquestDemo
```

The JAR is written to `build/libs/`. The demo flag copies the example to `run/config/ftbquests/quests/chapters/questponder.snbt` before launch, overwriting that demo file. Open the **Quest Ponder** chapter in a world to try it. The example is not bundled in the JAR.

## License

By **mmyddd** · [LGPL-3.0-only](LICENSE)
