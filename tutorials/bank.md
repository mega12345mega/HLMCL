# Bank

Let's try to build a simple bank system! It should:

* Allow players to put diamonds in their account
* Allow players to pull diamonds from their account
* Allow players to transfer diamonds to other players
* Allow players to see their current diamond count and transaction history

Here is the storage layout I will use:

```HLMCL
{
	playerName: {
		diamonds: 123,
		transactions: [
			{ action: "put", diamonds: 123 },
			{ action: "pull", diamonds: 123 },
			{ action: "receive", from: "otherPlayer", diamonds: 123 },
			{ action: "send", "to": "otherPlayer", diamonds: 123 }
		]
	}
}
```

Note that `to:` is written as `"to":` so it doesn't get interpreted as a type cast.

::: details Global Variable: accounts

To store everyone's accounts, we can use a global variable:

```HLMCL
immortal compound accounts;
```

`immortal` is used so that the accounts are saved even when the program is modified.

Since the default value (`{}`) is fine, we do not need to create an extra entrypoint to initialize it.

:::

::: details Function: getPlayerName

To do anything, you must know the name of the player executing the command. Mojang has yet to add an easy way to do this. Here is what I ended up finding (I had to look this up):

```HLMCL
string getPlayerName() {
	/summon item_frame ~ -1000 ~ {Tags:["temp"],Item:{id:"minecraft:player_head",count:1},Silent:1b}
	/item modify entity @n[type=item_frame,tag=temp] contents {type:"fill_player_head",entity:this}
	any name := @entity @n[type="item_frame",tag="temp"] Item.components["minecraft:profile"].name;
	/kill @n[type=item_frame,tag=temp]
	
	if (name == 0) # Not being executed by a player
		exit 1;
	
	return type:string(name);
}
```

It uses the item modifier `fill_player_head` to add the player's username to an item (which is stored on a temporary item frame). Note how `name` is checked for failure before blindly specifying as a string to avoid undefined behavior.

:::

::: details Function: initAccount

Before performing any action on an account, it must be created. Instead of requiring the player to create it, we will just call `initAccount` at the start of every entrypoint. Since getting the player name is an expensive operation, the entrypoints will store it and simply pass it in:

```HLMCL
void initAccount(string name) {
	...
}
```

We can check whether or not an account exists by checking for the fallback value of `0`:

```HLMCL
if (accounts[name] == 0) { # Account doesn't exist
	...
}
```

Finally, we just need to set the account to its default value:

```HLMCL
accounts[name] := {diamonds: 0, transactions: []};
```

:::

::: details Entrypoint: put

This entrypoint needs to take a single argument: the (maximum) number of diamonds to enter into the account:

```HLMCL
entrypoint put(int diamonds) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	...
}
```

As specified by the earlier functions, we should start by getting the player name and initializing their account if it doesn't already exist:

```HLMCL
string name := getPlayerName();
initAccount(name);
```

The `/clear` command allows simultaneously removing diamonds from the player's inventory and counting the number of diamonds that were actually there:

```HLMCL
diamonds := //clear @s diamond $(diamonds)//;
```

No diamonds should result in an error message and end to the entrypoint:

```HLMCL
if (diamonds == 0) {
	/tellraw @s {text:"You have no diamonds to add to your account!",color:red}
	return;
}
```

The account total should then be updated:

```HLMCL
accounts[name].diamonds := type:int(accounts[name].diamonds) + diamonds;
```

Along with its transaction history:

```HLMCL
accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "put", diamonds: diamonds};
```

Finally, a success message should be displayed:

```HLMCL
/tellraw @s {text:"Added $(diamonds) diamond$(diamonds == 1 ? "" : "s") to your account!",color:green}
```

:::

::: details Entrypoint: pull

The pull entrypoint should have a similar setup to put:

```HLMCL
entrypoint pull(int diamonds) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	
	string name := getPlayerName();
	initAccount(name);
	
	...
}
```

An empty account should be an error:

```HLMCL
int accountDiamonds := type:int(accounts[name].diamonds);

if (accountDiamonds == 0) {
	/tellraw @s {text:"Your account is empty!",color:red}
	return;
}
```

Otherwise, the number of diamonds should be limited by the account:

```HLMCL
if (accountDiamonds < diamonds)
	diamonds := accountDiamonds;
```

