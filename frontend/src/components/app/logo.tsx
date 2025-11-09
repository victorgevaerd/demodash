import Image from 'next/image'
import Link from 'next/link'
type LogoProps = {
  showTitle?: boolean
}

export function Logo({ showTitle = true }: Readonly<LogoProps>) {
  return (
    <Link href="/">
      <div className="flex flex-shrink-0 items-center gap-3">
        <Image
          src="/demodash-logo.svg"
          alt="Logo DemoDash"
          width={30}
          height={30}
          className="lb:h-10 rounded-full lg:w-10"
        />
        {showTitle && (
          <span className="text-md font-bold text-text-primary lg:text-xl">DEMODASH</span>
        )}
      </div>
    </Link>
  )
}
