# For Statements

<pre class=grammar>
<Token name=for /> <Token name=open_paren /><Grammar name=stmt desc=init />[<Token name=semicolon />] [<Grammar name=expr desc=condition />]<Token name=semicolon /> [<Grammar name=expr /> | <Grammar name=stmt /> <em>update</em>]<Token name=close_paren />
	<Grammar name=stmt desc="for true" />
</pre>

::: note
The semicolon after the init statement is required if the init statement does not end with a semicolon. Otherwise, it must be excluded.
:::

## Examples

```HLMCL
for (int i = 0; i < 10; ++i)
	/say i is $(i)

int i;
for ({
	/say Setting up loop ...
	i := 0;
}; i < 10; {
	/say Updating i ...
	++i;
}) {
	/say i is $(i)
}

for (;;) {
	if (//?execute unless entity @e[type=tnt]//)
		done;
	/kill @n[type=tnt]
	/say Killed 1 TNT
}
```

## Init & Update Execution Context

For the purposes of the <Grammar name="stmt/redo" />, <Grammar name="stmt/next" />, and <Grammar name="stmt/done" />, the init and update code is executed outside of the loop they are supporting:

```HLMCL
while (...) {
	for ({
		# These affect the while loop
		redo; # Not allowed here (no redos in whiles)
		next;
		done;
	}; ...; {
		# These affect the while loop
		redo; # Not allowed here (no redos in whiles)
		next;
		done;
	}) {...}
}
```

::: tip
If you are relying on this behavior, seriously reconsider your design choices.
:::
