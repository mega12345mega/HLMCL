# Scores Target Selector Arguments

<pre class=grammar>
<Token name=identifier desc=scores /><Token name=equals /><Token name=open_curly />(<Token name=identifier /> | <Token name=open_square /><Grammar name=expr /><Token name=close_square /> <em>objective</em>)<Token name=equals />&lt;value&gt;<Token name=comma /> ...<Token name=close_curly />
&lt;value&gt;: (<Grammar name=expr desc=value /> | <Grammar name=expr desc=min /><Token name=period /><Token name=period /> | <Token name=period /><Token name=period /><Grammar name=expr desc=max /> | <Grammar name=expr desc=min /><Token name=period /><Token name=period /><Grammar name=expr desc=max />)
</pre>

A trailing comma is allowed.

::: note
The first identifier has to be exactly `scores`.
:::

## Examples

```HLMCL
scores={deaths=0}
scores={[wallet]=price..}
scores={mana=50..,money=..1_000_000}
```
