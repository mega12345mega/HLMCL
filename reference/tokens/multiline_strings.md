# Multiline Strings

<pre class=grammar>
(<kbd>"</kbd> | <kbd>'</kbd>) ... <kbd>\</kbd>?
(<kbd>"</kbd> | <kbd>'</kbd>) ... <kbd>\</kbd>?
...
(<kbd>"</kbd> ... <kbd>"</kbd> | <kbd>'</kbd> ... <kbd>'</kbd>)
</pre>

See also: [Multiline Commands](multiline_commands)

## Examples

```HLMCL
# "Line 1\nLine 2\nLine 3"
"Line 1
"Line 2
"Line 3"

# "Line 1, still line 1\n"
"Line 1\
", still line 1
""

# "Single quoted line\nDouble quoted line"
'Single quoted line
"Double quoted line"

# "A # Within string\nBC"
"A # Within string
## Ignored comment ## "B\
# Ignored comment
"C" # Ignored comment
```

## Description

Multiline strings consist of unclosed string literals followed by a final closed string literal. New line characters are automatically added between lines, but can be removed by appending a backslash to the previous line. The quote type can change between lines, which means that multiline strings can also be used to avoid excessive quote escapes in some situations. Whitespace and comments can be placed in between lines without affecting the string.
