# Inline If Expressions (Ternary Operator)

Type: If the true and false expressions have the same type, then that type, otherwise <Type name=any />

<pre class=grammar>
<Grammar name=expr desc=condition /> <Token name=question /> <Grammar name=expr desc="if true" /> <Token name=colon /> <Grammar name=expr desc="if false" />
</pre>

See also: <Grammar name="stmt/if" />

## Examples

```HLMCL
nether ? pos * 8 : pos
error ? "[ERROR] " : "[INFO] "
is:list(inventory) ? inventory : []
```
