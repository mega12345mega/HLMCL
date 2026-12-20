# Path Expressions

Type: The [end type](#end-type) | <Type name=list />

<pre class=grammar>
(<Grammar name="expr/atom" /> | <Grammar name="expr/path" />)[<Grammar name="path/filter" />][<Grammar name=path />][<Token name=open_square /><Token name=period /><Token name=close_square />]
</pre>

::: note
The path considers everything before it as the first path element, so if it starts with an identifier there must be a dot.
:::

## Examples

```HLMCL
varName{filter1}{filter2}
(safeMode ? safeConfig : config){validated:true}.maxEntities
getPlayerList()[0].log[]{world:"minecraft:overworld"}[.][{action:"place_block"}].block{id:"minecraft:tnt"}[.]
```

## End Type

The type of the initial atom is the root type, and the type of the entire expression excluding a potential trailing `[.]` is the end type.

```
atom.element1.element2.element3
^    ^        ^        ^
|    |        |        \- End type
|    |        |
|    \--------+- Intermediate types
|
\- Root type
```

|Case|End Type|
|-|-|
|No filter or path|Root type|
|Filter with no path|<Type name=compound />|
|Root type is <Type name=blist /> with a path|<Type name=byte />|
|Root type is <Type name=ilist /> with a path|<Type name=int />|
|Root type is <Type name=llist /> with a path|<Type name=long />|
|Otherwise|<Type name=any />|

## Plausibility

The path must be plausible for the root type.

```HLMCL
any any := ...;
list list := ...;
compound compound := ...;

any.key # Allowed; any could be a compound
list.key # Not allowed; list cannot be a compound
list{filter} # Not allowed; list cannot be a compound
any[0] # Allowed; any could be list-like
compound[0] # Not allowed; compound cannot be list-like
```

## Default Value

If the path doesn't select anything, the expression will produce the [default value](/reference/types) of its end type. For example, `any{}` will default to `{}` (<Type name=compound />), and `any[0]` will default to `0` (<Type name=any />).

::: danger DANGER: UNDEFINED BEHAVIOR
It is extremely tempting to write something like this:

```HLMCL
list inventory := type:list(entityData.Inventory);
```

However, consider what happens if `entityData` is from an entity without an inventory:

```HLMCL
list inventory := type:list(0);
```

This is [undefined behavior](/reference/undefined_behavior)! Unless you are sure a path will succeed, a pattern like this is recommended:

```HLMCL
any possibleInventory := entityData.Inventory;
if (possibleInventory != 0) {
	list inventory := type:list(possibleInventory);
	...
}
```
:::

## Multiple Values

If the path produces multiple values, by default the last value is returned. However, by appending `[.]`, all of values are collected into a list:

```HLMCL
list inventory := [{id:"minecraft:dirt",count:1},{id:"minecraft:dirt",count:2}]

int dirtCount := type:int(inventory[{id:"minecraft:dirt"}].count);
# dirtCount == 2; [1, 2] is reduced to 2

list dirtCounts := inventory[{id:"minecraft:dirt"}].count[.];
# dirtCounts == [1, 2]
```

::: tip
If a path may or may not return a single int, by default it is not possible to distinguish a 0 and no result:

```HLMCL
{a:0}.a # 0
{}.a # 0
```

By using `[.]`, these two situations produce different results:

```HLMCL
{a:0}.a[.] # [0]
{}.a[.] # []
```
:::
