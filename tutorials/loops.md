# Loops

See also: [While Statements](/reference/grammar/stmt/while), [For Statements](/reference/grammar/stmt/for), [Redo Statements](/reference/grammar/stmt/redo), [Next Statements](/reference/grammar/stmt/next), [Done Statements](/reference/grammar/stmt/done)

Both standard while and for loops are supported:

```HLMCL
while (queuedMessages != []) {
	/say $(queuedMessages[0])
	queuedMessages {-}= 0;
}
```

```HLMCL
for (int i := 0; i < 10; ++i) {
	/summon zombie ~ ~ ~
}
```

There are several statements for interrupting the flow of a loop. Firstly, within for loops, the redo statement stops the current iteration of the loop and skips the update. Another iteration of the loop is then started (including re-checking the condition):

```HLMCL
for (int i := 0; i < 10; ++i) {
	int roll := //random value 1..6//;
	
	if (roll == 6) {
		/say Rolled a 6 ... rolling again
		redo;
	}
	
	if (roll <= 2) {
		/say Rolled a $(roll) ... you forded the river with minimal injury
	} else {
		/say Rolled a $(roll) ... the local loch ness monster ate half your food
		food /= 2;
	}
}
```

There is also a `next` statement (aka `continue` in other programming languages), which stops the current iteration of the loop but still executes the update and continues looping like normal:

```HLMCL
for (int i := 0; i < 10; ++i) {
	int roll := //random value 1..6//;
	
	if (roll != 1) {
		/say Rolled a $(roll) ... nothing weird happens
		next;
	}
	
	/say Rolled a 1 ... you step on something
	
	roll := //random value 1..6//;
	
	if (roll <= 2) {
		/say It's an apple!
		++food;
	} else if (roll <= 4) {
		/say It's an old cart! You disassemble it for wood.
		wood += 3;
	} else {
		/say It's a landmine! You lose.
		exit;
	}
}
```

Finally, there is a `done` statement (aka `break` in other programming languages), which stops the loop entirely:

```HLMCL
while (true) {
	playTurn();
	
	if (dead) {
		/say You're dead! You lose.
		done;
	}
	
	/say You live to see another turn
	
	temperature += //random value -5..5//;
	/say The winds shift ... the temperature is now $(temperature) °C
}
```
