# Macros

<pre class=grammar>
Direct macro: <kbd>&lt;escape type&gt;(</kbd><Grammar name=expr /><Token name=close_paren />
Reference macro: <kbd>&lt;escape type&gt;[</kbd><Token name=identifier desc="reference type" /><Token name=colon /><Grammar name=expr /><Token name=close_square />
</pre>

Macros allow expressions to be embedded within strings and commands. Macros have an escape type that specifies how, if at all, the expression should be escaped or quoted. Macros can also create references (eg. nbt text components) to expressions.

See also: <Grammar name="expr/atom/to_type" /> for [converting to strings](/reference/grammar/expr/atom/to_type.html#converting-to-string)

## Examples

```HLMCL
string username := "Steve";

# "The best Minecraft player is Steve"
"The best Minecraft player is $(username)"

# /tellraw Steve "Hello, Steve"
/tellraw $(username) "Hello, $"(username)"

# /tellraw @a [{storage:"hlmcl:data",nbt:"localvars.username",plain:1b}, " is the winner!"]
/tellraw @a [$[ptext:username], " is the winner!"]
```

## Escape Types

Before being inserted, all expressions' values are converted to a string as if `to:string(<expr>)` was called.

|Sequence|Name|Description|Inserting: "|Inserting: '|Inserting: ",'|
|-|-|-|-|-|-|
|$|Raw|Inserts normally|"|'|",'|
|$!|Unsafe Raw|See below|"|'|",'|
|$*|Escape (Any)|Escapes the string first, based on any surrounding quote|"|'|",\\'|
|$"|Escape (Double)|Escapes the string first, based on surrounding double quotes|\\"|'|\\",'|
|$'|Escape (Single)|Escapes the string first, based on surrounding single quotes|"|\\'|",\\'|
|%*|Quote (Any)|Quotes the string first, based on any surrounding quote|'"'|"'"|'",\\''|
|%"|Quote (Double)|Quotes the string first, based on surrounding double quotes|"\\""|"'"|"\\",'"|
|%'|Quote (Single)|Quotes the string first, based on surrounding single quotes|'"'|'\\''|'",\\''|

### Unsafe Raw Escape Type

This escape type is only available within strings, and is intended for optimizing code. It removes the internal string escape and `to:string(<expr>)` used when concatenating strings. Only use this if you know that the expression doesn't contain any quotes matching the surrounding type or any escape sequences.

```HLMCL
string str := "'";

# Valid; internally produces /data ... value "'"
"$!(str)"

# Invalid; internally produces /data ... value '''
'$!(str)'

# Valid; internally produces /data ... value "{key:[0,1,2]}"
# Avoids the expensive stringification of a compound
compound nbt := {key: [0, 1, 2]};
string snbt := "$!(nbt)";
```

::: danger DANGER: UNDEFINED BEHAVIOR
Using the unsafe raw escape type incorrectly results in [undefined behavior](/reference/undefined_behavior)!
:::

::: warning
Using the unsafe raw escape type on expressions that produce a value of type `any`, `list`, or `compound` may have a slightly different result than if the normal raw escape type was used.
```HLMCL
compound nbt := {key: [0, 1, 2]};
string snbt1 := "$!(nbt)"; # "{key:[0,1,2]}";
string snbt2 := "$(nbt)"; # "{key: [0, 1, 2]}";
```
:::

## Reference Macro Types

|Name|Description|
|-|-|
|text|Inserts a [text component](https://minecraft.wiki/w/Text_component_format#NBT_Values), without `plain` or `interpret`|
|ptext|Inserts a [text component](https://minecraft.wiki/w/Text_component_format#NBT_Values), with `plain:1b`|
|itext|Inserts a [text component](https://minecraft.wiki/w/Text_component_format#NBT_Values), with `interpret:1b`|
|provider|Inserts a [number provider](https://minecraft.wiki/w/Number_provider)|
|predicate|Inserts a [predicate](https://minecraft.wiki/w/Predicate)|

::: tip TIP: Which text component variation should I use?
If you want to construct a message that looks like it came from a <Grammar name="expr/string_concat" />, then use `itext` for <Type name=string /> variables and `ptext` for <Type name=int />. To avoid suffixes, the other number types must be passed through `to:string(<expr>)`, so it is likely best to use a direct macro instead:

```HLMCL
/tellraw @a {$[itext:username], " has ", $[ptext:numGapples], " golden apples and $(health / 2f) hearts!"}
```

If you accidentally use `itext` for a number, it will produce an empty text component:

```HLMCL
# Prints "->  <-"
/tellraw @a {"-> ", $[itext:incorrectlyPrintedInt], " <-"}
```
:::

### Unresolved Reference Macros

When reference macro types are used in commands with the raw escape type, they are left unresolved, meaning they actually point somewhere.

```HLMCL
float number := 3.14;

# /compute default float {type:storage,storage:"hlmcl:data",path:"localvars.number"}
/compute default float $[provider:number]
```

### Resolved Reference Macros

When in strings or when not using the raw escape type, reference macros have to be resolved, meaning they are converted into a constant that produces the same value but will not change with the expression.

```HLMCL
float number := 3.14;
string provider := "$[provider:number]";

# /compute default float 3.14f
/compute default float $(provider)

number := 2.71;

# /compute default float 3.14f
/compute default float $(provider)

# /tellraw @a "2.71f"
/tellraw @a %*[provider:number]
```
