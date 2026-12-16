# Increment/Decrement Expressions

Type: The end type of the selector

<pre class=grammar>
(<Token name=increment /> | <Token name=decrement />)<Grammar name=selector />
</pre>

This is shorthand for an <Grammar name="expr/assignment" />. See that page for details.

::: note
`++floatVar` is converted into `floatVar += 1` and eventually `floatVar := floatVar + 1`. Since this mixes number types, this fails to compile. Use `floatVar += 1.0` instead.
:::

## Examples

```HLMCL
++counter;
--counter;
```
