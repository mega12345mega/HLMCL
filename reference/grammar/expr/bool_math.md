# Boolean Math Expressions

Type: <Type name=bool />

<pre class=grammar>
<Grammar name=expr /> (<Token name=and /> | <Token name=or />) <Grammar name=expr />
</pre>

::: note
Both expressions need to have the type <Type name=bool />.
:::

## Examples

```HLMCL
gameStarted & !gameEnded
isAdmin(player) | isOwner(player)
type:int(mana[player]) > 20 & type:float(@entity player Health) > 5f
```

::: note
Like many programming languages, `&` and `|` is not short-circuiting. However, unlike many programming languages, there are not currently short-circuiting alternatives (`&&` and `||`).
:::
