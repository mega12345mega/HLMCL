# Target Selector Expressions

Target selectors are based on Minecraft's [Target Selectors](https://minecraft.wiki/w/Target_selectors)

Type: <Type name=string />

<pre class=grammar>
(<Token name="@a" /> | <Token name="@e" /> | <Token name="@n" /> | <Token name="@p" /> | <Token name="@r" /> | <Token name="@s" /> <em>target selector variable</em>)[<Token name=open_square /><Grammar name=target_selector_arg /><Token name=comma /> ...<Token name=close_square />]
</pre>

A trailing comma is allowed.

::: warning
Compound stringification is very expensive. If you want to use the target selector argument `nbt`, make sure the target selector expression is directly within an entity selector:

```HLMCL
# Fast
@entity @p[nbt=...] path

# Very slow
string targetSelector := @p[nbt=...];
@entity targetSelector path
```

This allows the compiler to embed the macro used to generate the target selector within the macro used to the generate the entity selector and ultimately a `/data` command, where at no point the compound needs to be converted into SNBT.

If this isn't possible, also consider if an [unsafe raw macro](/reference/tokens/macros#unsafe-raw-escape-type) or some other technique will work in your situation:

```HLMCL
string targetSelector := @p[["nbt"]='$!(...)'];
string targetSelector := '@p[nbt=$!(...)]';

string targetSelector := @p[["nbt"]='{Tags:["$(tag)"]}'];
string targetSelector := '@p[nbt={Tags:["$(tag)"]}]';
```
:::

See also: <Grammar name="selector/entity" />

## Examples

```HLMCL
@p
@e[team="red",limit=1]
@n[type="minecraft:$(type)",scores={[scoreboard]=1..maxScore},[otherArgs]]
```

## Result

Target selector expressions output a <Type name=string /> in the format of a target selector for use in <Grammar name="selector/entity" /> and commands:

```HLMCL
# "@p[team=red]"
string targetSelector := @p[team="red"];

@entity targetSelector Pos
/give $(targetSelector) diamond
```

## Usernames & UUIDs

If you want to refer to a player by their username or an entity by its UUID, simply use a <Token name=string_literal /> rather than a target selector expression:

```HLMCL
@entity "Steve" ...
@entity "140e3c62-f31a-4aea-8e69-3ad34c464e64" ...
```
