# Hello World

## Write your first program

Create a text file named `hello_world.hlmcl` and type this in:

```HLMCL
entrypoint main() {
	/say Hello World!
}
```

## Compile

To convert your program into a datapack, run this command:

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl hello_world_datapack namespace
```

You should get this message:

```
COMPILE FINISHED: Compiled datapack with no warnings
```

There is now a folder called `hello_world_datapack` which is your completed datapack.

## Run

Load the datapack in Minecraft (see the [Minecraft Wiki's Data Pack](https://minecraft.wiki/w/Data_pack#Usage) page or other online tutorials if you are unsure how to install a datapack).

Once in a Minecraft world with the datapack enabled, run this command:

```
/function namespace:main
```

You should get these messages:

```
Running function namespace:main
[yourname] Hello World!
Function namespace:main returned 0
```

## Explanation

Let's start with the HLMCL file:

```HLMCL
entrypoint main() {
	/say Hello World!
}
```

The first line creates the function `main`. It is declared as an entrypoint, which means that it can be executed directly with `/function`. The empty parentheses indicate that the function takes no arguments.

Everything within the curly braces is executed when the function is executed. Right now there is a single statement: `/say Hello World!`. Lines that start with a slash are commands that are executed, in this case the [say command](https://minecraft.wiki/w/Commands/say).

Looking next at the compiler command:

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl hello_world_datapack namespace
```

This instructed HLMCL to compile the code located in `hello_world.hlmcl`. The resulting datapack was located at `hello_world_datapack`. Finally, `namespace` specifies the namespace that all of your functions end up in, which is why you ran `/function namespace:main` instead of something like `/function hello_world:main`.

Finally, the in-game results:

```
Running function namespace:main
[yourname] Hello World!
Function namespace:main returned 0
```

The first and last lines are produced by Minecraft itself when using `/function`. The first line simply indicates the function being ran. The middle line is from the `/say` in the HLMCL code. The last line shows the exit value of the entrypoint. By default, entrypoints produce the exit value `0`. By including the line `exit <some other value>;` within the entrypoint, a different integer would have been shown here.

```HLMCL
entrypoint main() {
	/say Hello World!
	exit 100;
}
```

Produces:

```
Running function namespace:main
[yourname] Hello World!
Function namespace:main returned 100
```

## Reminders

When changing your code, there are several steps that must be taken:

1. Save your `.hlmcl` file
2. Re-run the compile command
3. Load the new datapack with Minecraft, likely including running `/reload`

If any of these steps are missed, you will not see the changes and will likely be very confused. See the next tutorial for how this can be made mostly automatic.
