# Declaration Statements

<pre class=grammar>
<Token name=identifier desc=type /> <Token name=identifier desc=name /> [<Token name=colon /><Token name=equals /> <Grammar name=expr desc=value />]<Token name=semicolon />
</pre>

## Examples

```HLMCL
int localVar;
compound text := {text: "msg", color: "gold"};
any components := @entity @s SelectedItem.components;
```

## Default Value

If an initial value isn't supplied, the variable will get the [default value](/reference/types) for its type.
