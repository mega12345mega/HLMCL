# Reference Expressions

Type: The end type of the selector

<pre class=grammar>
<Grammar name=selector />
</pre>

## Examples

```HLMCL
varName
@block 100 ~y z {}
@entity @s Inventory
@storage bank accounts[username]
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

If the selector produces multiple values, the last value is returned:

```HLMCL
# @entity @s Inventory == [{id:"minecraft:dirt",count:1},{id:"minecraft:dirt",count:2}]

# [1, 2] is reduced to 2
int numDirt := type:int(@entity @s Inventory[{id:"minecraft:dirt"}].count);

# numDirt == 2
```
