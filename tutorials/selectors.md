# Selectors

See also: [Selectors](/reference/grammar/selector/index), [Target Selector Expressions](/reference/grammar/expr/target_selector), [Target Selector Arguments](/reference/grammar/target_selector_arg/), [Reference Expressions](/reference/grammar/expr/atom/reference), [Assignment Expressions](/reference/grammar/expr/assignment)

In addition to reading and writing to variables, you can read and write directly to blocks, entities, and storage via selectors:

```HLMCL
ilist uuid := type:ilist(@entity @s UUID);
@block 2 7 1 Page := 0;
```

Block selectors take a position and path:

```HLMCL
@block 1 2 3 Items
```

The coordinates can be prefixed with `~` or `^` for [relative world coordinates](https://minecraft.wiki/w/Coordinates#Relative_world_coordinates) or [local coordinates](https://minecraft.wiki/w/Coordinates#Local_coordinates) respectively:

```HLMCL
@block ~0 ~-1 ~0 CustomName
```

::: note
Unlike commands, you must write `~` as `~0` and `^` as `^0`.
:::

You can also use expressions instead of hard-coding the coordinates:

```HLMCL
@block x y z {}
```

Entity selectors take a target selector as a string and a path:

```HLMCL
@entity "Alex" Motion
@entity "@n[type=$(entityType)]" Pos
```

Instead of using macros, you can also generate target selector strings directly using syntax very similar to Minecraft's:

```HLMCL
@entity @n[type=entityType] Pos
```

These function much like compounds, where string values must be wrapped in quotes but you can have any expression for more dynamic values. The primary change to be aware of between HLMCL target selector expressions and Minecraft target selectors is that HLMCL uses `!=` while Minecraft uses `=!`:

```HLMCL
@entity @n[tag!="ignored"] Health
@entity "@n[tag=!ignored]" Health
```

Finally, storage selectors take an identifier and a path:

```HLMCL
@storage namespace:external_storage cool_data
```
