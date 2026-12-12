# Type Specification Expressions

Type: The specified type

<pre class=grammar>
<Token name="type:" /><Token name=identifier desc=type /><Token name=open_paren /><Grammar name=expr /><Token name=close_paren />
</pre>

See also: <Grammar name="expr/atom/is_type" />, <Grammar name="expr/atom/to_type" />

## Examples

```HLMCL
type:int(0) # 0 with type int
type:any("str") # "str" with type any
type:string(@entity @p SelectedItem.id) # The selected item id with type string
```

## Purpose

Pretend something of type <Type name=any /> is a more specific type you know it must be. There is no type checking or value conversion. Use <Grammar name="expr/atom/is_type" /> to confirm the type of a variable before specifying:

```HLMCL
any someVariable;
if (is:compound(someVariable)) {
	compound someVariableAsCompound := type:compound(someVariable);
}
```

::: danger DANGER: UNDEFINED BEHAVIOR
Specifying the wrong type results in [undefined behavior](/reference/undefined_behavior)!
:::
