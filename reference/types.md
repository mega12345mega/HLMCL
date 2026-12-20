# Types

See also: [NBT Data Types](https://minecraft.wiki/w/NBT_format#NBT_Data_Types)

|Type|Description|Default Value|
|-|-|-|
|<span id="any">`any`</span>|Can hold any value|`0`|
|<span id="bool">`bool`</span>|true or false, internally represented as `1b` and `0b` respectively|`false`|
|<span id="byte">`byte`</span>|NBT byte|`0b`|
|<span id="short">`short`</span>|NBT short|`0s`|
|<span id="int">`int`</span>|NBT int|`0`|
|<span id="long">`long`</span>|NBT long|`0L`|
|<span id="float">`float`</span>|NBT float|`0f`|
|<span id="double">`double`</span>|NBT double|`0d`|
|<span id="string">`string`</span>|NBT string|`""`|
|<span id="list">`list`</span>|NBT list|`[]`|
|<span id="blist">`blist`</span>|NBT byte array|`[B;]`|
|<span id="ilist">`ilist`</span>|NBT int array|`[I;]`|
|<span id="llist">`llist`</span>|NBT long array|`[L;]`|
|<span id="compound">`compound`</span>|NBT compound|`{}`|

## Type Categories

|Category|Types|
|-|-|
|<span id="int-like">int-like</span>|`byte`, `short`, `int`, `long`|
|<span id="float-like">float-like</span>|`float`, `double`|
|<span id="list-like">list-like</span>|`list`, `blist`, `ilist`, `llist`|
|<span id="number">number</span>|`byte`, `short`, `int`, `long`, `float`, `double`|
|<span id="small number">small number</span>|`byte`, `short`, `int`, `float`|
|<span id="big number">big number</span>|`long`, `double`|
|<span id="collection">collection</span>|`list`, `blist`, `ilist`, `llist`, `compound`|
|<span id="complex">complex</span>|`list`, `compound`|
