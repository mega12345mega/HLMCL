# Entity Selectors

Refers to: [Entities](https://minecraft.wiki/w/Entity)

End type: If the path is only a root filter, then <Type name=compound />, otherwise <Type name=any />

<pre class=grammar>
<Token name="@entity" /> <Grammar name=expr desc="target selector" /> <Grammar name=path />
</pre>

::: warning
The target selector must be able to select at most 1 entity, either by using the target selector argument `limit=1` or a target selector variable with the same effect (`@n`, `@p`, `@r`, `@s`).
:::

See also: <Grammar name="expr/target_selector" />

## Examples

```HLMCL
@entity "Steve" foodLevel
@entity "@p[gamemode=survival]" Pos
@entity @a[scores={points=minPoints..},limit=1] equipment.head
```
