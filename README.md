# High Level Minecraft Language (HLMCL)

[Documentation](https://mega12345mega.github.io/HLMCL/): [Getting Started](https://mega12345mega.github.io/HLMCL/tutorials/getting_started.html) - [Reference](https://mega12345mega.github.io/HLMCL/reference/) - [Source](https://github.com/mega12345mega/HLMCL/tree/docs)

A custom programming language specifically designed for generating `.mcfunction` files for Minecraft datapacks. See the documentation to learn more.

## Sample Code

```HLMCL
# Define a global variable
program int score;

# Ran when the datapack is loaded
entrypoint init() tagged load {
	score := 0;
}

# Ran manually with /function namespace:win {args:{points:10}}
entrypoint win(int points) {
	score += points;
	/say $(points) points have been won, for a total of $(score)!
	
	if (score > 0) {
		updateChest();
	}
}

# Ran by other HLMCL code, rather than /function
void updateChest() {
	# Set diamonds to a chest, where the number of diamonds is the value of the variable score
	@block 0 64 0 Items := [{Slot:0b,id:"minecraft:diamond",count:score}];
}
```

## Building

```
git clone https://github.com/mega12345mega/HLMCL.git
gradlew shadowJar
```

The built file is `build/libs/HLMCL-<version>-all.jar`

## Running

Install Java 25 or later, and then run:

```
java -jar HLMCL-<version>-all.jar --help
```
