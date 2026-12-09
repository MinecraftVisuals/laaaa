# LightningDeath – Kill Beam (Minecraft 1.21.11, Fabric)

When a player dies, instead of a lightning bolt this client-side mod plays the **purple kill beam** from the reference video:
a tall camera-facing beam made of three layers (purple halo, lilac middle, white core) that stays bright for ~0.45 s and then
fades out while shrinking (~1.5 s total), plus a thin white ring that expands flat along the ground to ~6.2 blocks across.
Sizes, colours and timing were measured frame-by-frame from the video (60 fps, camera-corrected), not eyeballed.

Based on the original **LightningDeath** by Flavio6561 (GPL-3.0). Same mod id (`lightningdeath`) and same trigger
(a player is dead or dying), so **remove the old LightningDeath jar** before installing this one.

## Get the jar (no programming tools needed)
1. Create a new empty repository on github.com.
2. Unzip this zip and upload **everything inside the folder** to the repository root, including the hidden `.github` folder
   (on Mac press `Cmd+Shift+.` in Finder to see hidden folders; or use GitHub Desktop / `git push`, which includes it automatically).
3. Open the repository's **Actions** tab. The `build` workflow starts by itself (or press *Run workflow*).
4. When it finishes (green tick), open the run and download the artifact **lightningdeath-jar**. Unzip it and take the
   `lightningdeath-3.0.0+1.21.11.jar` (not the `-sources` one).
5. Put that jar in your `.minecraft/mods` folder together with **Fabric API for 1.21.11**.

Building locally instead: install JDK 21 and Gradle 9.2, then run `gradle build`; the jar is in `build/libs/`.

## Honest status – read this
* **Verified (run here):** the animation data (`KillBeamTimeline`) matches all 84 measured video frames (mean colour error
  0.7/255, width error ≤ 0.02 blocks), and the geometry (`BeamGeometry`) has no overlapping quads, faces the viewer from every
  angle tested, and reproduces the measured colours exactly. Tests are in `tools/`.
* **Type-checked only:** `KillBeamRenderer` / `LightningDeathClient` compile against stubs I wrote from Fabric's official
  1.21.11 "Rendering in the World" guide. They have **not been compiled against the real Minecraft/Fabric jars and never run
  in the game** (my environment has neither).
* So the first build may need a small fix. If the Actions build fails, the error message will name the exact line; the most
  likely places are in `KillBeamRenderer.java`: the Fabric API version in `gradle.properties` (`fabric_api_version`), and the
  render-pipeline calls copied from the guide. If the beam shows but looks wrong (too opaque, wrong layer order, visible
  from only one side), that is the `PIPELINE` definition at the top of `KillBeamRenderer.java`.
* Not copied from the video: its audio is a continuous music bed with no kill sound, so this mod is silent.

## Layout
* `src/main/java/com/lightningdeath/KillBeamTimeline.java` – measured animation keyframes + sampler (pure Java)
* `src/main/java/com/lightningdeath/BeamGeometry.java` – turns one animation sample into quads (pure Java)
* `src/main/java/com/lightningdeath/KillBeamRenderer.java` – draws the quads (Fabric `WorldRenderEvents.BEFORE_TRANSLUCENT`)
* `src/main/java/com/lightningdeath/LightningDeathClient.java` – death detection, same logic as the original mod
* `tools/` – tests and the raw video measurements

## License
GPL-3.0, like the original. Add the GPL-3.0 text as a `LICENSE` file in the repository root (GitHub: *Add file → Create new
file → name it `LICENSE` → choose a license template*).
