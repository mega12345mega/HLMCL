lexer grammar HLMCLLexer;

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

// Selectors

START_BLOCK_SELECTOR: '@block';
RELATIVE_BLOCK_COORD: '~' | '^';

START_ENTITY_SELECTOR: '@entity';
// ENTITY_SELECTOR: '@' ~[ \t\n\r]+; // TODO entity selectors can have spaces!

START_STORAGE_SELECTOR: '@storage';

// Literals

FALSE: 'false';
TRUE: 'true';
INTEGER_LITERAL: [+-]? [0-9]+ [BbSsIiLl]?;
FLOAT_LITERAL: [+-]? [0-9]+ ([FfDd] | '.' [0-9]+ [FfDd]?);
STRING_PARTIAL:
	'"' (~["\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	;
STRING_LITERAL:
	'"' (~["\\\n\r] | '\\' ~[\n\r])* '"'
	| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\''
	;
START_SNBT: '`' -> pushMode(SNBT);

// Other

IDENTIFIER: [a-zA-Z_] [a-zA-Z_0-9]*;
COMMAND_STMT: '|' ~[|\n\r] (~[\n\r])*;
COMMAND_EXPR: ('||' ~'|' .*? '||') | ('|||' ('\\'. | ~[|\\])* '|||');

// MODE: SNBT

mode SNBT;

END_SNBT: '`' -> popMode;

SNBT_WHITESPACE: [ \t\n\r] -> skip;

SNBT_INT: ('+' | '-')? ('0' | [1-9] [0-9]*) [BbSsLl]?;

SNBT_FLOAT:
	('+' | '-')? ([0-9]+ '.' | [0-9]* '.' [0-9]+) ([Ee] ('+' | '-')? [0-9]+)?
	| ('+' | '-')? ([0-9]+ '.'? | [0-9]* '.' [0-9]+) ([Ee] ('+' | '-')? [0-9]+)? [FfDd]
	;

SNBT_BOOL: ([Tt][Rr][Uu][Ee] | [Ff][Aa][Ll][Ss][Ee]);

SNBT_UNQUOTED_STRING_LITERAL: [0-9A-Za-z_\-.+]+;
SNBT_QUOTED_STRING_PARTIAL:
	'"' (~["\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\\'? {_input.LA(1) == '\n' || _input.LA(1) == '\r'}?
	;
SNBT_QUOTED_STRING_LITERAL:
	'"' (~["\\\n\r] | '\\' ~[\n\r])* '"'
	| '\'' (~['\\\n\r] | '\\' ~[\n\r])* '\''
	;

SNBT_OPEN_LIST: '[' ([BIL] ';')?;
SNBT_CLOSE_LIST: ']';

SNBT_OPEN_COMPOUND: '{';
SNBT_CLOSE_COMPOUND: '}';

SNBT_COMMA: ',';
SNBT_COLON: ':';
