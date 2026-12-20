# Operator Precedence

The top of this table is evaluated first.

|Operators|Grammars|
|-|-|
|`x{y}` `x.y` `x.y{z}` `x[y]` `x[y]{z}` `x[]` `x[.]`|<Grammar name="expr/path" />|
|`++x` `--x`<br />`+x` `-x`<br />`!x`|<Grammar name="expr/increment_decrement" /><br /><Grammar name="expr/sign" /><br /><Grammar name="expr/not" />|
|`x * y` `x / y`|<Grammar name="expr/num_math" />|
|`x + y` `x - y` `x [+] y` `x [-] y` `x {-} y`|<Grammar name="expr/num_math" /> <Grammar name="expr/string_concat" /> <Grammar name="expr/collection_mod" />|
|`x == y` `x != y` `x < y` `x > y` `x <= y` `x >= y`|<Grammar name="expr/compare" />|
|`x & y`|<Grammar name="expr/bool_math" />|
|`x \| y`|<Grammar name="expr/bool_math" />|
|`x ? y : z`|<Grammar name="expr/inline_if" />|
|`x := y` `x += y` `x -= y` `x [+]= y` `x [-]= y` `x {-}= y` `x *= y` `x /= y` `x &= y` `x \|= y`|<Grammar name="expr/assignment" />
