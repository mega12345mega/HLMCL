parser grammar HLMCLParser;

options {
	tokenVocab = HLMCLLexer;
}

root: global* EOF;

global:
	variable # VariableGlobal
	| function # FunctionGlobal
	;

variable: persistence=(IMMORTAL | PROGRAM | RUNTIME) type=IDENTIFIER name=IDENTIFIER SEMICOLON;

function: (ENTRYPOINT | return_type=IDENTIFIER) name=IDENTIFIER OPEN_PAREN (IDENTIFIER IDENTIFIER (COMMA IDENTIFIER IDENTIFIER)*)? CLOSE_PAREN (TAGGED mcIdentifier (COMMA mcIdentifier)*)? body=stmt;

stmt:
	OPEN_CURLY stmt* CLOSE_CURLY # BlockStmt
	| IF OPEN_PAREN condition=expr CLOSE_PAREN if_true=stmt (ELSE if_false=stmt)? # IfStmt
	| WHILE OPEN_PAREN condition=expr CLOSE_PAREN while_true=stmt # WhileStmt
	| FOR OPEN_PAREN init=stmt ({_input.LA(-1) == SEMICOLON}? | {_input.LA(-1) != SEMICOLON}? SEMICOLON) (condition=expr)? SEMICOLON (update_expr=expr | update_stmt=stmt)? CLOSE_PAREN for_true=stmt # ForStmt
	| EXIT expr? SEMICOLON # ExitStmt
	| RETURN expr? SEMICOLON # ReturnStmt
	| DONE SEMICOLON # DoneStmt
	| NEXT SEMICOLON # NextStmt
	| REDO SEMICOLON # RedoStmt
	| type=IDENTIFIER name=IDENTIFIER (COLON EQUALS value=expr)? SEMICOLON # DeclarationStmt
	| START_COMMAND_STMT commandPiece* END_COMMAND # CommandStmt
	| expr SEMICOLON # ExprStmt
	| SEMICOLON # NoOpStmt
	;

expr:
	op=(INCREMENT | DECREMENT) selector # IncrementExpr
	| op=(ADD | SUBTRACT | NOT) value=expr # UnaryExpr
	| left=expr op=(MULTIPLY | DIVIDE) right=expr # MultiplyExpr
	| left=expr (op=ADD | op=SUBTRACT | op=OPEN_SQUARE ADD CLOSE_SQUARE | op=OPEN_SQUARE SUBTRACT CLOSE_SQUARE | op=OPEN_CURLY SUBTRACT CLOSE_CURLY) right=expr # AddExpr
	| left=expr (((EQUALS | NOT | LESS_THAN | GREATER_THAN) EQUALS) | LESS_THAN | GREATER_THAN) right=expr # ComparisonExpr
	| left=expr AND right=expr # AndExpr
	| left=expr OR right=expr # OrExpr
	| condition=expr QUESTION if_true=expr COLON if_false=expr # InlineIfExpr
	| selector (op=COLON | op=ADD | op=SUBTRACT | op=OPEN_SQUARE ADD CLOSE_SQUARE | op=OPEN_SQUARE SUBTRACT CLOSE_SQUARE | op=OPEN_CURLY SUBTRACT CLOSE_CURLY | op=MULTIPLY | op=DIVIDE | op=AND | op=OR) EQUALS expr # AssignmentExpr
	| TARGET_SELECTOR_VARIABLE (OPEN_SQUARE (targetSelectorArg (COMMA targetSelectorArg)* COMMA?)? CLOSE_SQUARE)? # TargetSelectorExpr
	| chainableExpr # ChainableExprAlt
	;