Finally, the transaction should be performed:

```HLMCL
/give @s diamond $(diamonds)

accounts[name].diamonds := accountDiamonds - diamonds;
accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "pull", diamonds: diamonds};

/tellraw @s {text:"Removed $(diamonds) diamond$(diamonds == 1 ? "" : "s") from your account!",color:green}
```

:::

::: details Entrypoint: transfer

This entrypoint is similar to pull, but takes an extra argument for the receiving account:

```HLMCL
entrypoint transfer(int diamonds, string receiver) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	
	string name := getPlayerName();
	initAccount(name);
	
	int accountDiamonds := type:int(accounts[name].diamonds);
	
	if (accountDiamonds == 0) {
		/tellraw @s {text:"Your account is empty!",color:red}
		return;
	}
	
	if (accountDiamonds < diamonds)
		diamonds := accountDiamonds;
	
	...
}
```

The sending account needs to be updated:

```HLMCL
accounts[name].diamonds := accountDiamonds - diamonds;
accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "send", "to": receiver, diamonds: diamonds};
```

The receiving account also needs to be updated, which requires an additional `initAccount` call:

```HLMCL
initAccount(receiver);

accounts[receiver].diamonds := type:int(accounts[receiver].diamonds) + diamonds;
accounts[receiver].transactions := type:list(accounts[receiver].transactions) [+] {action: "receive", from: name, diamonds: diamonds};
```

Finally, both players should be notified:

```HLMCL
string diamondsMsg := "$(diamonds) diamond$(diamonds == 1 ? "" : "s")";
/tellraw @s {text:"Sent $(diamondsMsg) to $(receiver)!",color:green}
/tellraw $(receiver) {text:"$(name) just sent you $(diamondsMsg)!",color:green}
```

:::

::: details Entrypoint: view

The final entrypoint does not require any arguments:

```HLMCL
entrypoint view() {
	string name := getPlayerName();
	initAccount(name);
	
	...
}
```

We'll construct a string containing up to 10 previous transactions, which will then be embedded into the full message later. Using negative indices, they can be read from most to least recent:

```HLMCL
list transactions := type:list(accounts[name].transactions);
string transactionsStr := "Recent transactions:";

if (transactions[0] == 0) {
	transactionsStr := "You have no transaction history";
} else {
	for (int i := -1; i >= -10; --i) {
		any transaction := transactions[i];
		if (transaction == 0)
			done;
		
		string action := type:string(transaction.action);
		int diamonds := type:int(transaction.diamonds);
		
		if (action == "put")
			transactionsStr += "\n+$(diamonds) | Put";
		else if (action == "pull")
			transactionsStr += "\n-$(diamonds) | Pull";
		else if (action == "send")
			transactionsStr += "\n-$(diamonds) | Sent to $(type:string(transaction.to))";
		else
			transactionsStr += "\n+$(diamonds) | Received from $(type:string(transaction.from))";
	}
}
```

Note existence checks using `== 0` and the `type:string()`s within macros so that the strings get injected directly rather than converted into SNBT.

The full message can now be constructed, taking advantage of multiline commands and the fact that backslashes are not interpreted when using `//`:

```HLMCL
int diamonds := type:int(accounts[name].diamonds);

//tellraw @s [
//"----------\n",
//"Balance: $(diamonds) diamond$(diamonds == 1 ? "" : "s")\n",
//"\n",
//$[itext:transactionsStr], "\n",
//"----------",
//]//;
```

:::

::: details Final Solution

