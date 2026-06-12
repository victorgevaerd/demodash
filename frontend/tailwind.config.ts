import forms from '@tailwindcss/forms'
import type { Config } from 'tailwindcss'

const config: Config = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        'brand-primary': '#A63F65',
        'brand-secondary': '#6B72A6',
        'brand-dark-blue': '#263240',
        'brand-red': '#BF3F3F',
        'brand-light-gray': '#F2F2F2',

        background: '#263240',
        surface: '#2E3D4D',
        'text-primary': '#F2F2F2',
        'text-secondary': '#B0B8C0',

        primary: '#3FA697',
        secondary: '#6B72A6',
        success: '#4CAF50',
        error: '#BF3F3F',
        'action-primary': '#3FA697',
        inactive: '#FACC15',
        'inactive-bg': 'rgba(234, 179, 8, 0.15)',
      },
      animation: {
        'star-shine': 'star-shine 2s linear infinite alternate',
        'accordion-down': 'accordion-down 0.2s ease-out',
        'accordion-up': 'accordion-up 0.2s ease-out',
      },
      keyframes: {
        'star-shine': {
          '0%': { opacity: '0.3' },
          '100%': { opacity: '1' },
        },
        'accordion-down': {
          from: { height: '0' },
          to: { height: 'var(--radix-accordion-content-height)' },
        },
        'accordion-up': {
          from: { height: 'var(--radix-accordion-content-height)' },
          to: { height: '0' },
        },
      },
    },
  },
  plugins: [forms],
}
export default config
