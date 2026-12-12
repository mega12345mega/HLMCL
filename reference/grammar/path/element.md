# Path Elements

|Grammar|Target|Points To|
|-|-|-|
|<Grammar name="path/filter" /><br />This can only be used if it is the first path element.|<Type name=compound />|The root if it also matches the filter|
|[<Token name=period />]<Token name=identifier desc=key />[<Grammar name="path/filter" />]<br />There must not be a period if this is the first path element. Otherwise there must be a period.|<Type name=compound />|The value with the specified key, only if the value also matches the filter if one is provided|
|<Token name=open_square /><Grammar name=expr desc=index /> with type <Type name=byte /> \| <Type name=short /> \| <Type name=int /> \| <Type name=long /><Token name=close_square />|<Type name=list />|The entry in the specified index|
|<Token name=open_square /><Grammar name=expr desc=key /> with type <Type name=string /><Token name=close_square />[<Grammar name="path/filter" />]|<Type name=compound />|The value with the specified key, only if the value also matches the filter if one is provided|
|<Token name=open_square /><Grammar name=expr desc=filter /> with type <Type name=compound /><Token name=close_square />|<Type name=list />|The entries [matching](filter#matching) the specified filter|
|<Token name=open_square /><Token name=close_square />|<Type name=list />|All entries|

## Examples

```HLMCL
{Tags:["frozen"]}
CustomName
[length - 1]
[keyVar]{filterVar}
[{color:"gold"}]
[]
```
