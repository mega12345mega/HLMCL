# Literal Expressions

|Name|Token|Type|
|-|-|-|
|Boolean|<Token name="true" /> \| <Token name="false" />|<Type name=bool />|
|Integer|<Token name="integer_literal" />|<Type name=byte /> \| <Type name=short /> \| <Type name=int /> \| <Type name=long />|
|Float|<Token name="float_literal" />|<Type name=float /> \| <Type name=double />|
|String|<Token name="string_literal" />|<Type name=string />|
|NBT|<Token name="snbt_literal" />|Any NBT type|

## Examples

```HLMCL
false
1_000
3.14d
"Hello, $(username)"
`{id: "minecraft:diamond", count: 1}`
```
