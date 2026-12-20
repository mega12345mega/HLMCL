# Collection Modification Expressions

<pre class=grammar>
<Grammar name=expr desc=collection /> (<Token name=add /> | <Token name=open_square /><Token name=add /><Token name=close_square /> | <Token name=open_square /><Token name=subtract /><Token name=close_square /> | <Token name=open_curly /><Token name=subtract /><Token name=close_curly />) <Grammar name=expr desc=other />
</pre>

## Examples

```HLMCL
type:list(@block 0 0 0 Items) + [{id:"minecraft:apple",count:64},{id:"minecraft:golden_apple",count:64}]
bannedPlayers [+] player
undiscoveredItems [-] item
stack {-} -1
@entity @n[type=pig] {} + {equipment:{head:{id:"minecraft:diamond_helmet",count:1},chest:{id:"minecraft:diamond_chestplate",count:1}}}
accounts {-} deletedAccountName
```

## Operators

|Operator|Name|Collection Type|Other Type|Description|
|-|-|-|-|-|
|`+`|List Concatenation|<Type name=list-like />|Same as collection|The list on the left followed by the list on the right|
|`[+]`|List Append|<Type name=list-like />|<Type name=any /> \| <Type name=byte /> \| <Type name=int /> \| <Type name=long />|The list on the left followed by the entry on the right|
|`[-]`|List Remove Value|<Type name=list-like />|<Type name=any /> \| <Type name=byte /> \| <Type name=int /> \| <Type name=long />|The list on the left without the first entry equaling the entry on the right|
|`{-}`|List Remove Index|<Type name=list-like />|<Type name=int-like />|The list on the left without the entry at the index on the right|
|`+`|Compound Merge|<Type name=compound />|<Type name=compound />|The compound on the left merged under with the compound on the right|
|`{-}`|Compound Remove Key|<Type name=compound />|<Type name=string />|The compound on the left without the entry with the key on the right|

### Compound Merge

When the compound on the right is merged on top of the compound on the left, all of its entries are copied into the compound on the left. If both compounds have a matching key, then if both keys are holding a compound, those compounds are merged. Otherwise, the value from the compound on the right overwrites the value from the compound on the left.

::: tip
The collection on the left is never modified; the new collection is returned. If you want to modify a preexisting collection, use an <Grammar name="expr/assignment" />:

```HLMCL
list list := [1,2];
list [+]= 3;
# list == [1,2,3]
```
:::