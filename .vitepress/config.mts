import { defineConfig } from 'vitepress'
import { slugify as defaultSlugify } from '@mdit-vue/shared'

import hlmcl from './lang/hlmcl.tmLanguage.json' with { type: 'json' }
import hlmclLightTheme from './lang/hlmcl-light.theme.json' with { type: 'json' }
import hlmclMcDarkTheme from './lang/hlmcl-mc-dark.theme.json' with { type: 'json' }
import hlmclMatteDarkTheme from './lang/hlmcl-matte-dark.theme.json' with { type: 'json' }

const portable = 'PORTABLE' in process.env;

const collapsed = portable ? undefined : true;
const notCollapsed = portable ? undefined : false;

export default defineConfig({
	title: "HLMCL Documentation",
	description: "Documentation for HLMCL (High Level Minecraft Language)",
	
	base: portable ? './' : '/hlmcl/',
	outDir: portable ? '.vitepress/dist-portable' : undefined,
	
	appearance: portable ? false : undefined,
	
	markdown: {
		languages: [
			{
				aliases: [ 'hlmcl' ],
				...hlmcl
			}
		],
		theme: {
			light: hlmclLightTheme,
			dark: hlmclMatteDarkTheme
		},
		anchor: {
			slugify: (str: string) => {
				if (str.includes("_")) {
					if (/^[a-zA-Z_0-9]+$/.test(str))
						return str;
					else
						throw new Error("Invalid anchor: " + str);
				}
				return defaultSlugify(str);
			}
		}
	},
	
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
					link: 'index',
					items: [
						{ text: 'Getting Started', link: 'getting_started' },
						{ text: 'Hello World', link: 'hello_world' },
						{ text: 'Making Changes Easily', link: 'making_changes_easily' },
						{ text: 'Adding A Description', link: 'adding_description' },
						{ text: 'Reference Note', link: 'reference_note' },
						{ text: 'Local Variables', link: 'local_variables' },
						{ text: 'Intro To Macros', link: 'intro_to_macros' },
						{ text: 'Functions', link: 'functions' },
						{ text: 'Calculator', link: 'calculator' },
						{ text: 'Lists And Compounds', link: 'lists_and_compounds' },
						{ text: 'If Statements', link: 'ifs' },
						{ text: 'Loops', link: 'loops' },
						{ text: 'Global Variables', link: 'global_variables' },
						{ text: 'Selectors', link: 'selectors' },
						{ text: 'Bank', link: 'bank' },
						{ text: 'Conclusion', link: 'conclusion' },
					]
				},
				{ text: 'Reference', link: '/reference' },
				{ text: 'Technical Details', link: '/technical' }
			],
			'/reference': [
				{
					text: 'Reference',
					base: '/reference/',
					link: 'index',
					items: [
						{ text: 'Command Line Interface', link: 'cli' },
						{ text: 'Built-In Commands', link: 'built_in_commands' },
						{ text: 'Types', link: 'types' },
						{ text: 'Operator Precedence', link: 'operator_precedence' },
						{
							text: 'Tokens',
							collapsed: notCollapsed,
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
							collapsed: notCollapsed,
							base: '/reference/grammar/',
							items: [
								{ text: 'Minecraft Identifiers', link: 'mc_identifier' },
								{
									text: 'Paths',
									collapsed: collapsed,
									base: '/reference/grammar/path/',
									items: [
										{ text: 'Paths', link: 'index' },
										{ text: 'Elements', link: 'element' },
										{ text: 'Filters', link: 'filter' },
									]
								},
								{
									text: 'Target Selector Arguments',
									collapsed: collapsed,
									base: '/reference/grammar/target_selector_arg/',
									link: 'index',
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
									collapsed: collapsed,
									base: '/reference/grammar/selector/',
									link: 'index',
									items: [
										{ text: 'Variables', link: 'variable' },
										{ text: 'Blocks', link: 'block' },
										{ text: 'Entities', link: 'entity' },
										{ text: 'Storage', link: 'storage' },
									]
								},
								{
									text: 'Expressions',
									collapsed: collapsed,
									base: '/reference/grammar/expr/',
									link: 'index',
									items: [
										{
											text: 'Atoms',
											collapsed: notCollapsed,
											base: '/reference/grammar/expr/atom/',
											link: 'index',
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
										{ text: 'Numeric Math', link: 'num_math' },
										{ text: 'Boolean Math', link: 'bool_math' },
										{ text: 'Comparisons', link: 'compare' },
										{ text: 'String Concatenations', link: 'string_concat' },
										{ text: 'Collection Modifications', link: 'collection_mod' },
										{ text: 'Inline Ifs (Ternary)', link: 'inline_if' },
									]
								},
								{
									text: 'Statements',
									collapsed: collapsed,
									base: '/reference/grammar/stmt/',
									link: 'index',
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
									collapsed: collapsed,
									base: '/reference/grammar/global/',
									link: 'index',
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
					link: 'index',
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
