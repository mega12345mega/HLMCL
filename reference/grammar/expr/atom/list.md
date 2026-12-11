# List Expressions

Type: <Type name=list /> | <Type name=blist /> | <Type name=ilist /> | <Type name=llist />

<pre class=grammar>
<Token name=open_square />[<Token name=identifier desc="B | I | L" /> <Token name=semicolon />] <Grammar name=expr /><Token name=comma /> ... <Token name=close_square />
</pre>

A trailing comma is allowed.

## Examples

```HLMCL
[1, 2, "three", someVar]
[B;]
[L; 123_456_789_000L,]
```
