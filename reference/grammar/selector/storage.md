# Storage Selectors

Refers to: [Command storage](https://minecraft.wiki/w/Command_storage_format)

End type: If the path is only a root filter, then <Type name=compound />, otherwise <Type name=any />

<pre class=grammar>
<Token name="@storage" /> (<Grammar name=mc_identifier /> | <Token name=open_square /><Grammar name=expr /><Token name=close_square /> <em>storage</em>) <Grammar name=path />
</pre>

## Examples

```HLMCL
@storage morerocks:discovered list
@storage database players[{name:"Alex"}].points
@storage [storageVar] {}
```

::: danger DANGER: UNDEFINED BEHAVIOR
Referring to `hlmcl:data` results in [undefined behavior](/reference/undefined_behavior)!
:::

::: tip
<strong>For educational purposes only</strong>, you can inspect `hlmcl:data` to see what is happening under the hood. Do not leave any references to `hlmcl:data` in actual datapacks. Do not run any datapacks that reference `hlmcl:data` within important worlds without a backup.

```HLMCL
list stack := type:list(@storage hlmcl:data stack);
compound localvars := type:compound(@storage hlmcl:data localvars);
compound globals := type:compound(@storage hlmcl:data globals);
```
:::
