export type DatabaseResponse = {
  status: 'unhealthy' | 'healthy'
  max_connections?: number | null
  opened_connections?: number | null
  latency?: number | null
  version?: string | null
}

export type WebserverResponse = {
  status: 'unhealthy' | 'healthy'
  provider?: string | null
  environment?: string | null
  timezone?: string | null
  version?: string | null
}

export type DependenciesResponse = {
  database: DatabaseResponse
  webserver: WebserverResponse
}

export type SystemStatusResponse = {
  updated_at: string // ISO 8601
  dependencies: DependenciesResponse
}
