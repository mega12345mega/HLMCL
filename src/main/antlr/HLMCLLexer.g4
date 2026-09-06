lexer grammar HLMCLLexer;

WHITESPACE: [ \t\n\r] -> skip;

// Symbols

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

COMMA: ',';

PERIOD: '.';

OPEN_PAREN: '(';
CLOSE_PAREN: ')';

OPEN_SQUARE: '[';
CLOSE_SQUARE: ']';

OPEN_CURLY: '{';
CLOSE_CURLY: '}';

SEMICOLON: ';';

// Primitive Types

BOOL: 'bool';
BYTE: 'byte';
SHORT: 'short';
INT: 'int';
LONG: 'long';
FLOAT: 'float';
DOUBLE: 'double';
STRING: 'string';
LIST: 'list';
BLIST: 'blist';
ILIST: 'ilist';
LLIST: 'llist';
COMPOUND: 'compound';

// Literals

FALSE: 'false';
TRUE: 'true';
NUMBER_LITERAL: [0-9]+;
STRING_LITERAL: '"' ('\\'. | ~["\\])* '"';
NBT_LITERAL: '#' ('\\'. | ~[#\\])* '#';

// Other

IDENTIFIER: [a-zA-Z_] [a-zA-Z_0-9]*;
