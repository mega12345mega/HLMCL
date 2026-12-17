# Multiline Commands

<pre class=grammar>
(<kbd>//</kbd> ... | <kbd>///</kbd> ... <kbd>\</kbd>?)
(<kbd>//</kbd> ... | <kbd>///</kbd> ... <kbd>\</kbd>?)
...
(<kbd>//</kbd> ... <kbd>//</kbd> | <kbd>///</kbd> ... <kbd>///</kbd>)
</pre>

See also: [Multiline Strings](multiline_strings)

## Examples

```HLMCL
# /execute as @a at @s run say hi
//execute
	//as @a
	//at @s
	//run say hi

# /say AB C
///say A\
///B
///C///

# /say not a macro -> $(asdf) <-
//say not a macro ->
///\$(asdf)
//<-//

# /setblock ~ ~1 ~ dirt
//setblock
	# Player's head
	//~ ~1 ~
	## The best block in Minecraft ## //dirt//
```

## Description

Multiline commands consist of unclosed command expressions followed by a final closed command expression. Space characters are automatically added between lines, but can be removed by appending a backslash to the previous line if the previous line is a triple slash command expression. The slash count can change between lines, which means that multiline commands can also be used to avoid excessive backslash escapes in some situations. Whitespace and comments can be placed in between lines without affecting the command.

::: info
Unlike multiline strings, multiline commands place spaces in between lines.
:::
