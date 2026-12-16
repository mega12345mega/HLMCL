# Global Variables

<pre class=grammar>
<kbd>&lt;persistence&gt;</kbd> <Token name=identifier desc=type /> <Token name=identifier desc=name /><Token name=semicolon />
</pre>

## Examples

```HLMCL
immortal list admins;
program bool welcomeMessageSent;
runtime compound cache;
```

## Persistence

The persistence controls when the variable's value is reset to its [default](/reference/types). All global variables are created with their default value automatically if they don't exist yet.

|Persistence|Reset When|
|-|-|
|<Token name=immortal />|Never|
|<Token name=program />|The program has changed and been recompiled|
|<Token name=runtime />|The program has been reloaded (`/reload`, rejoined a world, etc.)|

::: warning
If you execute `/reload` and an entrypoint within the same tick, the variables may not have been reset (or created!) yet, as the internal `minecraft:load` hook may not have ran yet.
:::

::: danger
Immortal variables do not have their types checked and persist even when they are deleted from the HLMCL code. Consider using `is:<type>(type:any(<name>))` to confirm the type of the immortal variable if you can't be certain it wasn't created at some point in the past with a different type.
:::

::: tip
`/function hlmcl:destroy` removes all traces of HLMCL, which deletes all immortal global variables. Manually modify `@storage hlmcl:data globals.immortal` for more targeted deletion.
:::
