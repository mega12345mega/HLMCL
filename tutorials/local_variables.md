# Local Variables

See also: [Declaration Statements](/reference/grammar/stmt/declaration), [Assignment Expressions](/reference/grammar/expr/assignment), [Increment/Decrement Expressions](/reference/grammar/expr/increment_decrement), [Numeric Math Expressions](/reference/grammar/expr/num_math)

All variables are defined with a type and a name:

```HLMCL
int num;
```

This creates a variable named `num` with the type `int`. It receives the default value for the type `int`, namely `0`. See [Types](/reference/types) for the full list of supported types and default values.

Variables are assigned values with the `:=` operator:

```HLMCL
num := 123;
```

You can combine variable declaration and assignment if you want to start with a non-default value:

```HLMCL
int num2 := 1;
```

The standard math operators work like you might expect from other programming languages:

```HLMCL
# Adds num and num2, assigning the result to the new variable sum with type int
int sum := num + num2; # sum == 124

# Assigns num to the product of num and 2
num *= 2; # num == 246

# Increases num2 by 1
++num2; # num2 == 2
```

::: note
Postfix increment/decrement operators (`num++`, `num--`) are not currently supported. You must use prefix (`++num`, `--num`).
:::
