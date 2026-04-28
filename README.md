# Piano Controls (Fabric 1.21.10)

A client-side Fabric mod that listens to your default microphone, detects the dominant piano pitch, and translates that pitch into movement input.

## What this mod does

When enabled, your piano notes (coming through your microphone) are turned into movement keys:

- `< 120 Hz`: Move **backward**
- `120 - 220 Hz`: Move **forward**
- `220 - 330 Hz`: Strafe **left**
- `330 - 500 Hz`: Strafe **right**
- `> 500 Hz`: **Jump**

## How to use it (step-by-step)

### 1) Build the mod jar

From the project root:

```bash
./gradlew build
```

After a successful build, the jar is usually in:

```text
build/libs/
```

### 2) Install Fabric for Minecraft 1.21.10

1. Install the Fabric Loader profile for **Minecraft 1.21.10**.
2. Launch the game once with that profile, then close it.

### 3) Put the mod in your mods folder

Copy the built `piano-controls` jar into your Minecraft `mods` folder.

Typical paths:

- Windows: `%APPDATA%\.minecraft\mods`
- Linux: `~/.minecraft/mods`
- macOS: `~/Library/Application Support/minecraft/mods`

### 4) Launch Minecraft with the Fabric profile

Start Minecraft using the same Fabric profile/version the mod was built for.

### 5) Configure your microphone / piano input

- Set your piano/audio interface mic feed as the **default system input device**.
- Keep input gain moderate (avoid clipping/distortion).
- Try to reduce background noise.

### 6) Toggle piano movement in game

- Press **P** to toggle Piano Controls on/off.
- You should see an action-bar message: `Piano movement enabled` / `disabled`.

### 7) Play single notes to move

The detector is monophonic (dominant pitch). Clean single-note lines work best.

## Important limitations (current prototype)

- No calibration UI yet.
- Frequency bands are hardcoded.
- Chords/noisy input can cause unstable movement.
- Uses the Java Sound default input device only.

## Troubleshooting

- **Nothing happens when I press P:**
    - Make sure the mod jar is in `mods/` and Minecraft is running Fabric 1.21.10.
- **Movement is wrong or jittery:**
    - Lower room noise, reduce reverb, and play one note at a time.
- **No microphone detected:**
    - Set your desired input as the OS default recording device and restart Minecraft.
- **Build fails in your environment:**
    - Verify Java + Gradle compatibility for your local setup before building.

## Developer notes

- Prototype pitch detection: lightweight autocorrelation.
- Mic capture: Java Sound `TargetDataLine`.
- Main client entrypoint: `PianoControlsClient`.
