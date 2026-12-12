# Invoke Expressions

Type: The return type of the function, or <Type name=int /> if `void`

<pre class=grammar>
<Token name=identifier desc="function name" /><Token name=open_paren /><Grammar name=expr desc=argument /><Token name=comma /> ... <Token name=close_paren />
</pre>

## Examples

```HLMCL
getEntityCount()
setPermission(player, "fly", true)
spawnPig(pos)
```

## Void Functions

Void functions always return the <Type name=int /> `0`.
