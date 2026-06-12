'use client'

import { createTheme, ThemeProvider } from '@mui/material/styles'
import type { ReactNode } from 'react'

/**
 * Tema escuro para os gráficos `@mui/x-charts` da página de gráficos. A
 * aplicação não tem um `ThemeProvider` global, então a biblioteca cai no tema
 * claro por padrão (grade, eixos e rótulos escuros sobre o fundo escuro da
 * UI). Definir as cores na origem (palette) evita disputas de especificidade
 * com `sx`.
 */
const chartTheme = createTheme({
  palette: {
    mode: 'dark',
    primary: { main: '#3FA697' },
    background: { paper: '#2E3D4D', default: '#263240' },
    text: { primary: '#F2F2F2', secondary: '#B0B8C0' },
    divider: 'rgba(242, 242, 242, 0.3)',
  },
})

export function ChartThemeProvider({ children }: Readonly<{ children: ReactNode }>) {
  return <ThemeProvider theme={chartTheme}>{children}</ThemeProvider>
}
