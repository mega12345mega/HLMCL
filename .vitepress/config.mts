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
            {
              text: 'Syntax',
              base: '/reference/syntax/',
              items: [
                {
                  text: 'Globals',
                  base: '/reference/syntax/globals/',
                  items: [
                    { text: 'Variable', link: 'variable' },
                    { text: 'Function', link: 'function' }
                  ]
                }
              ]
            }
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
