# If Statements

See also: [If Statements](/reference/grammar/stmt/if), [Inline If Expressions](/reference/grammar/expr/inline_if), [Comparison Expressions](/reference/grammar/expr/compare), [Boolean Math Expressions](/reference/grammar/expr/bool_math), [Not Expressions](/reference/grammar/expr/not)

If statements look pretty typical:

```HLMCL
if (deathCount >= 10) {
	reset();
	/say You lost!
} else {
	++deathCount;
	/say You died! You have $(10 - deathCount) lives remaining.
}
```

All of the standard comparison operators are supported (`==`, `!=`, `<`, `>`, `<=`, `>=`), along with some of the standard boolean operators (`!`, `&`, `|`):

```HLMCL
if (!attackCooldown & (targetDistance <= 10 | reachHackEnabled)) {
	/execute at @n[distance=0.001..] run summon tnt ~ ~ ~
}
```

Note that there are not currently short-circuiting boolean operators.

You can also use inline if expressions (ternary operator):

```HLMCL
/kill $(onlyPlayers ? "@a" : "@e")
```
