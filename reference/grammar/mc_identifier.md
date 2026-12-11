# Minecraft Identifier

<pre class=grammar>
[<Token name=identifier desc=namespace /><Token name=colon />] <Token name=identifier desc=path /> <Token name=divide /> ...
</pre>

## Examples

```HLMCL
dirt
minecraft:speed
dragons:overworld/fire/medium_dragon
```

## Default Namespace

If a namespace isn't specified, it defaults to `minecraft`.
