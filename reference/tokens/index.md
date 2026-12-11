# Tokens

## Ignored

|Name|Characters|
|-|-|
|<span id="whitespace">Whitespace</span>|<kbd>Space</kbd> \| <kbd>Tab</kbd> \| <kbd>New Line</kbd> \| <kbd>Carriage Return</kbd>|
|<span id="line_comment">Line Comment</span>|<kbd>#</kbd> \[^<kbd>\n</kbd><kbd>\r</kbd>]*|
|<span id="block_comment">Block Comment</span>|<kbd>##</kbd> .* <kbd>##</kbd>|

## Keywords

* <kbd id="done">done</kbd>
* <kbd id="else">else</kbd>
* <kbd id="entrypoint">entrypoint</kbd>
* <kbd id="exit">exit</kbd>
* <kbd id="false">false</kbd>
* <kbd id="for">for</kbd>
* <kbd id="if">if</kbd>
* <kbd id="immortal">immortal</kbd>
* <kbd id="next">next</kbd>
* <kbd id="program">program</kbd>
* <kbd id="redo">redo</kbd>
* <kbd id="return">return</kbd>
* <kbd id="runtime">runtime</kbd>
* <kbd id="tagged">tagged</kbd>
* <kbd id="true">true</kbd>
* <kbd id="while">while</kbd>

<!-- -->

* <kbd id="is:">is:</kbd>
* <kbd id="to:">to:</kbd>
* <kbd id="type:">type:</kbd>

<!-- -->

* <kbd id="@block">@block</kbd>
* <kbd id="@entity">@entity</kbd>
* <kbd id="@storage">@storage</kbd>

<!-- -->

* <kbd id="@a">@a</kbd>
* <kbd id="@e">@e</kbd>
* <kbd id="@n">@n</kbd>
* <kbd id="@p">@p</kbd>
* <kbd id="@r">@r</kbd>
* <kbd id="@s">@s</kbd>

## Symbols

|Name|Characters|
|-|-|
|<span id="increment">Increment</span>|<kbd>++</kbd>|
|<span id="decrement">Decrement</span>|<kbd>--</kbd>|
|<span id="add">Add</span>|<kbd>+</kbd>|
|<span id="subtract">Subtract</span>|<kbd>-</kbd>|
|<span id="multiply">Multiply</span>|<kbd>*</kbd>|
|<span id="divide">Divide</span>[^1]|<kbd>/</kbd>|
|<span id="not">Not</span>|<kbd>!</kbd>|
|<span id="and">And</span>|<kbd>&</kbd>|
|<span id="or">Or</span>|<kbd>\|</kbd>|
|<span id="equals">Equals</span>|<kbd>=</kbd>|
|<span id="less_than">Less Than</span>|<kbd>&lt;</kbd>|
|<span id="greater_than">Greater Than</span>|<kbd>&gt;</kbd>|
|<span id="open_paren">Open Paren</span>|<kbd>(</kbd>|
|<span id="close_paren">Close Paren</span>|<kbd>)</kbd>|
|<span id="open_square">Open Square</span>|<kbd>[</kbd>|
|<span id="close_square">Close Square</span>|<kbd>]</kbd>|
|<span id="open_curly">Open Curly</span>|<kbd>{</kbd>|
|<span id="close_curly">Close Curly</span>|<kbd>}</kbd>|
|<span id="comma">Comma</span>|<kbd>,</kbd>|
|<span id="period">Period</span>|<kbd>.</kbd>|
|<span id="question">Question</span>|<kbd>?</kbd>|
|<span id="colon">Colon</span>|<kbd>:</kbd>|
|<span id="semicolon">Semicolon</span>|<kbd>;</kbd>|
|<span id="relative_block_coord">Relative Block Coord</span>|<kbd>~</kbd> \| <kbd>^</kbd>|

## Dynamic

|Name|Characters|
|-|-|
|<span id="integer_literal">Integer Literal</span>|\[<kbd>+</kbd><kbd>-</kbd>]? \[<kbd>0</kbd>-<kbd>9</kbd>] \[<kbd>0</kbd>-<kbd>9</kbd><kbd>_</kbd>]* \[<kbd>B</kbd><kbd>b</kbd><kbd>S</kbd><kbd>s</kbd><kbd>I</kbd><kbd>i</kbd><kbd>L</kbd><kbd>l</kbd>]?|
|<span id="float_literal">Float Literal</span>|\[<kbd>+</kbd><kbd>-</kbd>]? \[<kbd>0</kbd>-<kbd>9</kbd>] \[<kbd>0</kbd>-<kbd>9</kbd><kbd>\_</kbd>]* (\[<kbd>F</kbd><kbd>f</kbd><kbd>D</kbd><kbd>d</kbd>] \| <kbd>.</kbd> \[<kbd>0</kbd>-<kbd>9</kbd><kbd>\_</kbd>]* \[<kbd>F</kbd><kbd>f</kbd><kbd>D</kbd><kbd>d</kbd>]?)|
|<span id="string_literal">String Literal</span>[^2]|<kbd>"</kbd> ... <kbd>"</kbd> \| <kbd>'</kbd> ... <kbd>'</kbd>|
|<span id="snbt_literal">SNBT Literal</span>[^3]|<kbd>\`</kbd> ... <kbd>\`</kbd>|
|<span id="identifier">Identifier</span>|\[<kbd>a</kbd>-<kbd>z</kbd><kbd>A</kbd>-<kbd>Z</kbd><kbd>\_</kbd>] \[<kbd>a</kbd>-<kbd>z</kbd><kbd>A</kbd>-<kbd>Z</kbd><kbd>\_</kbd><kbd>0</kbd>-<kbd>9</kbd>]*|
|<span id="command_statement">Command Statement</span>[^1][^4]|<kbd>/</kbd> ...|
|<span id="double_slash_command_expression">Double Slash Command Expression</span>[^4]|<kbd>//</kbd> <kbd>?</kbd>? ... <kbd>//</kbd>|
|<span id="triple_slash_command_expression">Triple Slash Command Expression</span>[^5]|<kbd>///</kbd> <kbd>?</kbd>? ... <kbd>///</kbd>|

[^1]: If a single forward slash is the first non-whitespace character in the line and is immediately followed by a non-whitespace character, then it is considered a command statement. Otherwise, it is a divide symbol.

[^2]: Can contain any character. See [Escape Sequences](escape_sequences), [Multiline Strings](multiline_strings), and [Macros](macros) for details.

[^3]: Uses the traditional (<= MC 1.21.4) SNBT format, with modern escape sequences and support for heterogeneous lists. Backticks should not be escaped. See [Escape Sequences](escape_sequences) and [Multiline Strings](multiline_strings) for details on SNBT strings.

[^4]: Can contain any character. Escape sequences are not supported, so backslashes should not be escaped. Command statements can contain forward slashes and are terminated by the end of the line. Double slash command expressions cannot contain 2 or more forward slashes back to back. See [Multiline Commands](multiline_commands) and [Macros](macros) for details.

[^5]: Can contain any character. Backslashes need to be escaped. 3 or more forward slashes back to back need to be escaped. See [Escape Sequences](escape_sequences), [Multiline Commands](multiline_commands), and [Macros](macros) for details.
