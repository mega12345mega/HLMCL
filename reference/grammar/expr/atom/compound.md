# Compound Expressions

Type: <Type name=compound />

<pre class=grammar>
<Token name=open_curly />(<Token name=identifier /> | <Grammar name="expr/atom/literal" /> | <Token name=open_square /><Grammar name=expr /><Token name=close_square /> <em>key</em>)<Token name=colon /> <Grammar name=expr desc=value /><Token name=comma /> ... <Token name=close_curly />
</pre>

A trailing comma is allowed. A single comma with no key-value pairs is allowed to disambiguate `{;}` (an empty <Grammar name="stmt/block" />) with `{,}` (an empty compound).

## Examples

```HLMCL
{key: "value"}
{"sum": 3 + 2}
{`"Items"`: []}
{[keyVar]: "My key is $(keyVar)!"}
```

## Duplicate Keys

When the same key shows up multiple times, the last value is used. This is true even when using dynamic keys:

```HLMCL
# {key: 2}
{key: 1, ["key"]: 2}
```