chainableExpr:
	chainableExpr pathFilter chainedPathElement* (OPEN_SQUARE PERIOD CLOSE_SQUARE)? # FilterPathExpr
	| chainableExpr {_input.LA(-1) == CLOSE_SQUARE && _input.LA(-2) == PERIOD && _input.LA(-3) == OPEN_SQUARE}? chainedPathElement+ (OPEN_SQUARE PERIOD CLOSE_SQUARE)? # PathExpr
	| mcSelector (OPEN_SQUARE PERIOD CLOSE_SQUARE)? # McSelectorExpr
	| atom (chainedPathElement+ (OPEN_SQUARE PERIOD CLOSE_SQUARE)?)? # AtomExpr
	;

atom:
	OPEN_PAREN expr CLOSE_PAREN # ParenExpr
	| IS_TYPE type=IDENTIFIER OPEN_PAREN value=expr CLOSE_PAREN # IsTypeExpr
	| TO_TYPE type=IDENTIFIER OPEN_PAREN value=expr CLOSE_PAREN # ToTypeExpr
	| SPECIFY_TYPE type=IDENTIFIER OPEN_PAREN value=expr CLOSE_PAREN # SpecifyTypeExpr
	| IDENTIFIER OPEN_PAREN (expr (COMMA expr)*)? CLOSE_PAREN # InvokeExpr
	| IDENTIFIER # ReferenceExpr
	| (START_COMMAND_EXPR commandPiece* END_PARTIAL_COMMAND_EXPR)* START_COMMAND_EXPR commandPiece* END_COMMAND # CommandExpr
	| exprCompound # CompoundExpr
	| OPEN_SQUARE (type=IDENTIFIER SEMICOLON)? (expr (COMMA expr)* COMMA?)? CLOSE_SQUARE # ListExpr
	| literal # LiteralExpr
	;

selector:
	IDENTIFIER pathFilter? chainedPathElement* # VariableSelector
	| mcSelector # McSelectorAlt
	;
mcSelector:
	START_BLOCK_SELECTOR x_type=RELATIVE_BLOCK_COORD? x=expr y_type=RELATIVE_BLOCK_COORD? y=expr z_type=RELATIVE_BLOCK_COORD? z=expr rootPathElement chainedPathElement* # BlockSelector
	| START_ENTITY_SELECTOR expr rootPathElement chainedPathElement* # EntitySelector
	| START_STORAGE_SELECTOR (mcIdentifier | OPEN_SQUARE expr CLOSE_SQUARE) rootPathElement chainedPathElement* # StorageSelector
	;

targetSelectorArg:
	OPEN_SQUARE expr CLOSE_SQUARE (NOT? EQUALS expr)? # RawTargetSelectorArg
	| {List.of("x", "y", "z", "dx", "dy", "dz", "limit", "sort", "predicate").contains(_input.LT(1).getText())}? IDENTIFIER EQUALS expr # SingleValueTargetSelectorArg
	| {List.of("tag", "team").contains(_input.LT(1).getText())}? IDENTIFIER NOT? EQUALS expr? # SingleValueTargetSelectorArg2
	| {List.of("gamemode", "name", "type", "nbt").contains(_input.LT(1).getText())}? IDENTIFIER NOT? EQUALS expr # SingleValueTargetSelectorArg3
	| {List.of("distance", "level", "x_rotation", "y_rotation").contains(_input.LT(1).getText())}? IDENTIFIER EQUALS (min=expr (PERIOD PERIOD max=expr?)? | PERIOD PERIOD max=expr) # RangeValueTargetSelectorArg
	| {_input.LT(1).getText().equals("scores")}? IDENTIFIER EQUALS OPEN_CURLY (scoreSelectorArg (COMMA scoreSelectorArg)* COMMA?)? CLOSE_CURLY # ScoresTargetSelectorArg
	| {_input.LT(1).getText().equals("advancements")}? IDENTIFIER EQUALS OPEN_CURLY (advancementSelectorArg (COMMA advancementSelectorArg)* COMMA?)? CLOSE_CURLY # AdvancementsTargetSelectorArg
	;

