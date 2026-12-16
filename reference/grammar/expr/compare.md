# Comparison Expressions

Type: <Type name=bool />

<pre class=grammar>
<Grammar name=expr /> (<Token name=equals /><Token name=equals /> | <Token name=not /><Token name=equals /> | <Token name=less_than /> | <Token name=greater_than /> | <Token name=less_than /><Token name=equals /> | <Token name=greater_than /><Token name=equals />) <Grammar name=expr />
</pre>

::: note
Except for `==` and `!=`, both expressions need to have the same type and need to be within the type category <Type name="small number" />. `==` and `!=` accept any types on either side.
:::

## Examples

```HLMCL
entityName == "Grumm"
@entity @n[team="zombies"] UUID != 0
y < -64
coins >= 1_500
```
