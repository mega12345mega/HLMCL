# Escape Sequences

Minecraft's [SNBT string escape sequences](https://minecraft.wiki/w/NBT_format#Escape_sequences) are a subset of all supported escape sequences.

The listed sequences are only supported in the contexts marked with a check.

|Sequence|Description|SNBT String|String Literal|Triple Slash Command Expression|
|-|-|-|-|-|
|<kbd>\\\\</kbd>|Backslash|&check;|&check;|&check;|
|<kbd>\\"</kbd>|Double Quote|&check;|&check;|&check;|
|<kbd>\\'</kbd>|Single Quote|&check;|&check;|&check;|
|<kbd>\\b</kbd>|Backspace|&check;|&check;|&check;|
|<kbd>\\f</kbd>|Form Feed|&check;|&check;|&check;|
|<kbd>\\n</kbd>|New Line|&check;|&check;|&check;|
|<kbd>\\r</kbd>|Carriage Return|&check;|&check;|&check;|
|<kbd>\\s</kbd>|Space|&check;|&check;|&check;|
|<kbd>\\t</kbd>|Tab|&check;|&check;|&check;|
|<kbd>\\x\<2 hex digits\></kbd>|Unicode Code Point|&check;|&check;|&check;|
|<kbd>\\u\<4 hex digits\></kbd>|Unicode Code Point|&check;|&check;|&check;|
|<kbd>\\U\<8 hex digits\></kbd>|Unicode Code Point|&check;|&check;|&check;|
|<kbd>\\N{\<name\>}</kbd>|Unicode Name|&check;|&check;|&check;|
|<kbd>\\$</kbd>|Dollar Sign||&check;|&check;|
|<kbd>\\%</kbd>|Percent Sign||&check;|&check;|
|<kbd>\\/</kbd>|Forward Slash|||&check;|
|<kbd>\\?</kbd>|Question Mark|||&check;|

## Macros

If you don't want `$(` (or similar) to be interpreted as the start of a macro in contexts that support macros, it can be escaped with a leading backslash: `\$(`

::: tip
If you want to avoid escaping macros within strings, use SNBT strings instead: `` `"$(not a macro)"` ``

You can also use this trick in commands by wrapping the string in a macro: ``/say $(`"$(not a macro)"`)``
:::

::: info
Escape sequences and macros do not mix. For example, `"\N{$(name)}"` does not work.
:::
