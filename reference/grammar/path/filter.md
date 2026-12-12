# Path Filters

<pre class=grammar>
<Grammar name="expr/atom/compound" /> | <Token name="snbt_literal" /> with type <Type name=compound /> | <Token name=open_curly /><Grammar name=expr /> with type <Type name=compound /><Token name=close_curly />
</pre>

## Examples

```HLMCL
{"minecraft:sharpness":5}
`{Passengers:[{id:"minecraft:pig"}]}`
{filterVar}
```

## Matching

A value matches a filter if it is a <Type name=compound /> and contains all key-value pairs the filter does.

|Value|Matches `{a: 1, b: 2}`|
|-|-|
|1||
|`{a: 1}`||
|`{a: 1, b: 1, c: 1}`||
|`{a: 1, b: 2, c: 3}`|&check;|
