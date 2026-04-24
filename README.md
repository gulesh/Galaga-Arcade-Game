# GALAGA - Arcade Game

### How to Play
1. Run the Galaga file to start the game.
2. Follow the instructions on the screen to play the game.

### Features

1. The user plays by moving the Falcon at the bottom of the screen. Currently, the ship only moves left or right.

   #### Falcon Ship
    1. The Falcon shoots missiles upward when the `space` key is pressed.
    2. The Falcon has a shield that it can use by pressing the `L` key.
    3. When shielded, the ship will not lose a life and can take 10 hits.
    4. Each Falcon has three lives and one shield at the beginning of the game.
    5. The user get a new shield at each level.
    6. The game is over when no lives are left.
    #####
2. The game has three types of enemy ships.

   #### Normal Ship
    1. Static ship.
    2. Shoots bullets downward.
    3. Spawned at each level; the game has 4 such ships.
    4. It only takes one missile to destroy these ships.
   5. The speed with which the missiles move increase at every level

   #### Sniper Ship
    1. Static but changes orientation.
    2. Shoots bombs toward the Falcon with precision.
    3. The game has two such ships; they enter the game at level 2.
    4. The user needs to hit these ships three times to destroy them.

   #### Freezer Ship
    1. Constantly moving.
    2. Toggles between visibility and invisibility.
    3. Fires missiles that are not as precise as the Sniper’s.
    4. When they hit, these missiles freeze the user’s ship for 60 frames. The user’s ship loses all functionality.
    5. The user needs to hit this ship five times to destroy it, and it can only be hit when visible.
    6. This ship is spawned on level 3.
    #####
3. Other Features
    1. Score and level are displayed in the top-right corner.
    2. Ship lives are displayed in the bottom-right corner of the playing field.
    3. Remaining shields are displayed in the bottom-left corner of the playing field.

### Possible Add-Ons
1. Add new missiles that the user’s ship can fire.
2. Add a damage value to each missile to differentiate each hit. Currently, every hit has a value of 1
3. Add jumping to avoid enemy missiles.
4. Improve enemy ship spawning to avoid overlaps between enemy ships.
