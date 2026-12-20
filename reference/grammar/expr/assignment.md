# Assignment Expressions

Type: The type of the assigned value

<pre class=grammar>
<Grammar name=selector /> (<Token name=colon /> | <Token name=add /> | <Token name=subtract /> | <Token name=open_square /><Token name=add /><Token name=close_square /> | <Token name=open_square /><Token name=subtract /><Token name=close_square /> | <Token name=open_curly /><Token name=subtract /><Token name=close_curly /> | <Token name=multiply /> | <Token name=divide /> | <Token name=and /> | <Token name=or />)<Token name=equals /> <Grammar name=expr desc="incoming value" />
</pre>

## Examples

```HLMCL
@block ~ ~-1 ~ Items[{id:"minecraft:diamond"}].count := 64;
y += ySpeed;
players [+]= newPlayer;
error |= !is:list(inventory);
```

## Result

The assigned value is the incoming value when using `:=`, otherwise it is the combination of the current value and the incoming value using the specified binary operator. In addition to setting the selected variable(s) on the left to the assigned value, the *assigned* value is returned.

::: warning
A path may result in multiple variables being selected, which has unintuitive behavior when using a binary operator:

```HLMCL
ilist nums := [I; 1, 2];

# Converted to nums[] := nums[] + 1;
# nums[] produces [1, 2], which is reduced to the last value: 2
# Therefore, nums[] := 2 + 1;
nums[] += 1;

# nums == [3, 3]
```
:::
