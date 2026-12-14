# Advancements Target Selector Arguments

<pre class=grammar>
<Token name=identifier desc=advancements /><Token name=equals /><Token name=open_curly />(<Grammar name=mc_identifier /> | <Token name=open_square /><Grammar name=expr /><Token name=close_square /> <em>advancement</em>)<Token name=equals />&lt;value&gt;<Token name=comma /> ...<Token name=close_curly />
&lt;value&gt;: <Grammar name=expr desc=granted /> | <Token name=open_curly />(<Token name=identifier /> | <Token name=open_square /><Grammar name=expr /><Token name=close_square /> <em>criterion</em>)<Token name=equals /><Grammar name=expr desc=granted /><Token name=comma /> ...<Token name=close_curly />
</pre>

Trailing commas are allowed.

::: note
The first identifier has to be exactly `advancements`.
:::

## Examples

```HLMCL
advancements={story/upgrade_tools=false}
advancements={minecraft:adventure/ol_betsy={shot_crossbow=true}}
advancements={nether/obtain_blaze_rod=blazeRodVar,nether/brew_potion=potionVar}
```
