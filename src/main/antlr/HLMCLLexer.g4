lexer grammar HLMCLLexer;

WHITESPACE: [ \t\n\r] -> skip;

// Keywords

ENTRYPOINT: 'entrypoint';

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
NUMBER_LITERAL: [0-9]+;
STRING_LITERAL: '"' ('\\'. | ~["\\])* '"';
NBT_LITERAL: '#' ('\\'. | ~[#\\])* '#';

// Other

IDENTIFIER: [a-zA-Z_] [a-zA-Z_0-9]*;
COMMAND_STMT: '|' ~[|\n\r] (~[\n\r])*;
COMMAND_EXPR: ('||' ~'|' .*? '||') | ('|||' ('\\'. | ~[|\\])* '|||');
