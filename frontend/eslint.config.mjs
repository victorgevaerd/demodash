import js from '@eslint/js'
import { defineConfig, globalIgnores } from 'eslint/config'
import nextConfig from 'eslint-config-next'
import prettier from 'eslint-config-prettier'
import jest from 'eslint-plugin-jest'
import simpleImportSort from 'eslint-plugin-simple-import-sort'
import globals from 'globals'
import ts from 'typescript-eslint'

const eslintConfig = defineConfig([
  // Configuração base para JavaScript
  js.configs.recommended,

  // Ordenação de imports com `simple-import-sort`
  {
    plugins: {
      'simple-import-sort': simpleImportSort,
    },
    rules: {
      'simple-import-sort/imports': 'error',
      'simple-import-sort/exports': 'error',
    },
  },

  // Configuração para Next.js
  nextConfig,

  // Configurações do TypeScript
  ...ts.configs.strictTypeChecked,
  ...ts.configs.stylisticTypeChecked,
  {
    files: ['**/*.ts', '**/*.tsx', '**/*.mts', '**/*.cts'],
    languageOptions: {
      parserOptions: {
        project: ['./tsconfig.json'],
        sourceType: 'module',
      },
    },
    rules: {
      '@typescript-eslint/consistent-type-imports': 'error',
      '@typescript-eslint/consistent-type-definitions': ['error', 'type'],
      'no-unused-vars': 'off',
      '@typescript-eslint/no-unused-vars': [
        'warn',
        {
          vars: 'all',
          varsIgnorePattern: '^_',
          args: 'after-used',
          argsIgnorePattern: '^_',
        },
      ],
    },
  },
  // Desabilita regras que exigem "tipos" para arquivos de config JavaScript
  {
    files: ['**/*.js', '**/*.jsx', '**/*.mjs', '**/*.cjs'],
    ...ts.configs.disableTypeChecked,
    languageOptions: {
      globals: {
        ...globals.node,
      },
    },
  },

  // Configuração para Jest
  {
    files: [
      '**/__tests__/**/*.{ts,tsx,js,jsx}',
      '**/*.test.{ts,tsx,js,jsx}',
      '**/*.spec.{ts,tsx,js,jsx}',
      'jest.config.{ts,tsx,js,jsx}',
      'jest.setup.{ts,tsx,js,jsx}',
    ],
    plugins: {
      jest,
    },
    extends: [jest.configs['flat/recommended']],
  },

  // Ignora arquivos gerados
  globalIgnores(['.next/**', 'out/**', 'build/**', 'next-env.d.ts', 'node_modules/', 'dist/']),

  // Prettier deve ser a última configuração para evitar conflitos
  prettier,
])

export default eslintConfig
