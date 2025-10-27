import type { Config } from 'prettier'

const config: Config = {
  semi: false,
  singleQuote: true,
  trailingComma: 'es5',
  printWidth: 100,
  tabWidth: 2,
  useTabs: false,
  bracketSpacing: true,
  arrowParens: 'avoid',
  endOfLine: 'lf',
  plugins: ['prettier-plugin-tailwindcss'],
  ignorePatterns: ['node_modules', '.next', 'out', 'build', 'dist', '.cache', 'package-lock.json'],
  singleAttributePerLine: true,
  tailwindFunctions: ['clsx', 'cn'],
  overrides: [
    {
      files: '*.md',
      options: {
        proseWrap: 'always',
        printWidth: 80,
      },
    },
  ],
}

export default config
