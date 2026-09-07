parser grammar HLMCLParser;

options {
	tokenVocab = HLMCLLexer;
}

root: code EOF;

block: OPEN_CURLY code CLOSE_CURLY;

code: stmt*;

stmt:
	block # BlockStmt
	| type=IDENTIFIER name=IDENTIFIER (COLON EQUALS value=expr)? SEMICOLON # DeclarationStmt
	| expr SEMICOLON # ExprStmt
	;

expr:
	op=(ADD | SUBTRACT | NOT) value=expr # UnaryExpr
	| left=expr op=(MULTIPLY | DIVIDE) right=expr # MultiplyExpr
	| left=expr op=(ADD | SUBTRACT) right=expr # AddExpr
	| left=expr (((NOT | LESS_THAN | GREATER_THAN)? EQUALS) | LESS_THAN | GREATER_THAN) right=expr # ComparisonExpr
	| left=expr AND right=expr # AndExpr
	| left=expr OR right=expr # OrExpr
	| atom # AtomExpr
	;

atom:
	OPEN_PAREN expr CLOSE_PAREN # ParenAtom
	| name=IDENTIFIER COLON EQUALS value=expr # AssignmentAtom
	| IDENTIFIER # ReferenceAtom
	| literal # LiteralAtom
	;

literal:
	value=NBT_LITERAL # NBT
	| value=STRING_LITERAL # String
	| integer=NUMBER_LITERAL PERIOD decimal=NUMBER_LITERAL # Float
	| value=NUMBER_LITERAL # Integer
	| value=(FALSE | TRUE) # Boolean
	;
