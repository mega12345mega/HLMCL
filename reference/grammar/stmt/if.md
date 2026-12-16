# If Statements

<pre class=grammar>
<Token name=if /> <Token name=open_paren /><Grammar name=expr desc=condition /><Token name=close_paren />
	<Grammar name=stmt desc="if true" />
[<Token name=else />
	<Grammar name=stmt desc="if false" />]
</pre>

See also: <Grammar name="expr/inline_if" />

## Examples

```HLMCL
if (@entity @n[type="skeleton"] UUID == 0)
	/say All of the skeletons have been killed.

if (admin) {
	startEvent();
	/tellraw @s "Event started."
} else {
	/tellraw @s "You don't have permission to do that!"
}

if (helmet.id == "minecraft:diamond_helmet")
	/effect give @s minecraft:instant_damage 1 0
else if (helmet.id == "minecraft:iron_helmet")
	/effect give @s minecraft:instant_damage 1 1
else
	/kill @s
```
