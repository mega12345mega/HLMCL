# Redo Statements

<pre class=grammar>
<Token name=redo /><Token name=semicolon />
</pre>

This can only be placed within a <Grammar name="stmt/for" />.

See also: <Grammar name="stmt/next" />, <Grammar name="stmt/done" />

## Example

```HLMCL
redo;
```

## Example In Context

```HLMCL
for (int i = 0; i < //data get block 0 0 100 Items//; ++i) {
	string itemId = @block 0 0 100 Items[i].id;
	if (itemId == "minecraft:bedrock") {
		/data remove block 0 0 100 Items[$(i)]
		/say Contraband confiscated
		redo;
	}
	/say Your $(itemId) passed through the scanner
}
```

## Purpose

End the current iteration of a loop and run more iterations if the condition is still satisfied. The update code is not called before the next iteration.
