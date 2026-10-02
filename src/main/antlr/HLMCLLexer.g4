lexer grammar HLMCLLexer;

@members {
	int snbtDepth = 0;
}

WHITESPACE: [ \t\n\r] -> skip;
COMMENT_LINE: '#' {_input.LA(1) != '#'}? (~[\n\r])* -> skip;
COMMENT_BLOCK: '##' .*? '##' -> skip;

// Keywords

IMMORTAL: 'immortal';
PROGRAM: 'program';
RUNTIME: 'runtime';

ENTRYPOINT: 'entrypoint';

TAGGED: 'tagged';

IF: 'if';
ELSE: 'else';
WHILE: 'while';
FOR: 'for';

EXIT: 'exit';
RETURN: 'return';
DONE: 'done';
NEXT: 'next';
REDO: 'redo';

// Type Handling

IS_TYPE: 'is:';
TO_TYPE: 'to:';
SPECIFY_TYPE: 'type:';

// Symbols

INCREMENT: '++';
DECREMENT: '--';

ADD: '+';
SUBTRACT: '-';
MULTIPLY: '*';
DIVIDE: '/';

NOT: '!';
AND: '&';
OR: '|';

EQUALS: '=';
LESS_THAN: '<';
GREATER_THAN: '>';

OPEN_PAREN: '(';
CLOSE_PAREN: ')';

OPEN_SQUARE: '[';
CLOSE_SQUARE: ']';

OPEN_CURLY: '{';
CLOSE_CURLY: '}';

COMMA: ',';
PERIOD: '.';
COLON: ':';
SEMICOLON: ';';

// Literals

FALSE: 'false';
TRUE: 'true';
INTEGER_LITERAL: [+-]? [0-9]+ [BbSsIiLl]?;
FLOAT_LITERAL: [+-]? [0-9]+ ([FfDd] | '.' [0-9]+ [FfDd]?);
STRING_PARTIAL: '"' (~["\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?;
STRING_LITERAL: '"' (~["\\\n\r] | '\\' ~[\n\r])* '"';
NBT_LITERAL: '~' -> pushMode(SNBT);

// Other

IDENTIFIER: [a-zA-Z_] [a-zA-Z_0-9]*;
COMMAND_STMT: '|' ~[|\n\r] (~[\n\r])*;
COMMAND_EXPR: ('||' ~'|' .*? '||') | ('|||' ('\\'. | ~[|\\])* '|||');

// MODE: SNBT

mode SNBT;

SNBT_WHITESPACE: [ \t\n\r] -> skip;

SNBT_INT: ('+' | '-')? ('0' | [1-9] [0-9]*) [BbSsLl]? {if (snbtDepth == 0) popMode();};

SNBT_FLOAT:
	(
		('+' | '-')? ([0-9]+ '.' | [0-9]* '.' [0-9]+) ([Ee] ('+' | '-')? [0-9]+)?
		| ('+' | '-')? ([0-9]+ '.'? | [0-9]* '.' [0-9]+) ([Ee] ('+' | '-')? [0-9]+)? [FfDd]
	)
	{if (snbtDepth == 0) popMode();}
	;

SNBT_BOOL: ([Tt][Rr][Uu][Ee] | [Ff][Aa][Ll][Ss][Ee]) {if (snbtDepth == 0) popMode();};

SNBT_UNQUOTED_STRING_LITERAL: [0-9A-Za-z_\-.+]+ {if (snbtDepth == 0) popMode();};
SNBT_QUOTED_STRING_PARTIAL:
	'"' (~["\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	;
SNBT_QUOTED_STRING_LITERAL:
	(
		'"' (~["\\\n\r] | '\\' ~[\n\r])* '"'
		| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\''
	)
	{if (snbtDepth == 0) popMode();}
	;

SNBT_OPEN_LIST: '[' ([BIL] ';')? {snbtDepth++;};
SNBT_CLOSE_LIST: {snbtDepth > 0}? ']' {snbtDepth--; if (snbtDepth == 0) popMode();};

SNBT_OPEN_COMPOUND: '{' {snbtDepth++;};
SNBT_CLOSE_COMPOUND: {snbtDepth > 0}? '}' {snbtDepth--; if (snbtDepth == 0) popMode();};

SNBT_COMMA: ',';
SNBT_COLON: ':';
