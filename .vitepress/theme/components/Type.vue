<script setup>
import { computed } from 'vue'
import { withBase } from 'vitepress'

const props = defineProps(['name']);
const href = computed(() => withBase("/reference/types.html#" + props.name.replaceAll(" ", "%20")));
</script>

<template>
	<a :href="href" title="Type">
		<code>
			{{ name }}
		</code>
	</a>
</template>
