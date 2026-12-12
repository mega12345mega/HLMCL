# Paths

Paths are based on Minecraft's [NBT Paths](https://minecraft.wiki/w/NBT_path).

<pre class=grammar>
<Grammar name="path/element" /> ...
</pre>

## Examples

```HLMCL
# Points to the enchantments component on the first item in a container
Items[0].components["minecraft:enchantments"]

# Points to the number of diamonds in the player's first hotbar slot, if that slot is selected
{SelectedItemSlot:0}.SelectedItem{id:"minecraft:diamond"}["count"]

# Points to all of the items in a container with the id specified by the variable itemId and components specified by the variable componentFilter
Items[{id:itemId}].components{componentFilter}
```
