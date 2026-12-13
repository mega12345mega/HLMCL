<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const displayNames = {
	"mc_identifier": "Minecraft Identifier",
	"path": "Path",
	"path/element": "Path Element",
	"path/filter": "Path Filter",
	"selector": "Selector",
	"expr": "Expression",
	"expr/path": "Path Expression",
	"expr/atom": "Atom Expression",
	"expr/atom/literal": "Literal Expression",
	"expr/atom/compound": "Compound Expression",
	"expr/atom/is_type": "Type Check Expression",
	"expr/atom/to_type": "Type Conversion Expression",
	"expr/atom/specify_type": "Type Specification Expression",
	"stmt": "Statement",
	"global": "Global",
	"global/variable": "Global Variable",
};

const folderNames = [
	"path",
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
