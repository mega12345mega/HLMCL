# Done Statements (Break)

<pre class=grammar>
<Token name=done /><Token name=semicolon />
</pre>

This can only be placed within a <Grammar name="stmt/while" /> or <Grammar name="stmt/for" />.

See also: <Grammar name="stmt/redo" />, <Grammar name="stmt/next" />

## Example

```HLMCL
done;
```

## Example In Context

```HLMCL
for (int x = -5; x <= 5; x += 2) {
	if (@block x 0 100 Items == []) {
		/say Some items are missing ...
		done;
	}
}
```

## Purpose

End the current iteration of a loop and run no more iterations.
