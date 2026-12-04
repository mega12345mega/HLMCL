# Tokens

## Ignored

|Name|Characters|
|-|-|
|Whitespace|<kbd>Space</kbd> \| <kbd>Tab</kbd> \| <kbd>New Line</kbd> \| <kbd>Carriage Return</kbd>|
|Line Comment|<kbd>#</kbd> \[^<kbd>\n</kbd><kbd>\r</kbd>]*|
|Block Comment|<kbd>##</kbd> .* <kbd>##</kbd>|

## Keywords

* <kbd>done</kbd>
* <kbd>else</kbd>
* <kbd>entrypoint</kbd>
* <kbd>exit</kbd>
* <kbd>false</kbd>
* <kbd>for</kbd>
* <kbd>if</kbd>
* <kbd>immortal</kbd>
* <kbd>next</kbd>
* <kbd>program</kbd>
* <kbd>redo</kbd>
* <kbd>return</kbd>
* <kbd>runtime</kbd>
* <kbd>tagged</kbd>
* <kbd>true</kbd>
* <kbd>while</kbd>

<!-- -->

* <kbd>is:</kbd>
* <kbd>to:</kbd>
* <kbd>type:</kbd>

<!-- -->

* <kbd>@block</kbd>
* <kbd>@entity</kbd>
* <kbd>@storage</kbd>

<!-- -->

* <kbd>@a</kbd>
* <kbd>@e</kbd>
* <kbd>@n</kbd>
* <kbd>@p</kbd>
* <kbd>@r</kbd>
* <kbd>@s</kbd>

## Symbols

|Name|Characters|
|-|-|
|Increment|<kbd>++</kbd>|
|Decrement|<kbd>--</kbd>|
|Add|<kbd>+</kbd>|
|Subtract|<kbd>-</kbd>|
|Multiply|<kbd>*</kbd>|
|Divide[^1]|<kbd>/</kbd>|
|Not|<kbd>!</kbd>|
|And|<kbd>&</kbd>|
|Or|<kbd>\|</kbd>|
|Equals|<kbd>=</kbd>|
|Less Than|<kbd>&lt;</kbd>|
|Greater Than|<kbd>&gt;</kbd>|
|Open Paren|<kbd>(</kbd>|
|Close Paren|<kbd>)</kbd>|
|Open Square|<kbd>[</kbd>|
|Close Square|<kbd>]</kbd>|
|Open Curly|<kbd>{</kbd>|
|Close Curly|<kbd>}</kbd>|
|Comma|<kbd>,</kbd>|
|Period|<kbd>.</kbd>|
|Question|<kbd>?</kbd>|
|Colon|<kbd>:</kbd>|
|Semicolon|<kbd>;</kbd>|
|Relative Block Coord|<kbd>~</kbd> \| <kbd>^</kbd>|

## Dynamic

|Name|Characters|
|-|-|
|Integer Literal|\[<kbd>+</kbd><kbd>-</kbd>]? \[<kbd>0</kbd>-<kbd>9</kbd>] \[<kbd>0</kbd>-<kbd>9</kbd><kbd>_</kbd>]* \[<kbd>B</kbd><kbd>b</kbd><kbd>S</kbd><kbd>s</kbd><kbd>I</kbd><kbd>i</kbd><kbd>L</kbd><kbd>l</kbd>]?|
|Float Literal|\[<kbd>+</kbd><kbd>-</kbd>]? \[<kbd>0</kbd>-<kbd>9</kbd>] \[<kbd>0</kbd>-<kbd>9</kbd><kbd>\_</kbd>]* (\[<kbd>F</kbd><kbd>f</kbd><kbd>D</kbd><kbd>d</kbd>] \| <kbd>.</kbd> \[<kbd>0</kbd>-<kbd>9</kbd><kbd>\_</kbd>]* \[<kbd>F</kbd><kbd>f</kbd><kbd>D</kbd><kbd>d</kbd>]?)|
|String Literal[^2]|<kbd>"</kbd> ... <kbd>"</kbd> \| <kbd>'</kbd> ... <kbd>'</kbd>|
|SNBT Literal[^3]|<kbd>\`</kbd> ... <kbd>\`</kbd>|
|Identifier|\[<kbd>a</kbd>-<kbd>z</kbd><kbd>A</kbd>-<kbd>Z</kbd><kbd>\_</kbd>] \[<kbd>a</kbd>-<kbd>z</kbd><kbd>A</kbd>-<kbd>Z</kbd><kbd>\_</kbd><kbd>0</kbd>-<kbd>9</kbd>]*|
|Command Statement[^1][^4]|<kbd>/</kbd> ...|
|Double Slash Command Expression[^4]|<kbd>//</kbd> <kbd>?</kbd>? ... <kbd>//</kbd>|
|Triple Slash Command Expression[^5]|<kbd>///</kbd> <kbd>?</kbd>? ... <kbd>///</kbd>|

[^1]: If a single forward slash is the first non-whitespace character in the line and is immediately followed by a non-whitespace character, then it is considered a command statement. Otherwise, it is a divide symbol.

[^2]: Can contain any character. See [Escape Sequences](escape_sequences), [Multiline Strings](multiline_strings), and [Macros](macros) for details.

[^3]: Uses the traditional (<= MC 1.21.4) SNBT format, with modern escape sequences and support for heterogeneous lists. Backticks should not be escaped. See [Escape Sequences](escape_sequences) and [Multiline Strings](multiline_strings) for details on SNBT strings.

[^4]: Can contain any character. Escape sequences are not supported, so backslashes should not be escaped. Command statements can contain forward slashes and are terminated by the end of the line. Double slash command expressions cannot contain 2 or more forward slashes back to back. See [Multiline Commands](multiline_commands) and [Macros](macros) for details.

[^5]: Can contain any character. Backslashes need to be escaped. 3 or more forward slashes back to back need to be escaped. See [Escape Sequences](escape_sequences), [Multiline Commands](multiline_commands), and [Macros](macros) for details.
