# Single Value Target Selector Arguments

<pre class=grammar>
<Token name=identifier desc=name />[<Token name=not />]<Token name=equals />[<Grammar name=expr desc=value />]
</pre>

::: note
The name has to be one of the standard target selector argument names. They are listed below. Additionally, whether or not `!=` is allowed and whether or not no value is allowed depends on the argument name.
:::

::: note
Unlike commands, you must write `=!` as `!=`.
:::

## Examples

```HLMCL
x=minX
tag!=
gamemode="creative"
type!="player"
```

## Allowed Argument Names

|Name|`!=` Allowed|No Value Allowed|
|-|-|-|
|x|||
|y|||
|z|||
|dx|||
|dy|||
|dz|||
|limit|||
|sort|||
|predicate|||
|tag|&check;|&check;|
|team|&check;|&check;|
|gamemode|&check;||
|name|&check;||
|type|&check;||
|nbt|&check;||
