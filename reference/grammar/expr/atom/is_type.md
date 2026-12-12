# Type Check Expressions

Type: <Type name=bool />

<pre class=grammar>
<Token name="is:" /><Token name=identifier desc=type /><Token name=open_paren /><Grammar name=expr /><Token name=close_paren />
</pre>

See also: <Grammar name="expr/atom/to_type" />, <Grammar name="expr/atom/specify_type" />

## Examples

```HLMCL
is:string("str") # true
is:int(0b) # false
is:compound(@entity @p SelectedItem) # true if the player is holding an item
```
