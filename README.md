# Studio Props

A client-side Fabric mod for decorating Minecraft television studios. Built for
Minecraft Java **1.21.11**, with a local prop editor and pixel-textured 3D models.

Props are visual overlays. They do not change blocks, collide with players,
record video or audio, or illuminate the world. The server and other players
do not need the mod. Other players will not see your local props.

## Install

1. Install Fabric Loader for Minecraft 1.21.11 and the matching Fabric API.
2. Put the `studio-props-0.4.0+mc1.21.11.jar` release file in your client's
   `.minecraft/mods` folder.
3. Start Minecraft with that Fabric profile.

Your connection to a newer Paper server still requires a compatible protocol
translation setup. Studio Props does not provide protocol translation.

## Use

Open **Options → Controls → Key Binds → Studio Props** to change every shortcut.

| Default | Action |
| --- | --- |
| G | Open the prop browser |
| P | Place the chosen prop at the surface you are aiming at |
| O | Select the prop under your crosshair |
| K | Edit the selected prop |
| J | Cancel placement or deselect |
| V | Show or hide all local props |
| Z | Undo the last layout edit |
| R | Rotate placement preview by 15° (Shift for 45°) |
| N | Toggle rig and panel snapping |
| H | Cycle automatic, vertical and horizontal panel orientation |

Open the browser, use the page arrows to browse models, choose one, aim at a surface and press the placement key.
A preview follows your view. If no surface is hit, the preview appears four
blocks ahead. Use the select key and then the edit key to change a placed prop.
The editor offers position, yaw, pitch, roll, scale, height, pan, tilt, extension
and arm angle across four pages. Use the +/- buttons to adjust values. Hold
Shift for larger increments. Some settings only affect particular models.
Duplicate, delete and indicator controls are available in the editor.

## Models

- Broadcast camera on a tripod
- Pedestal camera on a wheeled base
- Ceiling boom microphone
- Floor boom microphone
- Studio spotlight
- Softbox
- Lighting truss
- Studio monitor
- On-air sign
- Teleprompter with adjustable glass angle
- News desk with adjustable width, height and accent
- Video wall with adjustable width and height
- Desktop microphone with pan and tilt
- Presenter chair with adjustable seat height and accent
- Control console with adjustable width and tilt
- T, plus, 60-degree bend, vertical and square frame trusses
- Truss PAR lamp, moving head, rotating party lamp and LED bar
- Green and blue screen panels in 1 × 1 and ¼ × ¼ block sizes
- Tracking markers, chroma backdrop stand and screen roll

Camera heads and lamps have independent pan and tilt. Tripods and stands can
change height. Boom microphones support arm angle, extension and microphone
tilt. Trusses support extension. The indicator toggle changes the appearance
of cameras, lights and signs.

## Building lighting rigs

Choose a truss in the browser. While placing, nearby connection ports show
green markers. Aim at a port and press **P** to join the next truss. The first
port of the new piece aligns to the chosen port. Placement remains active.
The square frame connects at its corners. The 60-degree piece bends the rig
by 60 degrees.

Choose a truss lamp and aim at a truss rail to snap the lamp onto it.
Press **P** to place it. **N** toggles snapping, **R** rotates a free preview,
and **J** stops placement. All shortcuts can be remapped.

Select a lamp and press **K** to edit it. Use pan, tilt, accent, indicator,
**Beams** and **Speed** to adjust the fixture. Moving heads sweep and party
lamps rotate with four changing colors. Speed 0 stops their motion.

Beams and colored spots are client-rendered effects on visible block surfaces.
They do not change Minecraft's light levels, illuminate entities, or affect
other players. Effects are limited to 64 beams within 40 blocks of the camera.
Animation uses world game time, so replay timing and export should be tested
with your Flashback build.

## Building chroma screens

Choose a green or blue panel in the browser. The full panel is one block wide
and high. The quarter panel is ¼ block wide and high. Aim at a wall, floor or
ceiling and press **P**. Placement stays active for tiling.

**H** cycles automatic, vertical and horizontal orientation. **R** rotates
the preview in its plane. With snapping enabled, aim at a panel to join the
next piece to its nearest edge. Full and quarter panels can meet along an edge.
A red marker indicates overlap, which prevents placement. **N** toggles snapping
and **J** ends placement. Tracking markers can be placed on panel faces.

The backdrop stand and roll support green or blue through their editor.
Panel colors are flat client-rendered surfaces. Shaders, fog and video grading
can still alter the final exported colors.

## Custom images

Place lowercase PNG files such as `channel_logo.png` in
`config/studio-props/images/` in your Minecraft instance. Use images up to
1024 × 1024 pixels and 8 MB each. Select a news desk, video wall, monitor or
teleprompter, open its editor and choose **Choose image**. The image is stretched
to the panel. Use **Reload** in the image browser after replacing a PNG.
The layout stores the filename, so keep the PNG alongside the layout when
sharing or archiving it. The editor's **Accent** button cycles the available
panel and upholstery colors.

## Layouts and Flashback

Layouts are stored as JSON in
`config/studio-props/layouts/` inside the client instance. The mod opens
`default` on startup. Use **G → Layouts** to select a saved layout, create an
empty one with **New**, or save a copy with **Copy**. Names can contain letters,
digits, hyphens and underscores. Layouts are global to the client and are not
automatically separated by server or dimension. Switch layouts or hide props
when changing sets.

For a Flashback take, save a named copy of the layout before filming and keep
it unchanged. When opening the replay, select that layout again and leave
visibility enabled for export. The mod renders through Fabric's world-render
event. Flashback does not automatically embed the layout, associate it with
a replay, or record changes to it. Props remain static at the saved positions
during playback. Export and replay compatibility still need to be verified
with your installed Flashback build. Keep the matching layout file when
sharing or archiving a replay.

## Models and textures

The original cuboid models and movable joints are defined in
`src/main/java/studio/proximac/studioprops/Models.java`. Geometry is drawn by
`Mesh.java` using a shared 128×128 pixel atlas. Edit the palette and tile
patterns in `tools/make_atlas.py`, then regenerate the PNG with

```sh
python3 tools/make_atlas.py
```

The generated texture is
`src/main/resources/assets/studio_props/textures/studio_atlas.png`. Each tile
is 16×16 pixels. Model geometry is currently authored in Java and does not
import Blockbench projects.

## Build and verification

Use JDK 25 to build (the mod targets Java 21) and run

```sh
./gradlew build
```

The distributable JAR is in `build/libs/`. The build includes standalone layout
checks covering save/load, undo, naming and invalid files. For a development
client, run `./gradlew runClient`.

For a manual smoke test, place a camera and ceiling boom, edit their joints,
restart the client and reload the layout. Then record a short Flashback take,
select the same layout in the replay and export a clip to verify the props
appear in both playback and the exported video.

## License

MIT. See [LICENSE](LICENSE).
