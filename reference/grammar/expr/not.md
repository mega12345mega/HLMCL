# Not Expressions

Type: <Type name=bool />

<pre class=grammar>
<Token name=not />(<Grammar name=expr /> with type <Type name=bool />)
</pre>

## Examples

```HLMCL
!false
!isJumping()
!type:bool(@entity @s abilities.flying)
```
