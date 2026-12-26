# Global Variables

See also: [Global Variables](/reference/grammar/global/variable)

Global variable declarations look similar to local variables, except they additionally include a persistence level before the type:

```HLMCL
runtime list players;
```

See the list of persistences, what they do, and important warnings in the reference for [Global Variables](/reference/grammar/global/variable#persistence).

Global variables allow data to be stored in between entrypoint calls:

```HLMCL
runtime list players;

entrypoint add_player(string name) {
	players [+]= name;
}

entrypoint print_players() {
	for (int i := 0; i < //data get storage hlmcl:data globals.runtime.players//; ++i)
		/say $(players[i])
}
```

```
/function namespace:add_player {args:{name:"Steve"}}
/function namespace:add_player {args:{name:"Alex"}}
/function namespace:print_players
# Prints both Steve and Alex
```

If you need to initialize a global variable to something other than the default for the type, then you must do something like this:

```HLMCL
entrypoint init() tagged load {
	# Herobrine is always playing
	players := ["Herobrine"];
}
```

The important part here is `tagged load`, which adds the entrypoint `init` to the [function tag](https://minecraft.wiki/w/Function_tag_(Java_Edition)) `minecraft:load`. That function tag is executed whenever your datapack is loaded. Note that, unlike local variables, declaring global variables with `:=` for a different initial value is not supported.

You can use global variables to detect when your datapack has been installed for the first time:

```HLMCL
immortal bool anyVersionInstalled;
program bool currentVersionInstalled;

entrypoint init() tagged load {
	if (!anyVersionInstalled) {
		anyVersionInstalled := true;
		currentVersionInstalled := true;
		/say Welcome to an awesome datapack! Here's what you need to know ...
	} else if (!currentVersionInstalled) {
		currentVersionInstalled := true;
		/say It looks like you just updated my datapack! Here's what changed ...
	}
}
```
