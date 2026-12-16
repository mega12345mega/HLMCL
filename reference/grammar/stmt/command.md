# Command Statements

<pre class=grammar>
<Token name=command_statement /><Token name=semicolon />
</pre>

See also: <Grammar name="expr/atom/command" />

## Examples

```HLMCL
/say hi
/setblock 0 0 0 air
/tellraw @a ["5 / 3 = ", $[ptext: 5 / 3]]
```
