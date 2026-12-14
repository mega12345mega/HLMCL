# Raw Target Selector Arguments

<pre class=grammar>
<Token name=open_square /><Grammar name=expr /><Token name=close_square />[[<Token name=not />]<Token name=equals /><Grammar name=expr />]
</pre>

::: note
Unlike commands, you must write `=!` as `!=`.
:::

## Examples

```HLMCL
["tag"]!=""
[axis]=value
["sort=nearest,limit=1"]
```

## Result

The expression(s) are inserted into the output string along with the `=` or `!=` if provided:

```HLMCL
# "@n[tag!=]"
@n[["tag"]!=""]

# "@a[x=1.23]"
@a[["x"]=1.23]

# "@e[sort=nearest,limit=1]"
@e[["sort=nearest,limit=1"]]
```

::: tip
If you need to pass around multiple target selector arguments, writing them as a single comma-separated string allows all of them to be inserted into the final target selector at once with `[args]` as shown above with `"sort=nearest,limit=1"`.
:::

::: warning
Both <Grammar name="expr/atom/reference" /> and <Grammar name="expr/assignment" /> require the selector to select at most 1 entity. By using raw target selector arguments, you are likely inhibiting the warning that checks for a `limit=1` on `@a` and `@e`.
:::