scoreSelectorArg: (IDENTIFIER | OPEN_SQUARE expr CLOSE_SQUARE) EQUALS (min=expr (PERIOD PERIOD max=expr?)? | PERIOD PERIOD max=expr);

advancementSelectorArg: (mcIdentifier | OPEN_SQUARE expr CLOSE_SQUARE) EQUALS (expr | OPEN_CURLY (advancementCriterionSelectorArg (COMMA advancementCriterionSelectorArg)* COMMA?)? CLOSE_CURLY);
advancementCriterionSelectorArg: (IDENTIFIER | OPEN_SQUARE expr CLOSE_SQUARE) EQUALS value=expr;

rootPathElement:
	pathFilter # RootFilterPathElement
	| compoundKeyPathElement # RootCompoundKeyPathElement
	| exprPathElement # RootExprPathElement
	| listEntriesPathElement # RootListEntriesPathElement
	;
chainedPathElement:
	PERIOD compoundKeyPathElement # ChainedCompoundKeyPathElement
	| exprPathElement # ChainedExprPathElement
	| listEntriesPathElement # ChainedListEntriesPathElement
	;
compoundKeyPathElement: IDENTIFIER pathFilter?;
exprPathElement: OPEN_SQUARE expr CLOSE_SQUARE pathFilter?;
listEntriesPathElement: OPEN_SQUARE CLOSE_SQUARE;

pathFilter: (exprCompound | START_SNBT snbtCompound END_SNBT | OPEN_CURLY expr CLOSE_CURLY);

exprCompound: OPEN_CURLY ((IDENTIFIER | literal | OPEN_SQUARE expr CLOSE_SQUARE) COLON expr (COMMA (IDENTIFIER | literal | OPEN_SQUARE expr CLOSE_SQUARE) COLON expr)*)? COMMA? CLOSE_CURLY;

literal:
	START_SNBT snbt END_SNBT # NBT
	| (START_STRING stringPiece* END_PARTIAL_STRING)* START_STRING stringPiece* END_STRING # String
	| FLOAT_LITERAL # Float
	| INTEGER_LITERAL # Integer
	| value=(FALSE | TRUE) # Boolean
	;

stringPiece:
	STRING_CHARS # CharsStringPiece
	| STRING_PAREN_MACRO expr CLOSE_PAREN # DirectMacroStringPiece
	| STRING_SQUARE_MACRO IDENTIFIER COLON expr CLOSE_SQUARE # ReferenceMacroStringPiece
	;

commandPiece:
	COMMAND_1_2_CHARS # Chars12CommandPiece
	| COMMAND_EXPR_3_CHARS # Chars3CommandPiece
	| COMMAND_PAREN_MACRO expr CLOSE_PAREN # DirectMacroCommandPiece
	| COMMAND_SQUARE_MACRO IDENTIFIER COLON expr CLOSE_SQUARE # ReferenceMacroCommandPiece
	;

snbt:
	SNBT_INT # IntSNBT
	| SNBT_FLOAT # FloatSNBT
	| SNBT_BOOL # BoolSNBT
	| snbtString # StringSNBT
	| SNBT_OPEN_LIST (snbt (SNBT_COMMA snbt)* SNBT_COMMA?)? SNBT_CLOSE_LIST # ListSNBT
	| snbtCompound # CompoundSNBT
	;

snbtString:
	SNBT_UNQUOTED_STRING_LITERAL # UnquotedStringSNBT
	| SNBT_QUOTED_STRING_PARTIAL* SNBT_QUOTED_STRING_LITERAL # QuotedStringSNBT
	;

snbtCompound: SNBT_OPEN_COMPOUND (snbtString SNBT_COLON snbt (SNBT_COMMA snbtString SNBT_COLON snbt)* SNBT_COMMA?)? SNBT_CLOSE_COMPOUND;

mcIdentifier: (namespace=IDENTIFIER COLON)? IDENTIFIER (DIVIDE IDENTIFIER)*;
