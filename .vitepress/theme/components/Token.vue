<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const displayNames = {
	whitespace: "Whitespace",
	line_comment: "Line Comment",
	block_comment: "Block Comment",
	increment: "++",
	decrement: "--",
	add: "+",
	subtract: "-",
	multiply: "*",
	divide: "/",
	not: "!",
	and: "&",
	or: "|",
	equals: "=",
	less_than: "<",
	greater_than: ">",
	open_paren: "(",
	close_paren: ")",
	open_square: "[",
	close_square: "]",
	open_curly: "{",
	close_curly: "}",
	comma: ",",
	period: ".",
	question: "?",
	colon: ":",
	semicolon: ";",
	relative_block_coord: "~ | ^",
	integer_literal: "Integer Literal",
	float_literal: "Float Literal",
	string_literal: "String Literal",
	snbt_literal: "SNBT Literal",
	identifier: "Identifier",
	command_statement: "Command Statement",
	double_slash_command_expression: "Double Slash Command Expression",
	triple_slash_command_expression: "Triple Slash Command Expression",
};

const props = defineProps(['name', 'desc']);
const href = computed(() => withBase("/reference/tokens/index.html#" + props.name));
</script>

<template>
	<a :href="href" title="Token">
		<kbd>
			{{ displayNames[name] ?? name }}
			<em v-if="desc !== undefined">
				{{ " " + desc }}
			</em>
		</kbd>
	</a>
</template>
