<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const displayNames = {};

const props = defineProps(['name', 'desc']);
const href = computed(() => withBase("/reference/grammar/" + props.name));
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
