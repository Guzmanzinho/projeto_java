# Crystal Cavern — assets

Pixel-art assets for the LibGDX starter. Transparent sprites are PNGs.

## Background

- `bg.png`: 1280×720 cave background.

## Animated spritesheets

Each animated object is one horizontal PNG with four equal frames ordered left-to-right. Split the sheet into 4 columns and 1 row when implementing `Animator`.

- `player.png`: player walk cycle (1772×443; frames are 443×443).
- `rock.png`: tumbling boulder (1772×443; frames are 443×443).
- `crystal.png`: crystal pulse (1448×362; frames are 362×362).
- `creature.png`: bat wing flap (1448×362; frames are 362×362).
- `tool.png`: pickaxe rotation (1448×362; frames are 362×362).

## Other sprites

- `sparkle.png`: optional collection effect.
- `heart.png`: optional HUD life icon.
- `platform.png`: optional floor/platform.
- `sprite_atlas.png`: reference atlas with the original base artwork.

The template does not implement spritesheet loading or animation. These files are inputs for the students to use while implementing the classes. Remember to dispose loaded textures.
