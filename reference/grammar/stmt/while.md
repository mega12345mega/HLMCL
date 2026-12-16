# While Statements

<pre class=grammar>
<Token name=while /> <Token name=open_paren /><Grammar name=expr desc=condition /><Token name=close_paren />
	<Grammar name=stmt desc="while true" />
</pre>

## Examples

```HLMCL
while (//?execute if block ~ ~ ~ #air//)
	/tp @s ~ ~1 ~

while (//?execute if entity @n[type=armor_stand,tag=future_tnt]//) {
	/execute at @n[type=armor_stand,tag=future_tnt] run summon tnt
	/kill @n[type=armor_stand,tag=future_tnt]
}

while (attackBoost > 0) {
	/execute at @p[distance=0.001..] run summon tnt
	--attackBoost;
}
```
