# Sign Expressions

Type: The type of the inputted expression

<pre class=grammar>
(<Token name=add /> | <Token name=subtract />)(<Grammar name=expr /> with type category <Type name="small number" />)
</pre>

## Examples

```HLMCL
+1
-y
-(pos / 8)
```
