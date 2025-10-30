export type DatabaseResponse = {
  status: 'unhealthy' | 'healthy'
  max_connections: number
  opened_connections: number
  latency: number
  version: string
}

export type WebserverResponse = {
  status: 'unhealthy' | 'healthy'
  provider?: string | null
  environment: string
  timezone: string
  version: string
}

export type DependenciesResponse = {
  database: DatabaseResponse
  webserver: WebserverResponse
}

export type SystemStatusResponse = {
  updated_at: string // ISO 8601
  dependencies: DependenciesResponse
}
