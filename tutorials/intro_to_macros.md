# Intro To Macros

See also: [Macros](/reference/tokens/macros), [Escape Sequences](/reference/tokens/escape_sequences)

Inspired by Minecraft's macro syntax, you can embed expressions within commands using `$(<expr>)`:

```HLMCL
# Executes /say Hello, Steve!
string playerName := "Steve";
/say Hello, $(playerName)!
```

This also works within strings:

```HLMCL
string msg := "Hello, $(playerName)!"; # msg == "Hello, Steve!"
```

If you want to include the literal characters `$(` in the command or string rather than starting a macro, you can escape the dollar sign:

```HLMCL
///say Look at this dollar sign and parentheses: \$()///;
string msg := "Look at this dollar sign and parenthesis: \$()";
```

Note that to use escape sequences within commands, you must use a [Triple Slash Command Expression](/reference/tokens/#triple_slash_command_expression). Otherwise, the backslash will be included in the command itself and the macro will still be interpreted as a macro.
