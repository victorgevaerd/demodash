import { type ClassValue, clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

/**
 * Uma função auxiliar para mesclar classes do Tailwind CSS
 * sem conflitos de estilo.
 * @param inputs - Uma lista de valores de classe (strings, objetos, arrays).
 * @returns Uma string de classes mescladas.
 */
export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs))
}
