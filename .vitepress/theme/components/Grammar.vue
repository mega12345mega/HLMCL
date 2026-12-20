<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const displayNames = {
	"mc_identifier": "Minecraft Identifier",
	"path": "Path",
	"path/element": "Path Element",
	"path/filter": "Path Filter",
	"target_selector_arg": "Target Selector Argument",
	"selector": "Selector",
	"selector/entity": "Entity Selector",
	"expr": "Expression",
	"expr/atom": "Atom Expression",
	"expr/atom/literal": "Literal Expression",
	"expr/atom/compound": "Compound Expression",
	"expr/atom/command": "Command Expression",
	"expr/atom/reference": "Reference Expression",
	"expr/atom/is_type": "Type Check Expression",
	"expr/atom/to_type": "Type Conversion Expression",
	"expr/atom/specify_type": "Type Specification Expression",
	"expr/path": "Path Expression",
	"expr/target_selector": "Target Selector Expression",
	"expr/assignment": "Assignment Expression",
	"expr/increment_decrement": "Increment/Decrement Expression",
	"expr/sign": "Sign Expression",
	"expr/not": "Not Expression",
	"expr/num_math": "Numeric Math Expression",
	"expr/bool_math": "Boolean Math Expression",
	"expr/compare": "Comparison Expression",
	"expr/string_concat": "String Concatenation Expression",
	"expr/collection_mod": "Collection Modification Expression",
	"expr/inline_if": "Inline If Expression",
	"stmt": "Statement",
	"stmt/command": "Command Statement",
	"stmt/declaration": "Declaration Statement",
	"stmt/if": "If Statement",
	"stmt/while": "While Statement",
	"stmt/for": "For Statement",
	"stmt/redo": "Redo Statement",
	"stmt/next": "Next Statement",
	"stmt/done": "Done Statement",
	"stmt/return": "Return Statement",
	"stmt/exit": "Exit Statement",
	"stmt/block": "Block Statement",
	"global": "Global",
	"global/variable": "Global Variable",
};

const folderNames = [
	"path",
	"target_selector_arg",
	"selector",
	"expr",
	"expr/atom",
	"stmt",
	"global",
];

const props = defineProps(['name', 'desc']);
const href = computed(() => withBase("/reference/grammar/" + props.name + (folderNames.includes(props.name) ? "/index.html" : ".html")));
</script>

<template>
	<a :href="href" title="Grammar">
		<kbd>
			<strong>
				{{ displayNames[name] ?? name }}
				<em v-if="desc !== undefined">
					{{ " " + desc }}
				</em>
			</strong>
		</kbd>
	</a>
</template>
