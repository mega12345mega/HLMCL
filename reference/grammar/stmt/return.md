# Return Statements

<pre class=grammar>
<Token name=return /> [<Grammar name=expr desc="return value" />]<Token name=semicolon />
</pre>

::: note
If the current function is `void`, there must not be a return value. Otherwise, it is required.
:::

## Examples

```HLMCL
return;
return pos;
return {success: error == 0, errors: error == 0 ? [] : [error]};
```

## Purpose

Return from the current function with the return value if one is provided.
