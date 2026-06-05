import { z } from 'zod'

const envSchema = z.object({
  SERVER_API_URL: z
    .url({ message: 'A variável SERVER_API_URL deve ser uma URL válida.' })
    .min(1, { message: 'A variável SERVER_API_URL não pode estar vazia.' }),
})

const parsedEnv = envSchema.safeParse(process.env)

if (!parsedEnv.success) {
  console.error(
    '❌ Erro nas variáveis de ambiente:',
    `\n  SERVER_API_URL recebido: "${process.env.SERVER_API_URL ?? '<undefined>'}"`,
    '\n',
    z.formatError(parsedEnv.error)
  )
  process.exit(1)
}

export const env = parsedEnv.data
