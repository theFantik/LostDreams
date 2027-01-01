# Lost Dreams

**Minecraft 1.21.1 · NeoForge 21.1.172 · Java 21 · Mod 0.0.1**

Sleep on a pillow to enter one of six dream dimensions. Build a portal to return on purpose, bind a thread to your bed for the way home, and fill in the pages of *Dream Mythology* as you explore.

![The striped sun setting behind the palms and neon grid of Retrowave](docs/screenshots/retrowave.png)

## Your first night

1. Install Lost Dreams and **GeckoLib 4.9.6** for NeoForge. **Just Enough Items** is optional. The development client uses JEI 19.21.0.247.
2. Craft **Dream Mythology** with a book and a feather in any arrangement. New chapters unlock for each player as they visit dimensions.
3. Use a **Pillow** on a bed, then sleep in it. A bed takes one pillow. A failed trip can leave a Sleep Paralysis creature beside the bed. Sleeping without a pillow also gives you a 40% chance of reaching the Null Zone.

| Pillow | Dreams reachable from the Overworld | Sleep Paralysis | Wake safely |
| --- | --- | ---: | ---: |
| Pillow | Null Zone 70% | 15% | 15% |
| Null Pillow | Skyblock, Surreal Asteroids or Giga Apartments, 30% each | 5% | 5% |
| Strange Pillow | Chess Dimension or Retrowave, 40% each | 10% | 10% |

Combine **Sleep Paralysis Blood** and three strings to make a **Bound Thread**. Use it on either half of a bed, then use it in the air to return. The thread starts with one use. Upgrade it with Null and then Strange Sleep Paralysis Blood for three and six uses respectively. A missing or blocked bed costs no uses.

## Dimensions and portals

Build an upright frame with a clear opening at least **2 blocks wide and 3 blocks high**. Use the matching activator on the inside edge. Stand in the portal to travel. Portals in their own destination lead back to the Overworld.

| Tier | Dimension | Frame | Activator |
| ---: | --- | --- | --- |
| 0 | Null Zone | Null Stone | Activated Coal |
| 1 | Skyblock | Blue, green or pink Knowledge Blocks | Strange Staff |
| 1 | Surreal Asteroids | Any of the six Surreal Rock colors | Strange Staff |
| 1 | Giga Apartments | Dusty Stone | Strange Staff |
| 2 | Chess Dimension | White, black, gray or light gray Chess Parts | King's Heart |
| 2 | Retrowave | Retrowave Stone | King's Heart |

- **Activated Coal** takes 20 seconds to cook on a lit Zircon Campfire.
- **Strange Staff** forms when you drop a blaze rod, a Meteor Core and a Strange Essence together in water. Opening a portal costs one durability.
- **King's Heart** drops from ordinary kings of either color. Save a second heart for the boss fight.

In both tier 2 worlds, each mob drops **one Nightmare Essence** on death. The dimension where it dies determines the drop. Recalling a summon gives no loot.

### Tier 0 · Null Zone

| The Null Zone | Lucid Sanctum |
| --- | --- |
| ![A rocky valley and tall pillars in the Null Zone](docs/screenshots/null-zone.png) | ![The Lucid Sanctum suspended beneath the clouds](docs/screenshots/lucid-sanctum.png) |
| A lit Zircon Campfire keeps Null Bugs and Lucid Wisps away. Collect antennae for the Null Pillow. | Climb a waterfall to the central altar. Bring 10 Lucid Essence to summon the Lucid Stalker and defeat it for the Fire Vortex. |

### Tier 1 · Islands, asteroids and apartments

| Skyblock | Surreal Asteroids | Giga Apartments |
| --- | --- | --- |
| ![A starter island with a tree and a chest above nearby islands](docs/screenshots/skyblock.png) | ![Colored asteroids against a star field](docs/screenshots/asteroids.png) | ![A narrow courtyard surrounded by apartment towers and bridges](docs/screenshots/apartments.png) |
| Start on your own island and bridge to neighboring islands for resources. | Watch for pursuing meteors. Collect Meteor Cores for the staff and mount. | Search furnished flats for supplies, explore the potato fields and dig for dust in the caves below. |

### Tier 2 · Chess Dimension and Retrowave

In **Retrowave**, follow the neon grid through palm groves and mine the stone beneath it. In the **Chess Dimension**, each square spans nine blocks. White and black pieces fight according to their capture patterns. Watch the lines between rooks and bishops before stepping onto the board.

| Chess Dimension | Fused Chess King |
| --- | --- |
| ![Black and white towers and stone chess pieces on terraced boards](docs/screenshots/chess.png) | ![The Fused Chess King preparing a fireball](docs/screenshots/fused-king.png) |

Sneak and use a **King's Heart** on a wild king in the Chess Dimension. Leave five blocks of clearance. The **Fused Chess King** starts with **720 HP**. At **360 HP** its army grows stronger, the floor spikes erupt faster and both hands fire projectiles.

Defeat the king to receive both relics.

- **Chess Eye of Fusion** — Use it on two opposite colors within 30 seconds. The first piece absorbs the second. Each fusion costs 2 of 12 durability. Defeating a wild fusion restores 2 durability and awards diamonds, an enchanted golden apple or a netherite ingot.
- **Summoning Grimoire** — Use it to call up to six allies, one at a time. They hunt monsters, defend you and attack enemies you hit. Fuse two allies of opposite colors to strengthen the first. Sneak and use the book to recall the army and split fused pairs.
- **Riding a knight** — Use an empty hand on your summoned knight. Steer with the movement keys, hold and release jump to leap, and sneak to dismount. Select the knight first when fusing allies to keep it as your mount.

## Development


Lost Dreams
=======

## ${\color{cyan}In \space final \space version  \space this \space mod \space will \space add:}$
### Tier ${\color{red}0}$ dimensions: ${\color{white}lucid}$
- null zone dimension <- 95% done
### Tier ${\color{green}1}$ dimensions: ${\color{orange}null}$
- skyblock dimension <- 85% done
- surreal asteroids dimension <- 85% done
- Giga Apartments dimension <- 70% done
### Tier ${\color{yellow}2}$ dimensions: ${\color{purple}(strange)}$
- retrowave dimension <- 30% done
- chess dimension <- 70% done
- toys dimension <- 0% done
### Tier ${\color{purple}3}$ dimensions: ${\color{red}nightmare}$
- ???
### Tier ${\color{magenta}4}$ (finale) dimensions:
- ???

Use JDK 21 and the included Gradle wrapper. On Windows replace `./gradlew` with `.\gradlew.bat`.

| Command | Purpose |
| --- | --- |
| `./gradlew runData` | Generate resources after cloning or changing a data provider. |
| `./gradlew runClient -PwithJei` | Launch with JEI. Omit `-PwithJei` for a client without JEI. |
| `./gradlew runGameTestServer -PlostDreamsGameTests` | Run gameplay tests after data generation in an isolated flat world with the dream dimensions. |
| `./gradlew build` | Package the mod in `build/libs`. Run without the test flag. |

**Roadmap** — The Toys dimension is planned for tier 2. Tiers 3 and 4 are reserved for future worlds.
