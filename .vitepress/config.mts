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
      { text: 'Tutorials', link: '/tutorials', activeMatch: '/tutorials/' },
      { text: 'Reference', link: '/reference', activeMatch: '/reference/' },
      { text: 'Technical Details', link: '/technical', activeMatch: '/technical/' }
    ],

    sidebar: {
      '/tutorials': [
        {
          text: 'Tutorials',
          items: []
        },
        { text: 'Reference', link: '/reference' },
        { text: 'Technical Details', link: '/technical' }
      ],
      '/reference': [
        {
          text: 'Reference',
          items: []
        },
        { text: 'Tutorials', link: '/tutorials' },
        { text: 'Technical Details', link: '/technical' }
      ],
      '/technical': [
        {
          text: 'Technical Details',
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
