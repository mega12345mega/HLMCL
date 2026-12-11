import DefaultTheme from 'vitepress/theme'
import './index.css'

import Token from './components/Token.vue'
import Grammar from './components/Grammar.vue'

export default {
	extends: DefaultTheme,
	enhanceApp({ app }) {
		app.component('Token', Token);
		app.component('Grammar', Grammar);
	}
}
