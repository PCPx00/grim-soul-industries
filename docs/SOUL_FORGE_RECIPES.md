# Adding Soul Forge recipes

Put a JSON file in a data pack at `data/<namespace>/recipe/<name>.json`:

```json
{
  "type": "grimsoul:soul_forge",
  "ingredient": { "item": "minecraft:amethyst_shard" },
  "count": 16,
  "soul_steel": 0,
  "result": { "id": "minecraft:echo_shard", "count": 1 },
  "time": 400,
  "energy": 120000
}
```

| Field | Meaning | Default |
| --- | --- | --- |
| `ingredient` | The item for the work slot. Use `"item"` or `"tag"`. | required |
| `count` | How many of the ingredient one craft uses (1 to 64). | 1 |
| `soul_steel` | How much Soul Steel one craft uses (0 to 64). | 1 |
| `catalyst` | An item for the second slot instead of Soul Steel, written like `ingredient`. `soul_steel` then says how many of it are used. | Soul Steel |
| `essence` | Soul Essence one craft uses, in mB (0 to 16000). | 0 |
| `keep_components` | `true` keeps the ingredient's enchantments, name and damage on the result. | false |
| `result` | What it makes. Item components work here. | required |
| `time` | Craft time in ticks. 20 ticks is 1 second. | 200 |
| `energy` | Total FE, spread evenly over the craft. | 20000 |

- An item with a recipe can no longer be made soulbound, so avoid tools, weapons and armor. A recipe with a `catalyst` is the exception: it only applies while the catalyst is in the slot.
- To remove a built-in recipe, override its file in `data/grimsoul/recipe/forge/`.
- JEI and EMI show your recipes automatically.

An upgrade that uses its own catalyst and Soul Essence, and keeps the enchantments:

```json
{
  "type": "grimsoul:soul_forge",
  "ingredient": { "item": "minecraft:netherite_sword" },
  "soul_steel": 1,
  "catalyst": { "item": "grimsoul:wither_heart" },
  "essence": 4000,
  "keep_components": true,
  "result": { "id": "grimsoul:soul_scythe", "count": 1 },
  "time": 1200,
  "energy": 200000
}
```
