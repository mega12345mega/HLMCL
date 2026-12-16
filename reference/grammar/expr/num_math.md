# Numeric Math Expressions

Type: The type of the inputted expressions

<pre class=grammar>
<Grammar name=expr /> (<Token name=add /> | <Token name=subtract /> | <Token name=multiply /> | <Token name=divide />) <Grammar name=expr />
</pre>

::: note
Both expressions need to have the same type and need to be within the type category <Type name="small number" />.
:::

## Examples

```HLMCL
1 + 2 * (3 - 4) # -1
7 / 2 # 3
7.0 / 2.0 # 3.5
```
