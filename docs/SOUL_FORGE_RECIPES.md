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
| `result` | What it makes. Item components work here. | required |
| `time` | Craft time in ticks. 20 ticks is 1 second. | 200 |
| `energy` | Total FE, spread evenly over the craft. | 20000 |

- An item with a recipe can no longer be made soulbound, so avoid tools, weapons and armor.
- To remove a built-in recipe, override its file in `data/grimsoul/recipe/forge/`.
- JEI and EMI show your recipes automatically.
