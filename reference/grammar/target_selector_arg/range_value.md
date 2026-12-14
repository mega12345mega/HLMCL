# Range Value Target Selector Arguments

<pre class=grammar>
<Token name=identifier desc=name /><Token name=equals />(<Grammar name=expr desc=value /> | <Grammar name=expr desc=min /><Token name=period /><Token name=period /> | <Token name=period /><Token name=period /><Grammar name=expr desc=max /> | <Grammar name=expr desc=min /><Token name=period /><Token name=period /><Grammar name=expr desc=max />)
</pre>

::: note
The name has to be one of the standard target selector argument names. They are listed below.
:::

## Examples

```HLMCL
distance=minDist..maxDist
level=5..
x_rotation=..360/4
y_rotation=0
```

## Allowed Argument Names

* distance
* level
* x_rotation
* y_rotation
