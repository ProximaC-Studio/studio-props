# Studio Props

A client-side Fabric mod for decorating Minecraft television studios. Built for
Minecraft Java **1.21.11** and **26.2**, with a local prop editor and pixel-textured 3D models.

Props are visual overlays. They do not change blocks, collide with players,
record video or audio, or illuminate the world. The server and other players
do not need the mod. Other players will not see your local props.

## Install

1. Install Fabric Loader and Fabric API for your Minecraft version.
2. Put the matching release JAR in your client's `.minecraft/mods` folder:
   - Minecraft 1.21.11: `studio-props-0.5.1+mc1.21.11.jar`
   - Minecraft 26.2: `studio-props-0.5.1+mc26.2.jar`
3. Start Minecraft with that Fabric profile. Use Java 25 for Minecraft 26.2.

Install only the JAR matching your client version.
Your connection to a newer Paper server still requires a compatible protocol
translation setup. Studio Props does not provide protocol translation.

## Use

Use client commands in chat. No key bindings are assigned by default.

| Command | Action |
| --- | --- |
| `/props` | Open the prop browser |
| `/props list` | List prop identifiers |
| `/props choose broadcast_camera` | Start a placement preview |
| `/props place` | Place the preview where you are aiming |
| `/props place <kind>` | Choose a prop and start its preview |
| `/props select` | Select the prop under your crosshair |
| `/props edit` | Open the selected prop's editor |
| `/props delete` | Delete the selected prop |
| `/props cancel` | Cancel placement and deselect |
| `/props undo` | Undo the last layout edit |
| `/props show`, `/props hide`, `/props toggle` | Control visibility |
| `/props snap on` or `off` | Toggle snapping |
| `/props orientation auto`, `vertical` or `horizontal` | Set panel orientation |
| `/props rotate <degrees>` | Rotate the preview |
| `/props layout <name>` | Load a saved layout |

For example, type `/props place green_panel`, aim at a wall, then type
`/props place`. Panels, trusses and lamps remain in placement mode until
`/props cancel`. Use Tab to complete prop names. `/props help` shows a
command summary.

## Shard building tool

Hold a **prismarine shard in your main hand** while a prop preview is active.
Aim at a truss connection and scroll to cycle through the incoming piece's
ports and 90-degree twists. Every option keeps the chosen ports aligned.
Left- or right-click to place the preview. The wheel is intercepted while
holding the shard, so it cannot change hotbar slots. Number keys still
select slots normally. Outside the game world and in menus the wheel behaves
normally.

For example, hold a shard, run `/props place truss_t`, aim at an existing
truss end, scroll to the desired connection and click. Without a snap target,
scroll rotates the free preview. Use `/props cancel` to stop placement.

Optional shortcuts remain available in **Options → Controls → Key Binds →
Studio Props**. On the first launch of 0.4.1, bindings matching the old default
keys are cleared once. Other custom bindings are preserved.

Choose a model in the browser or with a command, then aim at a surface.
If no surface is hit, the preview appears four blocks ahead. Use
`/props select` and `/props edit` to change a placed prop.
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
green markers. Aim at a port and run `/props place` to join the next truss. The first
port of the new piece aligns to the chosen port. Placement remains active.
The square frame connects at its corners. The 60-degree piece bends the rig
by 60 degrees.

Choose a truss lamp and aim at a truss rail to snap the lamp onto it.
Run `/props place` to place it. Use `/props snap off` for free placement,
`/props rotate 15` to rotate the preview and `/props cancel` to stop.

Select a lamp with `/props select` and run `/props edit`. Use pan, tilt, accent, indicator,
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
ceiling and run `/props place`. Placement stays active for tiling.

Use `/props orientation auto`, `vertical` or `horizontal` to set orientation.
`/props rotate 90` rotates the preview in its plane. With snapping enabled, aim at a panel to join the
next piece to its nearest edge. Full and quarter panels can meet along an edge.
A red marker indicates overlap, which prevents placement. Use `/props snap off`
to disable snapping and `/props cancel` to end placement. Tracking markers can be placed on panel faces.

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
`default` on startup. Use **/props → Layouts** to select a saved layout, create an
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

Use JDK 25 to build both versions:

```sh
./gradlew build
./gradlew -p 26.2 build
```

The 1.21.11 JAR is in `build/libs/` and the 26.2 JAR is in
`26.2/build/libs/`. Each build runs layout, mesh, truss, panel and connection
checks. For a development client, run `./gradlew runClient` or
`./gradlew -p 26.2 runClient`.

The 26.2 port has its own source tree under `26.2/src/` because Minecraft
and Fabric changed their rendering APIs. Apply shared model, layout and
texture changes to both trees when appropriate. The atlas generator writes
the 1.21.11 texture, which should also be copied to the corresponding path
under `26.2/` after regeneration.

For a manual smoke test, place a camera and ceiling boom, edit their joints,
restart the client and reload the layout. Then record a short Flashback take,
select the same layout in the replay and export a clip to verify the props
appear in both playback and the exported video.

## License

MIT. See [LICENSE](LICENSE).
