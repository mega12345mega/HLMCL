# Undefined Behavior

Undefined behavior occurs when some assumption is broken.

::: danger
Avoid undefined behavior at all costs.
:::

## Examples

```HLMCL
# Type pollution
int num := 1;
string str := type:string(type:any(num));

# Unsafe raw macro with an invalid character
string doubleQuote := '"';
string str := "$!(doubleQuote)";
```

## What is the danger?

The effects of undefined behavior can range from no issue at all to complete chaos and destruction.

```HLMCL
int num := 1;
string str := type:string(type:any(num));
int num2 := type:int(type:any(str));
# num2 is likely 1 with no issue

# But I wouldn't trust it if the entire Minecraft world is on the line
/fill $(-num2) $(-num2) $(-num2) $(num2) $(num2) $(num2) air
```

Worse, undefined behavior can propagate. The code that generates the dangerous `num2` value may be in a completely different function from where it used.

### Stack Corruption

One of the worst potential outcomes of undefined behavior is stack corruption, which will corrupt the execution of the entire rest of the program.

```HLMCL
void horribleFunction() {
	/data modify storage hlmcl:data stack append value "RIP program"
}

void victim() {
	int importantVariable := 100;
	horribleFunction();
	
	# Local variables fail to restore, so importantVariable is now undefined
	# The stack continues to be corrupt
}
```

::: info
While this may sound extremely unlikely to occur, something as simple as an incorrect unsafe raw macro could produce this effect:

```HLMCL
string str := '$!("'")';
```

```mcfunction
# Fails to execute
/data modify storage hlmcl:data stack append value '''

# Sets str to whatever happens to be on top of the stack
/data modify storage hlmcl:data localvars.str set from storage hlmcl:data stack[-1]

# In removing a value that was never added in the first place, the stack is now corrupt
/data remove storage hlmcl:data stack[-1]
```
:::
