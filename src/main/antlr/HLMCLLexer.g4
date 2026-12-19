lexer grammar HLMCLLexer;

@members {
	// Is first non-whitespace character on the line and not followed by a whitespace character or end of line
	boolean isCommandStmt() {
		int c = _input.LA(1);
		if (c == -1 || Character.isWhitespace(c))
			return false;
		
		for (int i = -2; ; i--) {
			c = _input.LA(i);
			if (c == '\n' || c == '\r' || c == -1)
				return true;
			if (!Character.isWhitespace(c))
				return false;
		}
	}
}

tokens {
	// MODE: STRING
	START_STRING,
	STRING_CHARS,
	STRING_PAREN_MACRO,
	STRING_SQUARE_MACRO,
	END_PARTIAL_STRING,
	END_STRING,
	
	// MODE: COMMAND
	START_COMMAND_EXPR,
	COMMAND_1_2_CHARS,
	COMMAND_PAREN_MACRO,
	COMMAND_SQUARE_MACRO,
	END_PARTIAL_COMMAND_EXPR,
	END_COMMAND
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
DIVIDE: '/' {!isCommandStmt()}?;

NOT: '!';
AND: '&';
OR: '|';

EQUALS: '=';
LESS_THAN: '<';
GREATER_THAN: '>';

OPEN_PAREN: '(' -> pushMode(DEFAULT_MODE);
CLOSE_PAREN: ')' -> popMode;

OPEN_SQUARE: '[' -> pushMode(DEFAULT_MODE);
CLOSE_SQUARE: ']' -> popMode;

OPEN_CURLY: '{';
CLOSE_CURLY: '}';

COMMA: ',';
PERIOD: '.';
QUESTION: '?';
COLON: ':';
SEMICOLON: ';';

// Selectors

START_BLOCK_SELECTOR: '@block';
RELATIVE_BLOCK_COORD: '~' | '^';

START_ENTITY_SELECTOR: '@entity';
TARGET_SELECTOR_VARIABLE: '@' [aenprs];

START_STORAGE_SELECTOR: '@storage';

// Literals

FALSE: 'false';
TRUE: 'true';
INTEGER_LITERAL: [+-]? [0-9] [0-9_]* [BbSsIiLl]?;
FLOAT_LITERAL: [+-]? [0-9] [0-9_]* ([FfDd] | '.' [0-9_]* [FfDd]?);
START_STRING_DQ: '"' -> type(START_STRING), pushMode(STRING_DQ);
START_STRING_SQ: '\'' -> type(START_STRING), pushMode(STRING_SQ);
START_SNBT: '`' -> pushMode(SNBT);

// Other

IDENTIFIER: [a-zA-Z_] [a-zA-Z_0-9]*;
START_COMMAND_STMT: SINGLE_SLASH {isCommandStmt()}? -> pushMode(COMMAND_STMT);
START_COMMAND_EXPR_2: DOUBLE_SLASH '?'? -> type(START_COMMAND_EXPR), pushMode(COMMAND_EXPR_2);
START_COMMAND_EXPR_3: '///' '?'? -> type(START_COMMAND_EXPR), pushMode(COMMAND_EXPR_3);

// MODE: STRING

mode STRING_DQ;
STRING_DQ_CHARS: (~[\\"$%\n\r] | STRING_ESCAPE)+ -> type(STRING_CHARS);
STRING_DQ_PAREN_MACRO: PAREN_MACRO -> type(STRING_PAREN_MACRO), pushMode(DEFAULT_MODE);
STRING_DQ_SQUARE_MACRO: SQUARE_MACRO -> type(STRING_SQUARE_MACRO), pushMode(DEFAULT_MODE);
END_PARTIAL_STRING_DQ: END_PARTIAL_STRING -> type(END_PARTIAL_STRING), popMode;
END_STRING_DQ: '"' -> type(END_STRING), popMode;

mode STRING_SQ;
STRING_SQ_CHARS: (~[\\'$%\n\r] | STRING_ESCAPE)+ -> type(STRING_CHARS);
STRING_SQ_PAREN_MACRO: PAREN_MACRO -> type(STRING_PAREN_MACRO), pushMode(DEFAULT_MODE);
STRING_SQ_SQUARE_MACRO: SQUARE_MACRO -> type(STRING_SQUARE_MACRO), pushMode(DEFAULT_MODE);
END_PARTIAL_STRING_SQ: END_PARTIAL_STRING -> type(END_PARTIAL_STRING), popMode;
END_STRING_SQ: '\'' -> type(END_STRING), popMode;

fragment STRING_ESCAPE: '\\' ~[\n\r] | NOT_MACRO;
fragment END_PARTIAL_STRING: '\\'? [\n\r];

// MODE: COMMAND

mode COMMAND_STMT;
COMMAND_STMT_CHARS: (~[$%\n\r] | NOT_MACRO)+ -> type(COMMAND_1_2_CHARS);
COMMAND_STMT_PAREN_MACRO: PAREN_MACRO -> type(COMMAND_PAREN_MACRO), pushMode(DEFAULT_MODE);
COMMAND_STMT_SQUARE_MACRO: SQUARE_MACRO -> type(COMMAND_SQUARE_MACRO), pushMode(DEFAULT_MODE);
END_COMMAND_STMT: [\n\r] -> type(END_COMMAND), popMode;

mode COMMAND_EXPR_2;
COMMAND_EXPR_2_CHARS: (~[/$%\n\r] | SINGLE_SLASH | NOT_MACRO)+ -> type(COMMAND_1_2_CHARS);
COMMAND_EXPR_2_PAREN_MACRO: PAREN_MACRO -> type(COMMAND_PAREN_MACRO), pushMode(DEFAULT_MODE);
COMMAND_EXPR_2_SQUARE_MACRO: SQUARE_MACRO -> type(COMMAND_SQUARE_MACRO), pushMode(DEFAULT_MODE);
END_PARTIAL_COMMAND_EXPR_2: [\n\r] -> type(END_PARTIAL_COMMAND_EXPR), popMode;
END_COMMAND_EXPR_2: '//' -> type(END_COMMAND), popMode;

mode COMMAND_EXPR_3;
COMMAND_EXPR_3_CHARS: (~[\\/$%\n\r] | '\\' ~[\n\r] | SINGLE_SLASH | DOUBLE_SLASH | NOT_MACRO)+;
COMMAND_EXPR_3_PAREN_MACRO: PAREN_MACRO -> type(COMMAND_PAREN_MACRO), pushMode(DEFAULT_MODE);
COMMAND_EXPR_3_SQUARE_MACRO: SQUARE_MACRO -> type(COMMAND_SQUARE_MACRO), pushMode(DEFAULT_MODE);
END_PARTIAL_COMMAND_EXPR_3: '\\'? [\n\r] -> type(END_PARTIAL_COMMAND_EXPR), popMode;
END_COMMAND_EXPR_3: '///' -> type(END_COMMAND), popMode;

fragment SINGLE_SLASH: '/' {_input.LA(1) != '/'}?;
fragment DOUBLE_SLASH: '//' {_input.LA(1) != '/'}?;

// MODE: STRING & COMMAND

fragment NOT_MACRO: [$%] {"([!*\"'".indexOf(_input.LA(1)) == -1}? | [$%] {"!*\"'".indexOf(_input.LA(1)) != -1 && "([".indexOf(_input.LA(2)) == -1}?;
fragment PAREN_MACRO: [$%] [!*"']? '(';
fragment SQUARE_MACRO: [$%] [!*"']? '[';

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
