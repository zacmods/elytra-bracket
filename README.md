# Armor Brackets

By **ZacMods**. A Forge mod for Minecraft Java Edition 26.1, 26.1.1 and 26.1.2. It needs Forge and nothing else. It does not use Curios or any extra slot mod.

This is the Forge branch. The Fabric version lives on `main`, and each loader and Minecraft version has its own branch (see [Branches](#branches)).

A bracket is a frame that goes in a normal armor slot, holds your normal armor piece, and adds something of its own. The armor inside still shows on your character and still protects you.

| Bracket | Slot | Holds | Adds |
|---|---|---|---|
| **Elytra Bracket** | Chest | a chestplate | Elytra wings and gliding |
| **1-Up Pants** | Legs | leggings + up to 64 Totems of Undying | one extra life per totem, with a counter beside your hearts |
| **Beacon Head** | Head | a helmet | one beacon effect wherever you go |
| **Snowshoes** | Feet | boots | walking on powder snow, and no freezing |

## Recipes

- **Elytra Bracket:** an Elytra + an Iron Chain, anywhere in a crafting grid. The bracket keeps the elytra's damage, enchantments and name.
- **1-Up Pants:** iron chains in a leggings shape with a Totem of Undying in the top middle. They come with that totem loaded, so they start at 1 life.
  ```
  C T C
  C   C
  C   C
  ```
- **Beacon Head:** iron chains in a helmet shape, a Beacon on top, and a block in the middle that picks the power:
  ```
  C B C
  C M C
  ```
  | Block | Power |
  |---|---|
  | Emerald | Speed |
  | Gold | Haste |
  | Iron | Jump Boost |
  | Diamond | Strength |
  | Netherite | Resistance |
  | Amethyst | Regeneration |
- **Snowshoes:** iron chains in a boots shape with a piece of Leather in the top middle:
  ```
  C L C
  C   C
  ```
- **Change a Beacon Head's power:** use a Smithing Table. Put the Beacon Head in the middle slot and a different block on the right. Any helmet inside stays in place.
- **Level II:** use a Smithing Table. Put the Beacon Head in the middle slot and a Nether Star on the right.

## How to use them

- **Fit armor:** in any inventory, pick up the armor piece and **right-click** it onto the bracket. This works while the bracket is worn too. If a piece is already inside, the two swap.
- **Add a life (1-Up Pants):** right-click a Totem of Undying onto the pants.
- **Take things out:** **right-click** the bracket with an empty cursor. The armor comes out first. Once 1-Up Pants have no leggings in them, each click takes out one totem.
- **Move a bracket:** left-click it as usual. Everything inside stays with it.
- **Quick fit while wearing one:** hold the armor piece (or a totem, for the pants) and right-click in the world. **Sneak + right-click** swaps the whole armor slot, as in vanilla.

## What works

- You get the armor's protection, toughness and knockback resistance, and its enchantments work: Protection, Thorns, Respiration, Swift Sneak and the rest.
- The armor inside wears down when you take hits. If it breaks, the bracket is left empty.
- **Mending:** XP repairs your Mending gear as usual first, including the Elytra Bracket. Any XP left over repairs the armor inside a worn bracket, as long as either the bracket or the armor has Mending.
- Trims, leather dye and enchantment glint all show on the player.
- Piglins count a golden piece inside a worn bracket, the same as gold worn directly.
- Each inventory icon shows the real armor piece inside its frame.
- **1-Up Pants** save you from death the same way a Totem of Undying does. A totem in your hand is used first. While the pants hold lives, a small totem with a count (for example **x3**) appears just left of your hearts.
- **Snowshoes** let you walk on powder snow and keep you from freezing, as leather boots do, whatever boots are inside. Sneak to sink into powder snow, as usual.
- **Beacon Head** refreshes its effect every second while you wear it, and the effect goes away as soon as you take it off. It never replaces a stronger or longer effect, such as one from a real beacon or a potion.
- If a dropped bracket burns or gets blown up, the armor and totems inside drop out instead of being lost.

## Things to know

- Take the armor out before you combine two Elytra Brackets in an anvil or crafting grid. Only one bracket's chestplate survives the merge.

## Building and testing

GitHub builds the jar on every push (`.github/workflows/build.yml`). The boot test (`.github/workflows/boot-test.yml`) starts a real server and a real client with the mod on each supported Forge build (Forge 64 for 26.1.2, Forge 63 for 26.1.1, Forge 62 for 26.1), and fails if anything crashes or a mixin or data file doesn't load. To build on your own computer, install Java 25 and run `./gradlew build`. The jar ends up in `build/libs/`. `./gradlew runClient` and `./gradlew runServer` start the game with the mod.

## Branches

| Branch | Loader | Minecraft | Jar |
|---|---|---|---|
| `main` | Fabric | 26.4, 26.4.1 | `armor-brackets-1.1.0+26.4.jar` |
| `mc-26.3` | Fabric | 26.3 | `armor-brackets-1.1.0+26.3.jar` |
| `mc-26.2` | Fabric | 26.2 | `armor-brackets-1.1.0+26.2.jar` |
| `mc-26.1` | Fabric | 26.1, 26.1.1, 26.1.2 | `armor-brackets-1.1.0+26.1.jar` |
| `neoforge-26.4` | NeoForge | 26.4, 26.4.1 | `armor-brackets-neoforge-1.1.0+26.4.jar` |
| `neoforge-26.3` | NeoForge | 26.3 | `armor-brackets-neoforge-1.1.0+26.3.jar` |
| `neoforge-26.2` | NeoForge | 26.2 | `armor-brackets-neoforge-1.1.0+26.2.jar` |
| `neoforge-26.1` | NeoForge | 26.1, 26.1.1, 26.1.2 | `armor-brackets-neoforge-1.1.0+26.1.jar` |
| `forge-26.4` | Forge | 26.4, 26.4.1 | `armor-brackets-forge-1.1.0+26.4.jar` |
| `forge-26.3` | Forge | 26.3 | `armor-brackets-forge-1.1.0+26.3.jar` |
| `forge-26.2` | Forge | 26.2 | `armor-brackets-forge-1.1.0+26.2.jar` |
| `forge-26.1` | Forge | 26.1, 26.1.1, 26.1.2 | `armor-brackets-forge-1.1.0+26.1.jar` |

## Technical notes

- Data components: `armorbrackets:stored_armor`, `armorbrackets:totems`, `armorbrackets:beacon_effect`, `armorbrackets:beacon_level`.
- Forge events used: `PlayerInteractEvent.RightClickItem` (quick fit), `LivingDamageEvent` (armor wear, damage after armor), `LivingDeathEvent` (1-Up Pants fallback), `LivingEquipmentChangeEvent` and `TickEvent.ServerTickEvent.Post` (Beacon Head), `BuildCreativeModeTabContentsEvent`, and on the client `ItemTooltipEvent` and `AddGuiOverlayLayersEvent` (a HUD layer after the hotbar group).
- Fitting armor in inventories uses the vanilla `Item#overrideOtherStackedOnMe` hook, the one bundles use.
- The Beacon Head level II recipe uses this mod's `armorbrackets:level_one_beacon_head` ingredient, so it only accepts level I heads. A Beacon Head with no `beacon_level` counts as level I.
- Forge needs `pack.mcmeta` in the mod to load its data and assets; it carries the pack format of this Minecraft version.
- Mixin configs are listed in the jar's manifest (`MixinConfigs`). They use `compatibilityLevel` `JAVA_21` because Forge's bundled Mixin doesn't know `JAVA_25` yet; the code itself is Java 25.
- Required client mixin: `HumanoidArmorLayer#renderArmorPiece` draws the fitted armor.
- Required mixin: `PowderSnowBlock#canEntityWalkOnPowderSnow` lets Snowshoes stand on powder snow. Freeze immunity comes from the `minecraft:freeze_immune_wearables` item tag.
- Optional mixins (the game still starts if a future update breaks them):
  - `EnchantmentHelper`, which applies the fitted armor's enchantments, including to other mods that ask for an enchantment's level.
  - `ExperienceOrb`, which handles Mending for the fitted armor.
  - `LivingEntity#checkTotemDeathProtection`, which lets 1-Up Pants save you at the same moment a held totem would. Without it, `LivingDeathEvent` still saves you, but the death sound plays first.
  - `PiglinAi#isWearingSafeArmor`, which lets Piglins count gold inside a bracket.
  - `ItemModelResolver`, which draws the armor in the icon.

MIT License. Copyright (c) 2026 ZacMods.
