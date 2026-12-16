# Root

<pre class=grammar>
<Grammar name=global />
...
</pre>

## Example

```HLMCL
program int score;

entrypoint init() tagged load {
	score := 0;
}

entrypoint win(int points) {
	score += points;
	/say $(points) points have been won, for a total of $(score)!
	
	if (score > 0) {
		updateChest();
	}
}

void updateChest() {
	@block 0 64 0 Items := [{Slot:0b,id:"minecraft:diamond",count:score}];
}
```
