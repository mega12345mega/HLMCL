# Built-In Commands

## `/function hlmcl:cleanup`

Cleans up the results of executing an entrypoint, especially one that failed to clean itself up (eg. due to `max_command_sequence_length`). Most importantly, this includes killing any leftover text_display entities. It also includes resetting `exit_value`, `localvars`, and `stack`.

Other than clearing extra text_display entities, there is no reason to run `hlmcl:cleanup` before running another entrypoint, even if the previous one failed.

Unless you suspect previous entrypoint(s) failed to fully execute, you generally do not need to run this command after running entrypoints.

## `/function hlmcl:destroy`

Removes all traces of HLMCL having been ran, involving clearing out `hlmcl:data` and killing any leftover text_display entities.

::: danger DANGER: UNDEFINED BEHAVIOR
Running an entrypoint after running `hlmcl:destroy` and before reloading the datapack results in [undefined behavior](/reference/undefined_behavior)! HLMCL does some internal setup using the `minecraft:load` function tag. This command DOES NOT stop entrypoints tagged with `minecraft:tick`, so delete them and `/reload` before running `hlmcl:destroy`.
:::

::: danger
As you might expect, this even deletes `immortal` global variables.
:::
