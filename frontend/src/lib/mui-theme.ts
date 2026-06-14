import { createTheme } from '@mui/material/styles'

/**
 * Paleta escura compartilhada pelos componentes MUI da aplicação (gráficos,
 * date pickers). A aplicação não tem um `ThemeProvider` global, então cada
 * uso isolado precisa do seu próprio tema — definir a paleta na origem evita
 * disputas de especificidade com `sx`.
 */
export const muiDarkPalette = {
  mode: 'dark' as const,
  primary: { main: '#3FA697' },
  background: { paper: '#2E3D4D', default: '#263240' },
  text: { primary: '#F2F2F2', secondary: '#B0B8C0' },
}

/** Tema escuro padrão — usado pelos date pickers. */
export const muiDarkTheme = createTheme({ palette: muiDarkPalette })
