<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const displayNames = {
	"mc_identifier": "Minecraft Identifier",
	"expr": "Expression",
	"expr/atom/literal": "Literal Expression",
	"expr/atom/specify_type": "Type Specification Expression",
	"expr/atom/to_type": "Type Conversion Expression",
	"expr/atom/is_type": "Type Check Expression",
	"stmt": "Statement",
	"global": "Global",
	"global/variable": "Global Variable"
};

const props = defineProps(['name', 'desc']);
const href = computed(() => withBase("/reference/grammar/" + props.name + ".html"));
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
