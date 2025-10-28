import { z } from 'zod'

const envSchema = z.object({
  API_PROXY_URL: z
    .url({ message: 'A variável API_PROXY_URL deve ser uma URL válida.' })
    .min(1, { message: 'A variável API_PROXY_URL não pode estar vazia.' }),
})

const parsedEnv = envSchema.safeParse(process.env)

if (!parsedEnv.success) {
  console.error(
    '❌ Erro nas variáveis de ambiente. Verifique seu .env[.development | .production]\n',
    z.formatError(parsedEnv.error) // Formata os erros de forma legível
  )
  process.exit(1)
}

export const env = parsedEnv.data
