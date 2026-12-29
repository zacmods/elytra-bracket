# Armor Brackets

By **ZacMods**. A Fabric mod for Minecraft Java Edition 1.21.4. It needs Fabric API and nothing else. It does not use Trinkets, Curios or any extra slot mod.

A bracket is a frame that goes in a normal armor slot, holds your normal armor piece, and adds something of its own. The armor inside still shows on your character and still protects you.

| Bracket | Slot | Holds | Adds |
|---|---|---|---|
| **Elytra Bracket** | Chest | a chestplate | Elytra wings and gliding |
| **1-Up Pants** | Legs | leggings + up to 64 Totems of Undying | one extra life per totem, with a counter beside your hearts |
| **Beacon Head** | Head | a helmet | one beacon effect wherever you go |
| **Snowshoes** | Feet | boots | walking on powder snow, and no freezing |

## Recipes

- **Elytra Bracket:** an Elytra + a Chain, anywhere in a crafting grid. The bracket keeps the elytra's damage, enchantments and name.
- **1-Up Pants:** chains in a leggings shape with a Totem of Undying in the top middle. They come with that totem loaded, so they start at 1 life.
  ```
  C T C
  C   C
  C   C
  ```
- **Beacon Head:** chains in a helmet shape, a Beacon on top, and a block in the middle that picks the power:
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

GitHub builds the jar on every push (`.github/workflows/build.yml`). The boot test (`.github/workflows/boot-test.yml`) starts a real server and a real client with the mod, and fails if anything crashes or a mixin or data file doesn't load. To build on your own computer, install Java 25 (Loom needs it to run; the mod itself is compiled for Java 21) and run `./gradlew build`. The jar ends up in `build/libs/`.

## Technical notes

- 1.21.4 is still obfuscated, so this branch builds with the remapping Loom plugin and Mojang's official mappings. Differences from the 1.21.5 branch:
  - Item layers have no transform of their own, so `LayerRenderStateMixin` scales the armor's layers inside `LayerRenderState#render` to draw them in the frame.
  - The Elytra Bracket's `crafting_transmute` recipe gives its result as a plain item id.
  - The enchantment tooltip call has no component argument.
  - As on 1.21.5, the life counter is a HUD layer (`HudLayerRegistrationCallback`) at vanilla's heart height.
- Data components: `armorbrackets:stored_armor`, `armorbrackets:totems`, `armorbrackets:beacon_effect`, `armorbrackets:beacon_level`.
- Required client mixin: `HumanoidArmorLayer#renderArmorPiece` draws the fitted armor.
- Inventory right-clicks use the vanilla `Item#overrideOtherStackedOnMe` hook (the one bundles use), because Fabric API for 1.21.4 has no `ItemClickBehaviorCallback`.
- Required mixin: `PowderSnowBlock#canEntityWalkOnPowderSnow` lets Snowshoes stand on powder snow. Freeze immunity comes from the `minecraft:freeze_immune_wearables` item tag.
- Optional mixins (the game still starts if a future update breaks them):
  - `EnchantmentHelper`, which applies the fitted armor's enchantments, including to other mods that ask for an enchantment's level.
  - `ExperienceOrb`, which handles Mending for the fitted armor.
  - `ItemModelResolver` and `LayerRenderState`, which draw the armor in the icon.
  - `PiglinAi#isWearingSafeArmor`, which lets Piglins count gold inside a bracket.
  - `ItemModelResolver`, which draws the armor in the icon.

MIT License. Copyright (c) 2026 ZacMods.
