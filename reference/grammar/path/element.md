# Path Elements

|Name|Grammar|Target|Points To|
|-|-|-|-|
|Root Filter|<Grammar name="path/filter" /><br />This can only be used if it is the first path element.|<Type name=compound />|The root if it also matches the filter|
|Compound Key|[<Token name=period />]<Token name=identifier desc=key />[<Grammar name="path/filter" />]<br />There must not be a period if this is the first path element. Otherwise there must be a period.|<Type name=compound />|The value with the specified key, only if the value also matches the filter if one is provided|
|Compound Key|<Token name=open_square /><Grammar name=expr desc=key /> with type <Type name=string /><Token name=close_square />[<Grammar name="path/filter" />]|<Type name=compound />|The value with the specified key, only if the value also matches the filter if one is provided|
|List Index|<Token name=open_square /><Grammar name=expr desc=index /> with type category <Type name=int-like />|<Type name=list-like />|The entry in the specified index|
|List Filter|<Token name=open_square /><Grammar name=expr desc=filter /> with type <Type name=compound /><Token name=close_square />|<Type name=list-like />|The entries [matching](filter#matching) the specified filter|
|List Entries|<Token name=open_square /><Token name=close_square />|<Type name=list-like />|All entries|

## Examples

```HLMCL
{Tags:["frozen"]}
CustomName
[keyVar]{filterVar}
[length - 1]
[{color:"gold"}]
[]
```
