# Lists And Compounds (Collections)

See also: [List Expressions](/reference/grammar/expr/atom/list), [Compound Expressions](/reference/grammar/expr/atom/compound), [Paths](/reference/grammar/path/index), [Collection Modification Expressions](/reference/grammar/expr/collection_mod), [Type Specification Expressions](/reference/grammar/expr/atom/specify_type)

Lists and compounds are created using using syntax that should be familiar from SNBT:

```HLMCL
list pos := [1, 2, 3];

blist byteArray := [B;0b];
ilist intArray := [I;0];
llist longArray := [L;0L];

compound account := {
	player: "Alex",
	money: 1_000_000,
	history: [
		{ from: "Steve", amount: 5_000 }
	]
};
```

Note that string values must be wrapped in quotes; otherwise, they will be interpreted as HLMCL code. This allows you to refer to variables or do other logic while constructing a collection:

```HLMCL
string to := "Alex";
string from := "Steve";
int amount := 5_000;
compound account := {
	player: to,
	money: type:int(accounts[to].money) + amount,
	history: type:list(accounts[to].history) [+] { from: from, amount: amount }
};
```

You can refer to values within collections using syntax similar to [NBT paths](https://minecraft.wiki/w/NBT_path):

```HLMCL
any x := pos[0];
any lastStevePayment := account.history[{from:"Steve"}].amount;
```

Once again, you can use variables or other expressions in place of path elements:

```HLMCL
compound filter := {from:"Steve"};
string key := "amount";
any info := account.history[filter][key];
```

Note that you will likely need to [type specify](/reference/grammar/expr/atom/specify_type) the result if you need something other than `any`:

```HLMCL
int money := type:int(accounts[username].money);
```

See [Collection Modification Expressions](/reference/grammar/expr/collection_mod) for details on operators for modifying collections. Here is an example:

```HLMCL
list list := [1, 2] [+] 3; # list == [1, 2, 3]
```

Note that in HLMCL, unlike other programming languages, collections are always copied just like other primitive types. You must re-assign to update a collection:

```HLMCL
entrypoint main() {
	int num := 1;
	list collection := [1];
	
	uselessFunction(num, collection);
	
	# num == 1
	# collection == [1]
	
	# Note lack of '=' for assignment
	num + 1;
	collection [+] 2;
	
	# num == 1
	# collection == [1]
	
	# Equivalent to: num := num + 1;
	# Equivalent to: ++num;
	num += 1;
	
	# Equivalent to: collection := collection [+] 2;
	collection [+]= 2;
	
	# num == 2
	# collection == [1, 2]
}

void uselessFunction(int num, list collection) {
	# Just like how assignments to num are restricted to uselessFunction ...
	num += 1;
	
	# Assignments to collection are restricted to uselessFunction
	collection [+]= 2;
	
	# num == 2
	# collection == [1, 2]
}
```
