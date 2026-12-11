<script setup>
import { withBase } from 'vitepress'

const props = defineProps(['name']);
const href = withBase("/reference/types.html");
</script>

<template>
	<a :href="href" title="Type">
		<code>
			{{ name }}
		</code>
	</a>
</template>
