# Command Expressions

Type: <Type name=int />

<pre class=grammar>
<Token name="double_slash_command_expression" /> | <Token name="triple_slash_command_expression" />
</pre>

See also: <Grammar name="stmt/command" />

## Examples

```HLMCL
//say hi//
//?setblock 0 0 0 air//
///tellraw @a {text:"\///"}///
```

## Result

All commands have an [output](https://minecraft.wiki/w/Commands#Result).

By default, the resulting integer is produced. However, if the command expression has a leading question mark, the success is produced instead as a 1 (successful) or 0 (failed).

```HLMCL
# Outputs the success of "/command"
//?command//

# Outputs the result of "/?command"
///\?command///
```
