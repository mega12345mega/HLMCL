# Block Selectors

Refers to: [Block entities](https://minecraft.wiki/w/Block_entity)

End type: If the path is only a root filter, then <Type name=compound />, otherwise <Type name=any />

<pre class=grammar>
<Token name="@block" /> [<Token name="relative_block_coord" />]<Grammar name=expr desc=x /> [<Token name="relative_block_coord" />]<Grammar name=expr desc=y /> [<Token name="relative_block_coord" />]<Grammar name=expr desc=z /> <Grammar name=path />
</pre>

::: note
Unlike commands, you must write `~` as `~0` and `^` as `^0`.
:::

## Examples

```HLMCL
@block 1 2 3 Items
@block 0 ~0 0 {}
@block ^0 ^0 ^dist lit_time_remaining
```
