# Type Conversion Expressions

Type: The converted type

<pre class=grammar>
<Token name="to:" /><Token name=identifier desc=type /><Token name=open_paren /><Grammar name=expr /><Token name=close_paren />
</pre>

See also: <Grammar name="expr/atom/is_type" />, <Grammar name="expr/atom/specify_type" />

## Examples

```HLMCL
to:float(3.14d) # 3.14f with type float
to:string({a: "b", c: [1, 2, 3]}) # '{a: "b", c: [1, 2, 3]}' with type string
to:long(3b) # 3L with type long
```

## Purpose

Convert a value of one type into another. Only some conversions are allowed, but the types are checked by the compiler.

## Allowed Conversions

|From|To|
|-|-|
|<Type name=any />|<Type name=string />|
|Any number type|Any number type|
|Any type|Itself|

## Converting to string

Most types are converted to a string via a [macro](https://minecraft.wiki/w/Function_(Java_Edition)#Macros) argument. However, <Type name=list />, <Type name=compound />, and <Type name=any /> must instead be converted by concatenating a resolved [text component](https://minecraft.wiki/w/Text_component_format#NBT_Values) as they may contain quotes. In the case of <Type name=any />, this may result in a slightly different string.

|From|To (type known)|To (type any)|
|-|-|-|
|`true`|`"1"`|`"1b"`|
|`1b`|`"1"`|`"1b"`|
|`1s`|`"1"`|`"1s"`|
|`1`|`"1"`|`"1"`|
|`1L`|`"1"`|`"1L"`|
|`1f`|`"1"`|`"1.0f"`|
|`1d`|`"1"`|`"1.0d"`|
|`"str"`|`"str"`|`"str"`|
|`[false, "str", 3.14f]`|<em>N/A</em>|`'[0b, "str", 3.14f]'`|
|`[B; 1b, 2b, 3b]`|`"[B;1b,2b,3b]"`|`"[B; 1b, 2b, 3b]"`|
|`[I; 1, 2, 3]`|`"[I;1,2,3]"`|`"[I; 1, 2, 3]"`|
|`[L; 1L, 2L, 3L]`|`"[L;1L,2L,3L]"`|`"[L; 1L, 2L, 3L]"`|
|`{a: false, b: "str", c: 3.14f}`|<em>N/A</em>|`'{a: 0b, b: "str", c: 3.14f}'`|

::: warning
Converting via text component concatenation is extremely slow, and should be avoided when possible.
:::

::: tip
If you know a <Type name=list /> or <Type name=compound />, when passed as a macro argument, will not produce any quotes of a specific type or contain any escape sequences, you can more efficiently convert using an [unsafe raw macro](/reference/tokens/macros#unsafe-raw-escape-type):
```HLMCL
# '{a:0b,b:"str",c:3.14f}'
'$!({a: false, b: "str", c: 3.14f})'
```
:::
