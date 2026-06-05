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

export type EmailSmtpStatusResponse = {
  status?: string | null
  host?: string | null
  port?: number | null
  latencia?: number | null
}

export type EmailHttpStatusResponse = {
  status?: string | null
  endpoint?: string | null
}

export type EmailResponse = {
  status: 'healthy' | 'unhealthy' | 'disabled' | 'configured'
  provider?: string | null
  smtp?: EmailSmtpStatusResponse | null
  http?: EmailHttpStatusResponse | null
}

export type DependenciesResponse = {
  database: DatabaseResponse
  webserver: WebserverResponse
  email: EmailResponse
}

export type SystemStatusResponse = {
  updated_at: string // ISO 8601
  dependencies: DependenciesResponse
}
