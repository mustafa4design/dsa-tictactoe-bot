# Tic-Tac-Toe vs Bot (DSA Lab Project)

Java Swing game. You play X against a bot (O).

## Features
- 3 difficulty modes: Easy, Medium, Hard (unbeatable)
- Undo button
- Live scoreboard
- Ego-hurt popup when the bot wins, with a REMATCH button
- Dark modern GUI

## Data structures used (from our labs)
| Topic | File | Use |
|---|---|---|
| 2D Array | Board.java | The 3x3 board |
| Linear Search | Board.java, Bot.java | Win check, threat scan |
| Singly Linked List | MoveStack.java | Nodes that point to the next node |
| Stack (LIFO) | MoveStack.java | Undo |
| Bubble Sort | Bot.java | Ranks moves (Medium) |
| Tree (Game Tree / Minimax) | Bot.java | Unbeatable bot (Hard) |
| Hash Function + Linear Probing | HashTable.java | Bot remembers solved boards |

## Run in VS Code
1. Install JDK and the "Extension Pack for Java" (Microsoft).
2. File > Open Folder > select this folder.
3. Open `TicTacToeGame.java` and click Run (top right).

## Run in terminal
```
javac *.java
java TicTacToeGame
```

## Screenshots
![Start](screenshots/01_start_medium.png)
![Hard](screenshots/02_hard_midgame.png)
![Loss popup](screenshots/03_loss_popup.png)
![Win](screenshots/04_human_wins.png)
