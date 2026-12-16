---
layout: home

hero:
  name: HLMCL
  text: High Level Minecraft Language
  tagline: Generate vanilla Minecraft datapacks
  actions:
    - theme: brand
      text: Getting Started
      link: /tutorials/getting-started
    - theme: alt
      text: Reference
      link: /reference/index
    - theme: alt
      text: Technical Details
      link: /technical/index

features:
  - title: High-Level Language Features
    details: Variables, loops, functions, recursion, string templates
  - title: Minecraft-Native Syntax
    details: SNBT, NBT paths, entity selectors, and more are based on Minecraft's syntax to be as intuitive as possible
  - title: Type Safety
    details: The type of every variable and expression is known and enforced at compile time to reduce errors and significantly improve performance at runtime
---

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
