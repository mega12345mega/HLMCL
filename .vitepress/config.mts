import { defineConfig } from 'vitepress'

const portable = 'PORTABLE' in process.env;

export default defineConfig({
	title: "HLMCL Documentation",
	description: "Documentation for HLMCL (High Level Minecraft Language)",
	
	base: portable ? './' : '/hlmcl/',
	outDir: portable ? '.vitepress/dist-portable' : undefined,
	
	themeConfig: {
		nav: [
			{ text: 'Home', link: '/' },
			{ text: 'Tutorials', link: '/tutorials/index', activeMatch: '/tutorials/' },
			{ text: 'Reference', link: '/reference/index', activeMatch: '/reference/' },
			{ text: 'Technical Details', link: '/technical/index', activeMatch: '/technical/' }
		],
		
		sidebar: {
			'/tutorials': [
				{
					text: 'Tutorials',
					base: '/tutorials/',
					items: [
						{ text: 'Getting Started', link: 'getting-started' }
					]
				},
				{ text: 'Reference', link: '/reference' },
				{ text: 'Technical Details', link: '/technical' }
			],
			'/reference': [
				{
					text: 'Reference',
					base: '/reference/',
					items: [
						{ text: 'Types', link: 'types' },
						{ text: 'Operator Precedence', link: 'operator_precedence' },
						{
							text: 'Tokens',
							base: '/reference/tokens/',
							items: [
								{ text: 'Tokens', link: 'index' },
								{ text: 'Escape Sequences', link: 'escape_sequences' },
								{ text: 'Multiline Strings', link: 'multiline_strings' },
								{ text: 'Multiline Commands', link: 'multiline_commands' },
								{ text: 'Macros', link: 'macros' },
							]
						},
						{
							text: 'Grammar',
							base: '/reference/grammar/',
							items: [
								{ text: 'Minecraft Identifiers', link: 'mc_identifier' },
								{
									text: 'Paths',
									base: '/reference/grammar/path/',
									items: [
										{ text: 'Paths', link: 'index' },
										{ text: 'Elements', link: 'element' },
										{ text: 'Filters', link: 'filter' },
									]
								},
								{
									text: 'Target Selector Arguments',
									base: '/reference/grammar/target_selector_arg/',
									items: [
										{ text: 'Single Values', link: 'single_value' },
										{ text: 'Range Values', link: 'range_value' },
										{ text: 'Scores', link: 'scores' },
										{ text: 'Advancements', link: 'advancements' },
										{ text: 'Raw', link: 'raw' },
									]
								},
								{
									text: 'Selectors',
									base: '/reference/grammar/selector/',
									items: [
										{ text: 'Variables', link: 'variable' },
										{ text: 'Blocks', link: 'block' },
										{ text: 'Entities', link: 'entity' },
										{ text: 'Storage', link: 'storage' },
									]
								},
								{
									text: 'Expressions',
									base: '/reference/grammar/expr/',
									items: [
										{
											text: 'Atoms',
											base: '/reference/grammar/expr/atom/',
											items: [
												{ text: 'Literals', link: 'literal' },
												{ text: 'Lists', link: 'list' },
												{ text: 'Compounds', link: 'compound' },
												{ text: 'Commands (Expression)', link: 'command' },
												{ text: 'References', link: 'reference' },
												{ text: 'Invocations', link: 'invoke' },
												{ text: 'Type Checks', link: 'is_type' },
												{ text: 'Type Conversions', link: 'to_type' },
												{ text: 'Type Specifications', link: 'specify_type' },
												{ text: 'Parentheticals', link: 'paren' },
											]
										},
										{ text: 'Paths', link: 'path' },
										{ text: 'Target Selectors', link: 'target_selector' },
										{ text: 'Assignments', link: 'assignment' },
										{ text: 'Increment/Decrement', link: 'increment_decrement' },
										{ text: 'Signs', link: 'sign' },
										{ text: 'Nots', link: 'not' },
										{ text: 'Concatenations', link: 'concat' },
										{ text: 'Numeric Math', link: 'num_math' },
										{ text: 'Boolean Math', link: 'bool_math' },
										{ text: 'Comparisons', link: 'compare' },
										{ text: 'Inline Ifs (Ternary)', link: 'inline_if' },
									]
								},
								{
									text: 'Statements',
									base: '/reference/grammar/stmt/',
									items: [
										{ text: 'Empty', link: 'no_op' },
										{ text: 'Expressions', link: 'expr' },
										{ text: 'Commands (Statement)', link: 'command' },
										{ text: 'Declarations', link: 'declaration' },
										{ text: 'Ifs', link: 'if' },
										{ text: 'Whiles', link: 'while' },
										{ text: 'Fors', link: 'for' },
										{ text: 'Redos', link: 'redo' },
										{ text: 'Nexts (Continue)', link: 'next' },
										{ text: 'Dones (Break)', link: 'done' },
										{ text: 'Returns', link: 'return' },
										{ text: 'Exits', link: 'exit' },
										{ text: 'Blocks', link: 'block' },
									]
								},
								{
									text: 'Globals',
									base: '/reference/grammar/global/',
									items: [
										{ text: 'Variables', link: 'variable' },
										{ text: 'Functions', link: 'function' },
									]
								},
								{ text: 'Root', link: 'root' },
							]
						},
						{ text: 'Undefined Behavior', link: 'undefined_behavior' },
					]
				},
				{ text: 'Tutorials', link: '/tutorials' },
				{ text: 'Technical Details', link: '/technical' }
			],
			'/technical': [
				{
					text: 'Technical Details',
					base: '/technical/',
					items: []
				},
				{ text: 'Tutorials', link: '/tutorials' },
				{ text: 'Reference', link: '/reference' }
			]
		},
		
		socialLinks: [
			{ icon: 'github', link: 'https://github.com/mega12345mega/HLMCL' }
		],
		
		search: portable ? undefined : {
			provider: 'local'
		}
	}
})
