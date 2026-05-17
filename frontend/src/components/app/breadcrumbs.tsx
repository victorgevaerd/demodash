import ChevronRightOutlined from '@mui/icons-material/ChevronRightOutlined'
import Link from 'next/link'

export type BreadcrumbItem = {
  label: string
  href?: string
}

type Props = {
  items: BreadcrumbItem[]
}

export function Breadcrumbs({ items }: Readonly<Props>) {
  if (items.length === 0) return null

  return (
    <nav
      aria-label="Navegação estrutural"
      className="mb-2"
    >
      <ol className="flex flex-wrap items-center gap-1 text-sm text-text-secondary">
        {items.map((item, index) => {
          const isLast = index === items.length - 1
          return (
            <li
              key={item.label}
              className="flex items-center gap-1"
            >
              {index > 0 && (
                <ChevronRightOutlined
                  sx={{ fontSize: 16 }}
                  className="text-text-secondary/50"
                  aria-hidden="true"
                />
              )}
              {isLast || !item.href ? (
                <span
                  className={isLast ? 'font-medium text-text-primary' : undefined}
                  aria-current={isLast ? 'page' : undefined}
                >
                  {item.label}
                </span>
              ) : (
                <Link
                  href={item.href}
                  className="hover:text-text-primary"
                >
                  {item.label}
                </Link>
              )}
            </li>
          )
        })}
      </ol>
    </nav>
  )
}
