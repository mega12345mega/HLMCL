# Reference Expressions

Type: The end type of the selector | <Type name=list />

<pre class=grammar>
<Grammar name=selector />[<Token name=open_square /><Token name=period /><Token name=close_square />]
</pre>

## Examples

```HLMCL
varName
@block 100 ~y z {}
@entity @s Inventory
@storage bank accounts[{closed:true}][.]
```

## Default Value

If the selector doesn't select anything, the expression will produce the [default value](/reference/types) of its type. For example, `@block 100 ~y z {}` will default to `{}` (<Type name=compound />), and `@entity @s Inventory` will default to `0` (<Type name=any />).

::: danger DANGER: UNDEFINED BEHAVIOR
It is extremely tempting to write something like this:

```HLMCL
list inventory := type:list(@entity @s Inventory);
```

However, consider what happens if this is executed by an entity without an inventory or a command block:

```HLMCL
list inventory := type:list(0);
```

This is [undefined behavior](/reference/undefined_behavior)! Unless you are sure a selector will succeed, a pattern like this is recommended:

```HLMCL
any possibleInventory := @entity @s Inventory;
if (possibleInventory != 0) {
	list inventory := type:list(possibleInventory);
	...
}
```
:::

## Multiple Values

If the selector produces multiple values, by default the last value is returned. However, by appending `[.]`, all of values are collected into a list:

```HLMCL
# @entity @s Inventory == [{id:"minecraft:dirt",count:1},{id:"minecraft:dirt",count:2}]

int dirtCount := type:int(@entity @s Inventory[{id:"minecraft:dirt"}].count);
# dirtCount == 2; [1, 2] is reduced to 2

list dirtCounts := @entity @s Inventory[{id:"minecraft:dirt"}].count[.];
# dirtCounts == [1, 2]
```

::: tip
If a selector may or may not return a single int, by default it is not possible to distinguish a selected 0 and a failed selection:

```HLMCL
@entity "playerThatExists" SelectedItemSlot # 0 (first hotbar slot)
@entity "playerThatDoesntExist" SelectedItemSlot # 0 (player not found)
```

By using `[.]`, these two situations produce different results:

```HLMCL
@entity "playerThatExists" SelectedItemSlot[.] # [0] (first hotbar slot)
@entity "playerThatDoesntExist" SelectedItemSlot[.] # [] (player not found)
```
:::
