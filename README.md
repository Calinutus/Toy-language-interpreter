A desktop Minesweeper implementation in Python split into separate modules for game logic, display rendering, menus, input movement, and timers. Supports multiple board sizes based on difficulty level as well as a timed endless mode.

### Key Details
- Separates core board state and win/loss detection (`game_logic.py`) from rendering (`display.py`, `screen.py`) and main loop control (`game_run.py`).
- Scales board dimensions dynamically based on the selected difficulty level (`menu.py`).
- Tracks elapsed time and countdowns in endless mode (`timer.py`) and blocks player actions upon game over (`movement.py`).
- Uses custom tile graphics stored in `asseturi/tiles`.

### Tech Stack
- Python 3 (see imports in `game_run.py` / `display.py` for GUI library dependency)

### Run Locally
1. Clone the repository and enter the project directory:
   ```bash
   git clone [https://github.com/Daria3006/minesweeper.git](https://github.com/Daria3006/minesweeper.git)
   cd minesweeper
   ```
2. Install required Python packages if used (e.g., `pip install pygame`) and start the game:
   ```bash
   python game_run.py
