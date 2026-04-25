# 🗺️ 2D Adventure — Top-Down RPG

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/Swing-GUI-007396?style=for-the-badge&logo=java&logoColor=white" />
  <img src="https://img.shields.io/badge/OOP-Project-6DB33F?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Status-Complete-2ea44f?style=for-the-badge" />
</p>

> A top-down 2D adventure game built entirely in **Java (Swing / AWT)** as an Object-Oriented Programming course project. Explore a large tile-based world, collect keys, unlock doors, find speed boots, and reach the treasure chest — all while the clock is ticking!

---

## 📑 Table of Contents

- [Gameplay Overview](#-gameplay-overview)
- [OOP Concepts Demonstrated](#-oop-concepts-demonstrated)
- [Project Structure](#-project-structure)
- [Architecture](#-architecture)
- [Classes & Responsibilities](#-classes--responsibilities)
- [Game Objects](#-game-objects)
- [Controls](#-controls)
- [How to Run](#-how-to-run)
- [World & Technical Specs](#-world--technical-specs)
- [Course Info](#-course-info)

---

## 🎮 Gameplay Overview

You control a character navigating a large **50×50 tile world**. The goal is simple:

1. 🗝️ **Collect Keys** scattered across the map
2. 🚪 **Unlock Doors** blocking your path (each door costs one key)
3. 👟 **Pick up Boots** to permanently increase your movement speed
4. 📦 **Reach the Chest** to win the game

The **HUD** displays your current key count and elapsed play time. Upon winning, your final time is shown on screen with a congratulations message.

---

## 🧠 OOP Concepts Demonstrated

| Concept | Where Applied |
|---|---|
| **Inheritance** | `Player` extends `Entity`; `OBJ_Key`, `OBJ_Door`, `OBJ_Boots`, `OBJ_chest` all extend `SuperObject` |
| **Encapsulation** | Each class manages its own state (position, speed, image, collision area) |
| **Abstraction** | `Entity` and `SuperObject` define shared contracts for all game entities and interactive objects |
| **Polymorphism** | `SuperObject.draw()` is called uniformly on all object types; `pickUpObject()` dispatches on object name |
| **Composition** | `GamePanel` composes `TileManager`, `CollisionChecker`, `AssetSetter`, `UI`, `Sound`, and `Player` |
| **Game Loop Pattern** | `GamePanel implements Runnable` — fixed-timestep loop running at 60 FPS via a dedicated `Thread` |
| **Observer-like Input** | `KeyHandler` captures keyboard state flags polled by the game loop each tick |

---

## 📁 Project Structure

```
2D Game/
│
└── src/
    │
    ├── main/                         # Core engine
    │   ├── Main.java                 # Entry point — creates JFrame and starts the game
    │   ├── GamePanel.java            # Central hub: game loop, rendering, subsystem references
    │   ├── KeyHandler.java           # Keyboard input state tracker
    │   ├── CollisionChecker.java     # Tile & object collision detection
    │   ├── AssetSetter.java          # Places all game objects into the world
    │   ├── UI.java                   # HUD (key counter, timer) and win screen renderer
    │   └── Sound.java                # Audio playback (background music + sound effects)
    │
    ├── entity/                       # Entity hierarchy
    │   ├── Entity.java               # Base class: position, speed, sprite frames, collision box
    │   └── Player.java               # Player logic: movement, animation, object pick-up
    │
    ├── object/                       # Interactive world objects
    │   ├── SuperObject.java          # Base class for all pickable/collidable objects
    │   ├── OBJ_Key.java              # Collectible key
    │   ├── OBJ_Door.java             # Locked door (requires a key)
    │   ├── OBJ_Boots.java            # Speed power-up
    │   └── OBJ_chest.java            # Treasure chest — triggers win condition
    │
    ├── tile/                         # Tile-map system
    │   ├── Tile.java                 # Data model: image + collision flag
    │   └── TileManager.java          # Loads tile images, reads map file, renders visible tiles
    │
    └── res/                          # Resources
        ├── maps/
        │   ├── world01.txt           # Full 50×50 tile map (main world)
        │   └── map01.txt             # Alternate/test map
        ├── tiles/                    # Tile sprite images (grass, water, road, wall, etc.)
        ├── player/                   # Player walk-cycle sprites (8 frames: 4 directions × 2)
        ├── objects/                  # Object sprites (key, door, boots, chest)
        └── sound/                    # Audio files (background music, pick-up SFX, fanfare)
```

---

## 🏗️ Architecture

```
Main
 └── JFrame
      └── GamePanel  (Runnable — 60 FPS game loop)
           ├── TileManager       → loads & renders tile map
           ├── CollisionChecker  → tile + object AABB collision
           ├── AssetSetter       → spawns objects at world coordinates
           ├── UI                → HUD (keys, timer) + win screen
           ├── Sound  ×2         → background music loop + one-shot SFX
           └── Player  (extends Entity)
                └── SuperObject[]  (OBJ_Key, OBJ_Door, OBJ_Boots, OBJ_chest)
```

The game loop follows the **Update → Render** pattern:
1. `update()` — advances player position, checks collisions, handles pick-ups
2. `paintComponent()` — draws tiles → objects → player → UI (in Z-order)

---

## 📋 Classes & Responsibilities

### `Main.java`
Creates the `JFrame` window (`"2D Adventure"`), adds `GamePanel`, calls `setupGame()` and `startGameThread()`.

### `GamePanel.java`
The heart of the engine. Holds global constants (tile size, screen/world dimensions, FPS), owns all subsystem instances, and runs the game loop via `Runnable`.

| Constant | Value | Meaning |
|---|---|---|
| `origionalTileSize` | 16 px | Base sprite size |
| `scale` | 3× | Render scale factor |
| `tileSize` | 48 px | Final rendered tile size |
| Screen | 768 × 576 px | 16 × 12 tiles visible |
| World | 50 × 50 tiles | Total map size |
| FPS | 60 | Target frame rate |

### `Entity.java`
Abstract base for game characters. Stores world position (`worldx`, `worldy`), `speed`, 8 directional sprite frames, animation counters, and a `Rectangle solidArea` for collision.

### `Player.java`
Extends `Entity`. Handles:
- **Movement** — reads `KeyHandler` flags, updates world position
- **Animation** — alternates between sprite frames every 12 ticks
- **Collision** — delegates to `CollisionChecker` before moving
- **Interaction** — `pickUpObject()` handles all four object types

### `CollisionChecker.java`
- `checkTile()` — looks up the two tile corners ahead of the entity and sets `collisionOn` if either tile has `collision = true`
- `checkObject()` — AABB intersection test against every active `SuperObject`; returns the index of the hit object (or `999` for none)

### `TileManager.java`
Reads a plain-text map file (space-separated tile indices), loads tile images from resources, and renders only the tiles visible within the camera frustum (player-centered viewport).

### `UI.java`
Draws the HUD during gameplay (key icon + count, elapsed time) and the win screen ("You found the treasure!", play time, "Congratulations!") when `gameFinished` is set. Also handles timed 2-second pop-up messages.

### `Sound.java`
Wraps Java's `Clip` API for audio. Supports `play()`, `loop()`, and `stop()`. Two `Sound` instances in `GamePanel` separate looping background music from one-shot sound effects.

### `AssetSetter.java`
Defines the static world layout by placing objects at specific tile coordinates:

| Slot | Object | World Position (tile) |
|---|---|---|
| 0–2 | 🗝️ Key × 3 | (23,7), (23,40), (38,8) |
| 3–5 | 🚪 Door × 3 | (10,11), (8,28), (12,22) |
| 6 | 📦 Chest | (10,7) |
| 7 | 👟 Boots | (37,42) |

---

## 🧩 Game Objects

| Object | Class | Effect on Player |
|---|---|---|
| 🗝️ **Key** | `OBJ_Key` | `hasKey++`; removed from world; plays pick-up SFX |
| 🚪 **Door** | `OBJ_Door` | If `hasKey > 0`: door removed, `hasKey--`; else message shown |
| 👟 **Boots** | `OBJ_Boots` | `speed += 2`; removed from world; plays SFX |
| 📦 **Chest** | `OBJ_chest` | Sets `gameFinished = true`; stops music; plays fanfare |

All objects extend `SuperObject` and are rendered relative to the player's screen position using the camera offset formula:
```
screenX = worldX - player.worldx + player.screenX
```

---

## 🎮 Controls

| Key | Action |
|---|---|
| `↑` / `W` | Move Up |
| `↓` / `S` | Move Down |
| `←` / `A` | Move Left |
| `→` / `D` | Move Right |

> The player is always centered on screen. The **world scrolls** around the player.

---

## 🚀 How to Run

### Prerequisites
- **Java JDK 17+** installed
- Any Java-compatible IDE (IntelliJ IDEA, Eclipse, VS Code with Java extension)

### Option 1 — IDE (Recommended)

1. Open the project root in your IDE
2. Set the **source root** to `src/`
3. Run `src/main/Main.java`

### Option 2 — Command Line

```bash
# From the project root (2D Game/)
javac -d out -sourcepath src src/main/Main.java
java -cp out main.Main
```

> **Note:** Resource files (`/res/`) must be on the classpath. If running from command line, copy the `res/` folder into `out/` or adjust your classpath accordingly.

---

## 🌍 World & Technical Specs

| Property | Value |
|---|---|
| **Window Size** | 768 × 576 pixels (fixed, non-resizable) |
| **World Size** | 50 × 50 tiles (2,400 × 2,400 px) |
| **Tile Size** | 48 × 48 px (16 px base × 3× scale) |
| **Frame Rate** | 60 FPS (nanosecond-precision game loop) |
| **Rendering** | Double-buffered `JPanel` with `Graphics2D` |
| **Map Format** | Plain-text `.txt` file, space-separated tile indices |
| **Audio** | Java `javax.sound.sampled.Clip` |
| **Max Objects** | 10 simultaneous world objects |

---

## 🎓 Course Info

| Field | Detail |
|---|---|
| **Course** | Object-Oriented Programming (OOP) |
| **Project** | 2D Top-Down Adventure Game |
| **Language** | Java |
| **GUI Library** | Java Swing / AWT |
| **Status** | ✅ Completed |

---

<p align="center">
  Built with ☕ Java · 🖼️ Swing · 🎵 javax.sound
</p>