```HLMCL
immortal compound accounts;

string getPlayerName() {
	/summon item_frame ~ -1000 ~ {Tags:["temp"],Item:{id:"minecraft:player_head",count:1},Silent:1b}
	/item modify entity @n[type=item_frame,tag=temp] contents {type:"fill_player_head",entity:this}
	any name := @entity @n[type="item_frame",tag="temp"] Item.components["minecraft:profile"].name;
	/kill @n[type=item_frame,tag=temp]
	
	if (name == 0) # Not being executed by a player
		exit 1;
	
	return type:string(name);
}

void initAccount(string name) {
	if (accounts[name] == 0) { # Account doesn't exist
		accounts[name] := {diamonds: 0, transactions: []};
	}
}

entrypoint put(int diamonds) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	
	string name := getPlayerName();
	initAccount(name);
	
	diamonds := //clear @s diamond $(diamonds)//;
	
	if (diamonds == 0) {
		/tellraw @s {text:"You have no diamonds to add to your account!",color:red}
		return;
	}
	
	accounts[name].diamonds := type:int(accounts[name].diamonds) + diamonds;
	accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "put", diamonds: diamonds};
	
	/tellraw @s {text:"Added $(diamonds) diamond$(diamonds == 1 ? "" : "s") to your account!",color:green}
}

entrypoint pull(int diamonds) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	
	string name := getPlayerName();
	initAccount(name);
	
	int accountDiamonds := type:int(accounts[name].diamonds);
	
	if (accountDiamonds == 0) {
		/tellraw @s {text:"Your account is empty!",color:red}
		return;
	}
	
	if (accountDiamonds < diamonds)
		diamonds := accountDiamonds;
	
	/give @s diamond $(diamonds)
	
	accounts[name].diamonds := accountDiamonds - diamonds;
	accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "pull", diamonds: diamonds};
	
	/tellraw @s {text:"Removed $(diamonds) diamond$(diamonds == 1 ? "" : "s") from your account!",color:green}
}

entrypoint transfer(int diamonds, string receiver) {
	if (diamonds <= 0) {
		/tellraw @s {text:"Expected diamonds to be at least 1",color:red}
		return;
	}
	
	string name := getPlayerName();
	initAccount(name);
	
	int accountDiamonds := type:int(accounts[name].diamonds);
	
	if (accountDiamonds == 0) {
		/tellraw @s {text:"Your account is empty!",color:red}
		return;
	}
	
	if (accountDiamonds < diamonds)
		diamonds := accountDiamonds;
	
	accounts[name].diamonds := accountDiamonds - diamonds;
	accounts[name].transactions := type:list(accounts[name].transactions) [+] {action: "send", "to": receiver, diamonds: diamonds};
	
	initAccount(receiver);
	
	accounts[receiver].diamonds := type:int(accounts[receiver].diamonds) + diamonds;
	accounts[receiver].transactions := type:list(accounts[receiver].transactions) [+] {action: "receive", from: name, diamonds: diamonds};
	
	string diamondsMsg := "$(diamonds) diamond$(diamonds == 1 ? "" : "s")";
	/tellraw @s {text:"Sent $(diamondsMsg) to $(receiver)!",color:green}
	/tellraw $(receiver) {text:"$(name) just sent you $(diamondsMsg)!",color:green}
}

entrypoint view() {
	string name := getPlayerName();
	initAccount(name);
	
	list transactions := type:list(accounts[name].transactions);
	string transactionsStr := "Recent transactions:";
	
	if (transactions[0] == 0) {
		transactionsStr := "You have no transaction history";
	} else {
		for (int i := -1; i >= -10; --i) {
			any transaction := transactions[i];
			if (transaction == 0)
				done;
			
			string action := type:string(transaction.action);
			int diamonds := type:int(transaction.diamonds);
			
			if (action == "put")
				transactionsStr += "\n+$(diamonds) | Put";
			else if (action == "pull")
				transactionsStr += "\n-$(diamonds) | Pull";
			else if (action == "send")
				transactionsStr += "\n-$(diamonds) | Sent to $(type:string(transaction.to))";
			else
				transactionsStr += "\n+$(diamonds) | Received from $(type:string(transaction.from))";
		}
	}
	
	int diamonds := type:int(accounts[name].diamonds);
	
	//tellraw @s [
	//"----------\n",
	//"Balance: $(diamonds) diamond$(diamonds == 1 ? "" : "s")\n",
	//"\n",
	//$[itext:transactionsStr], "\n",
	//"----------",
	//]//;
}
```

:::

Results:

```
/function bank:put {args:{diamonds:10}}
Added 10 diamonds to your account!

/function bank:pull {args:{diamonds:1}}
Removed 1 diamond from your account!

/function bank:transfer {args:{diamonds:5,receiver:"Alex"}}
Sent 5 diamonds to Alex!

/function bank:view
----------
Balance: 4 diamonds

Recent transactions:
-5 | Sent to Alex
-1 | Pull
+10 | Put
----------
```
