import { defineConfig } from 'vitepress'

// https://vitepress.dev/reference/site-config
export default defineConfig({
  title: "HLMCL Documentation",
  description: "Documentation for HLMCL (High Level Minecraft Language)",
  themeConfig: {
    // https://vitepress.dev/reference/default-theme-config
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

    search: {
      provider: 'local'
    }
  }
})
