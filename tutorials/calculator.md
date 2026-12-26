# Calculator

Using everything that's been covered so far, lets build a simple calculator!

Before going through this tutorial, try to build this yourself:

1. Create an entrypoint called `add` that takes two integer arguments to be added
2. Calculate the sum of the two arguments and save it to a variable
3. Tell `@s` the equation and final sum using `/tellraw`
4. Exit with the sum

::: details Step 1

Entrypoints have this structure:

```HLMCL
entrypoint <name>(<args>) {
	...
}
```

Filling in the provided names, you get this:

```HLMCL
entrypoint add(<type> num1, <type> num2) {
	...
}
```

Since the arguments are integers, lets use the `int` type:

```HLMCL
entrypoint add(int num1, int num2) {
	...
}
```

:::

::: details Step 2

Lets create a new local variable to hold the final value:

```HLMCL
<type> sum;
```

Since we are adding `int`s, the final result will also be an `int`:

```HLMCL
int sum;
```

Assigning a value to `sum` requires the `:=` operator:

```HLMCL
int sum := <value>;
```

Finally, the `+` operator is used to add two values:

```HLMCL
int sum := num1 + num2;
```

:::

:::: details Step 3

Here is roughly what the `/tellraw` command should look like:

```HLMCL
/tellraw @s [<num1>, " + ", <num2>, " = ", <sum>]
```

We can use macros to insert the various required values. Note that text components require numbers to be within quotes (so they are strings):

```HLMCL
/tellraw @s ["$(num1)", " + ", "$(num2)", " = ", "$(sum)"]
```

::: tip
Using the more advanced [Reference Macro](/reference/tokens/macros.html#reference-macro-types), you can allow Minecraft to read the numbers without having to use an actual macro in the produced datapack:

```HLMCL
/tellraw @s [$[ptext:num1], " + ", $[ptext:num2], " = ", $[ptext:sum]]
```
:::

::::

::: details Step 4

Exiting uses `exit`:

```HLMCL
exit <value>;
```

Simply inserting `sum` will make the entrypoint exit with the value of `sum`:

```HLMCL
exit sum;
```

:::

::: details Final Solution

Here is everything put together:

```HLMCL
entrypoint add(int num1, int num2) {
	int sum := num1 + num2;
	/tellraw @s ["$(num1)", " + ", "$(num2)", " = ", "$(sum)"]
	exit sum;
}
```

:::

To call an entrypoint that takes arguments, pass the arguments as a compound named `args`:

```
/function namespace:add {args:{num1:3,num2:4}}
```

Result in Minecraft:

```
Running function namespace:add
3 + 4 = 7
Function namespace:add returned 7
```

If you are automatically calling an entrypoint from a command block or other datapack, you don't need to manually save the result with `execute store`. The exit value is already saved in the storage `hlmcl:data` at path `exit_value`:

```
/data get storage hlmcl:data exit_value
```
