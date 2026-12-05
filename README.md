# 🐍 Number Snake — Console Arcade Game in Java

![Java](https://img.shields.io/badge/Java-17+-orange?logo=openjdk)
![Console](https://img.shields.io/badge/UI-Enigma%20Console-blue)
![Data Structures](https://img.shields.io/badge/Focus-Custom%20Data%20Structures-green)

A real-time console-based arcade game built in Java using **Enigma Console** and custom-implemented data structures (**Singly Linked List, Doubly Linked List, Queue, Stack**). Navigate a maze, collect treasures, deploy traps against autonomous number-eating snakes, outscore an AI opponent, and record your best runs on a persistent leaderboard.

> PBL II — Project 2 · Ensar Bulut

---

## 🎮 Gameplay Overview

- **Player (`P`)**: Move through the maze with the arrow keys, collect numbers/treasures (`1`, `2`, `3`) and traps (`@`), manage energy & life, and survive collisions with enemies.
- **Autonomous Snakes (`S`)**: Spawn from the input queue, roam the board eating numbers to grow, reverse direction when blocked, and can be eliminated with traps.
- **AI Opponent (`C`)**: Pathfinds toward targets on the board using a stack-based path tracker.
- **Input Queue**: Periodically spawns new numbers, traps, and snakes onto the map from a circular queue shown on the right-hand HUD.
- **High Score Table**: Reads and updates persistent scores in `src/pbb_project2/HighScoreTable.txt` when a run ends.

## 🧱 Custom Data Structures & Architecture

| Component | File(s) | Role |
|---|---|---|
| Entry & Game Loop | `NumberSnakeTest.java`, `NumberSnake.java` | Initializes Enigma Console (`100x30`), runs the delta-time loop and renders entities |
| Board & Spawner | `Board.java`, `Coordinate.java` | Loads `map.txt`, manages the 2D grid, HUD timer, and periodic spawn queue |
| Player & Traps | `Player.java`, `Trap.java` | Keyboard controls (`KeyListener`), energy/life/invincibility, trap placement |
| Snakes | `Snake.java`, `SnakeController.java` | Multi-segment snake movement, growth, reversing, and collision handling |
| AI Opponent | `Computer.java` | Target selection and movement across the maze |
| Leaderboard | `HighScoreTable.java`, `HighScoreTable.txt` | Sorted high-score persistence using a doubly linked list |
| Data Structures | `SLL.java`, `SLLNode.java`, `DLL.java`, `Queue.java`, `Stack.java` | Custom implementations used by snakes, input queue, AI pathing, and leaderboard |

## 📁 Project Structure

```
number-snake-game/
├── src/
│   └── pbb_project2/
│       ├── NumberSnakeTest.java   # Entry point
│       ├── NumberSnake.java       # Main game loop & renderer
│       ├── Board.java
│       ├── Player.java
│       ├── Computer.java
│       ├── Snake.java
│       ├── SnakeController.java
│       ├── Trap.java
│       ├── Coordinate.java
│       ├── HighScoreTable.java
│       ├── HighScoreTable.txt
│       ├── SLL.java
│       ├── SLLNode.java
│       ├── DLL.java
│       ├── Queue.java
│       └── Stack.java
├── lib/                           # Place enigma-console JAR here
├── map.txt                        # Maze layout (# = wall, space = walkable)
├── .gitignore
└── README.md
```

## ⚙️ Requirements

- **JDK 17+** (or JDK 8+)
- **Enigma Console** (`enigma.jar`) placed in `lib/`
- A `map.txt` maze file in the project root directory (`#` for walls, spaces for walkable tiles)

## 🚀 Build & Run

### Command Line (Windows PowerShell)
```powershell
javac -d bin -cp "lib/*" (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "bin;lib/*" pbb_project2.NumberSnakeTest
```

### Command Line (Linux / macOS)
```bash
javac -d bin -cp "lib/*" $(find src -name "*.java")
java -cp "bin:lib/*" pbb_project2.NumberSnakeTest
```

### Eclipse / IntelliJ
1. Import the folder as a Java project and set `src` as the source folder.
2. Add the Enigma Console `.jar` from `lib/` to the build path / module dependencies.
3. Ensure `map.txt` is in the project root (working directory).
4. Run `pbb_project2.NumberSnakeTest`.
