# Functions

See also: [Functions](/reference/grammar/global/function), [Return Statements](/reference/grammar/stmt/return), [Exit Statements](/reference/grammar/stmt/exit), [Invoke Expressions](/reference/grammar/expr/atom/invoke)

Functions can optionally take arguments and optionally return a value:

```HLMCL
float lerp(float start, float end, float progress) {
	return start * (1.0 - progress) + end * progress;
}
```

This creates a function with the name `lerp` that returns a `float`. It takes three arguments: `start`, `end`, and `progress`, all with the type `float`. It uses `return` to stop the function and set the return value.

When you call a function, the return value is produced in its place:

```HLMCL
float result := lerp(1.0, 2.0, 0.5); # result == 1.5
```

If a function doesn't need to return a value, type `void` in place of the return type:

```HLMCL
void summonLeaderZombie() {
	/summon zombie 0 64 0 {Tags:["leader"],equipment:{chest:{id:"minecraft:diamond_chestplate",count:1}}}
}
```

Most functions are *not* meant to be ran directly with `/function`. Only special functions, marked with `entrypoint` in place of the return value, can be safely ran directly in-game. Note that entrypoint functions automatically return `void`, but the result of the `/function` call can be specified with `exit`:

```HLMCL
entrypoint get_mainhand_count() {
	exit type:int(@entity @s SelectedItem.count);
}
```

::: tip
Minecraft doesn't support uppercase characters in identifiers, so they are automatically converted to a dash followed by the lowercase version of the character; `summonLeaderZombie` becomes `summon-leader-zombie`. For non-entrypoint functions, this is perfectly fine, and in fact the function name will not even appear in the final datapack unless you include the compiler option `--no-hash-internal-paths`. However, for entrypoints, it is recommended you use snake case (`word_word_word`) so the final function name is clearly written. Otherwise, use camel case (`wordWordWord`) for function and variable names for consistency. This creates a clear distinction between Minecraft identifiers and HLMCL identifiers.
:::

`exit` can be called from any function, and it stops the entrypoint call rather than the current function:

```HLMCL
entrypoint main() {
	doOtherStuff();
}

void doOtherStuff() {
	...
	if (problem) {
		/say There was a problem while doing other stuff!
		exit 1;
	}
}
```
