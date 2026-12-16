# Block Statements

<pre class=grammar>
<Token name=open_curly />
	<Grammar name=stmt />
	...
<Token name=close_curly />
</pre>

## Examples

```HLMCL
{}

{
	init();
}

{
	int a := 1;
	++a;
}
```
