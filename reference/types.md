# Types

See also: [NBT Data Types](https://minecraft.wiki/w/NBT_format#NBT_Data_Types)

|Type|Description|Default Value|
|-|-|-|
|`any`|Can hold any value|`0`|
|`bool`|true or false, internally represented as `1b` and `0b` respectively|`false`|
|`byte`|NBT byte|`0b`|
|`short`|NBT short|`0s`|
|`int`|NBT int|`0`|
|`long`|NBT long|`0L`|
|`float`|NBT float|`0f`|
|`double`|NBT double|`0d`|
|`string`|NBT string|`""`|
|`list`|NBT list|`[]`|
|`blist`|NBT byte array|`[B;]`|
|`ilist`|NBT int array|`[I;]`|
|`llist`|NBT long array|`[L;]`|
|`compound`|NBT compound|`{}`|

## Type Categories

|Category|Types|
|-|-|
|int-like|`byte`, `short`, `int`, `long`|
|float-like|`float`, `double`|
|list-like|`list`, `blist`, `ilist`, `llist`|
|number|`byte`, `short`, `int`, `long`, `float`, `double`|
|small number|`byte`, `short`, `int`, `float`|
|big number|`long`, `double`|
|complex|`list`, `blist`, `ilist`, `llist`, `compound`|
