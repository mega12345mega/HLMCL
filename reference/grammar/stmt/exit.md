# Exit Statements

<pre class=grammar>
<Token name=exit /> [<Grammar name=expr desc="int result" />]<Token name=semicolon />
</pre>

## Examples

```HLMCL
exit;
exit 0;
exit numChanges;
```

## Purpose

Immediately stop all code execution and set the result of the original `/function entrypoint` call to the value of the expression if one is provided (defaults to `0`).
