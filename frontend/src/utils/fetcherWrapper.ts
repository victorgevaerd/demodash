import type { ServerActionResponse } from '@/lib/api/types'

import { rehydrateError } from './errors'

export async function fetcherWrapper<T>(
  fetcher: () => Promise<ServerActionResponse<T>>
): Promise<T> {
  const serverActionResponse = await fetcher()
  if (serverActionResponse.success) {
    return serverActionResponse.data
  }
  throw rehydrateError(serverActionResponse.error)
}
