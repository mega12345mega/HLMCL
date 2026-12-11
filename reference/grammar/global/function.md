# Functions

<pre class=grammar>
(<Token name=entrypoint /> | <Token name=identifier desc="void | return type" />) <Token name=identifier desc="function name" />
		<Token name=open_paren /><Token name=identifier desc="parameter type" /> <Token name=identifier desc="parameter name" /><Token name=comma /> ... <Token name=close_paren />
		[<Token name=tagged /> <Grammar name=mc_identifier desc="tag" /><Token name=comma /> ... ]
	<Grammar name=stmt />
</pre>

## Examples

```HLMCL
entrypoint tick() tagged minecraft:tick {
	...
}

int add(int a, int b) {
	...
}
```

## Entrypoints

Entrypoints are intended to be executed in-game directly with `/function`. Entrypoints are considered `void` functions. The return value of the `/function` call is instead specified with `exit <int>;`. Note that, while entrypoints can be called by other HLMCL code, `exit` will propagate through to the original entrypoint call.

### Entrypoint Arguments

To call an entrypoint with arguments, supply a compound of arguments as a [macro argument](https://minecraft.wiki/w/Function_(Java_Edition)#Macros) named `args` to the `/function` call:

```
/function example:main {args:{thing1:"value",thing2:1b}}

entrypoint main(string thing1, byte thing2) {
	# thing1 == "value"
	# thing2 == 1b
}
```

::: tip
The existence and type of arguments is automatically checked. If there is a problem, the entrypoint will not be executed and a message will appear in chat.
:::

::: warning
If `args` is omitted entirely, Minecraft itself will refuse to execute the function. This means that you will not be notified of the problem if the `/function` call is within a command block.
:::

## Function Tags

*Only entrypoints support function tags*

Place the function within [function tags](https://minecraft.wiki/w/Function_tag_(Java_Edition)) with the syntax `tagged <identifier>, ...`, where each identifier is a function tag. Importantly, this allows you to execute entrypoints when the datapack is loaded and on server ticks using Minecraft's built-in `load` and `tick` tags:

```HLMCL
entrypoint init() tagged load {...}
entrypoint tick() tagged tick {...}
```
