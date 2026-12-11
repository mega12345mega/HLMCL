import DefaultTheme from 'vitepress/theme'
import './index.css'

import Token from './components/Token.vue'
import Grammar from './components/Grammar.vue'
import Type from './components/Type.vue'

export default {
	extends: DefaultTheme,
	enhanceApp({ app }) {
		app.component('Token', Token);
		app.component('Grammar', Grammar);
		app.component('Type', Type);
	}
}
