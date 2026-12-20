# String Concatenation Expressions

Type: <Type name=string />

<pre class=grammar>
<Grammar name=expr /> <Token name=add /> <Grammar name=expr />
</pre>

::: note
At least one of the expressions has to have the type <Type name=string />. If one is not, it is treated as if `to:string(<expr>)` was called (see <Grammar name="expr/atom/to_type" /> for [converting to strings](/reference/grammar/expr/atom/to_type#converting-to-string)).
:::

## Examples

```HLMCL
"Player: " + username
"Health: " + type:float(@entity @p Health)
"minecraft:textures/" + path
```

::: tip
It may be easier and faster to use [macros](/reference/tokens/macros) to construct strings with variables:

```HLMCL
"Player $(username) was just banned by $(admin) for $(days) days for $(reason)!"
```
:::

::: tip
If the resulting string will be sent as a text component, it may be faster to use [reference macros](/reference/tokens/macros#reference-macro-types):

```HLMCL
/tellraw @a {"Player ", $[itext:username], " was just banned by ", $[itext:admin], " for ", $[ptext:days], " days for ", $[itext:reason]}
```
:::
