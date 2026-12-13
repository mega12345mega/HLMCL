# Variable Selectors

Refers to: Variables declared with <Grammar name="stmt/declaration" /> or <Grammar name="global/variable" />

<pre class=grammar>
<Token name=identifier desc="variable name" />[<Grammar name="path/filter" />][<Grammar name=path />]
</pre>

::: note
The path considers the identifier and optional filter as the first path element, so the path cannot start with a filter and if it starts with an identifier there must be a dot.
:::

## Examples

```HLMCL
username
array[0]
cache{initialized:true}.value
```
