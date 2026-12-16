# Next Statements (Continue)

<pre class=grammar>
<Token name=next /><Token name=semicolon />
</pre>

This can only be placed within a <Grammar name="stmt/while" /> or <Grammar name="stmt/for" />.

See also: <Grammar name="stmt/redo" />, <Grammar name="stmt/done" />

## Example

```HLMCL
next;
```

## Example In Context

```HLMCL
for (int x = -5; x <= 5; x += 2) {
	if (@block x 0 100 Items == []) {
		/say Some items are missing from chest #$((x + 5) / 2 + 1)
		next;
	}
	/say Found a $(@block x 0 100 Items[0].id)!
}
```

## Purpose

End the current iteration of a loop and run more iterations if the condition is still satisfied. The update code is called before the next iteration.
