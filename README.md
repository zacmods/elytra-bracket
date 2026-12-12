# Elytra Bracket

By **ZacMods**. A Fabric mod for Minecraft Java Edition 26.4. It needs Fabric API and nothing else. It does not use Trinkets, Curios or any extra slot mod.

The Elytra Bracket is an elytra built as a frame that holds a chestplate. It goes in your normal chest slot. When you wear it, your character shows both the elytra wings and the chestplate, and both of them work.

## How to get one

Put an **Elytra** and an **Iron Chain** in a crafting grid. The bracket keeps the elytra's damage, enchantments and name.

## How to use it

- **Fit a chestplate:** in any inventory, pick up a chestplate and **right-click** it onto the bracket. This works while the bracket is in your chest slot too.
- **Swap chestplates:** right-click a different chestplate onto the bracket. The old one comes back onto your cursor.
- **Take the chestplate out:** **right-click** the bracket with an empty cursor.
- **Move the bracket:** left-click it as usual. The chestplate stays inside it.
- **Quick fit while wearing it:** hold a chestplate and right-click in the world. **Sneak + right-click** swaps the whole chest slot, as in vanilla.

## What works while it is worn

- Gliding, firework boosting, elytra durability, repairing with Phantom Membrane, and Unbreaking/Mending on the bracket all work like a normal elytra.
- You get the chestplate's armor, toughness and knockback resistance. They also show in the bracket's tooltip.
- The chestplate's enchantments apply: Protection, Thorns, Fire Protection and the rest.
- The chestplate wears down when you take hits, the same as normal. If it breaks, the bracket is left empty.
- **Mending works as if the bracket and chestplate were one item.** XP first repairs your Mending gear as usual (the bracket's elytra durability included). Any XP left over repairs the chestplate inside, as long as either the bracket or the chestplate has Mending.
- Trims, leather dye and enchantment glint show on the player.
- The inventory icon shows the real chestplate inside the frame.
- If a dropped bracket burns or gets blown up, the chestplate inside drops out instead of being lost.

## Things to know

- Take the chestplates out before you combine two brackets in an anvil or crafting grid. Only one bracket's chestplate survives the merge.
- Piglins do not count a golden chestplate that is inside a bracket.

## Building

GitHub Actions builds the jar on every push (see `.github/workflows/build.yml`). To build on your own computer, install Java 25 and run `./gradlew build`. The jar ends up in `build/libs/`.

## Technical notes

- The chestplate is stored on the bracket in the data component `elytrabracket:stored_chestplate`.
- Required client mixin: `HumanoidArmorLayer#renderArmorPiece` draws the fitted chestplate.
- Optional mixins (the game still starts if a future update breaks them):
  - `EnchantmentHelper`, which applies the chestplate's enchantments.
  - `ExperienceOrb`, which sends leftover Mending XP to the chestplate.
  - `ItemModelResolver`, which draws the chestplate in the icon. Without it, the icon falls back to a plain "filled" texture.

MIT License. Copyright (c) 2026 ZacMods.
