# Making Changes Easily

## Better Datapack Path

Instead of placing the new datapack right next to your `.hlmcl` file, place it directly into Minecraft's installed datapacks folder!

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl "<game directory>/saves/<World Name>/datapacks/hello_world_datapack" namespace
```

This way, you only need to run `/reload` after you have ran the compiler.

## Wipe Datapack

As you make changes, different functions will get added and removed from the compiled datapack. By default, the compiler only adds functions, never removing old ones. Instead of manually deleting the datapack folder to keep it fully up to date, you can use the compiler option `--wipe-datapack` (or `-w` for short), which deletes the entire datapack before compiling.

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl hello_world_datapack namespace --wipe-datapack
```

::: danger
If you have manually added anything to the datapack after compiling, these changes will be lost forever! In general, it is *highly* recommended you keep any additional files such as assets in a completely separate datapack, since the HLMCL datapack will be freely modified by the compiler.
:::

## Auto Recompile

Instead of manually re-running the compile command, you can use the compiler option `--auto-recompile` (or `-r` for short), which waits for changes to be made to your HLMCL code and automatically recompiles when they are detected.

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl hello_world_datapack namespace --auto-recompile
```

## All Together

```
java -jar HLMCL-<version>-all.jar hello_world.hlmcl "<game directory>/saves/<World Name>/datapacks/hello_world_datapack" namespace --wipe-datapack --auto-recompile
```

By combining all of these tips, running changes now looks like this:

1. Save your `.hlmcl` file
2. Run `/reload`

Consider saving your completed compile command to something like a `.bat` file so you can easily run it again later.
