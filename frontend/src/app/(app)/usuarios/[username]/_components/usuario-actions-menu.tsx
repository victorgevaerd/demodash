'use client'

import BlockOutlined from '@mui/icons-material/BlockOutlined'
import CheckCircleOutlined from '@mui/icons-material/CheckCircleOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import LockResetOutlined from '@mui/icons-material/LockResetOutlined'
import MailOutlined from '@mui/icons-material/MailOutlined'
import MoreVertOutlined from '@mui/icons-material/MoreVertOutlined'
import Link from 'next/link'
import { useRef, useState } from 'react'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { ReenviarAtivacaoButton } from '../../../configuracoes/usuarios/_components/reenviar-ativacao-button'
import { ResetarSenhaButton } from '../../../configuracoes/usuarios/_components/resetar-senha-button'
import type { UsuarioItem } from '../../../configuracoes/usuarios/_types'
import { DesativarConfirmModal } from './desativar-confirm-modal'

type Props = {
  usuario: UsuarioItem
  me: MeData
}

export function UsuarioActionsMenu({ usuario, me }: Readonly<Props>) {
  const [open, setOpen] = useState(false)
  const [modal, setModal] = useState<'desativar' | 'reativar' | null>(null)
  const buttonRef = useRef<HTMLButtonElement>(null)

  const isSelf = me.id === usuario.id
  const canEdit = isSelf || hasAuthority(me, Permissions.USUARIO_EDITAR)
  const canReenviar = !usuario.ativo && hasAuthority(me, Permissions.USUARIO_REENVIAR_ATIVACAO)
  const canResetar = usuario.ativo && hasAuthority(me, Permissions.USUARIO_RESETAR_SENHA)
  const canDesativar = hasAuthority(me, Permissions.USUARIO_DESATIVAR) && !isSelf && usuario.ativo
  const canReativar = hasAuthority(me, Permissions.USUARIO_DESATIVAR) && !isSelf && !usuario.ativo
  const hasMenuItems = canReenviar || canResetar || canDesativar || canReativar

  if (!canEdit && !hasMenuItems) return null

  return (
    <>
      <div className="flex items-center gap-2">
        {canEdit && (
          <Link
            href={`/configuracoes/usuarios/${encodeURIComponent(usuario.username)}/editar`}
            className="inline-flex items-center gap-1.5 rounded-lg border border-white/10 px-3 py-1.5 text-sm text-text-primary transition-colors hover:bg-white/5"
          >
            <EditOutlined fontSize="small" />
            Editar
          </Link>
        )}
        {hasMenuItems && (
          <div className="relative">
            <button
              ref={buttonRef}
              type="button"
              aria-label="Mais ações"
              aria-haspopup="menu"
              aria-expanded={open}
              onClick={() => {
                setOpen(v => !v)
              }}
              className="rounded-lg border border-white/10 p-1.5 text-text-secondary transition-colors hover:bg-white/5 hover:text-text-primary"
            >
              <MoreVertOutlined fontSize="small" />
            </button>
            {open && (
              <>
                <div
                  className="fixed inset-0 z-10"
                  onClick={() => {
                    setOpen(false)
                  }}
                />
                <div
                  role="menu"
                  className="absolute right-0 z-20 mt-1 min-w-44 rounded-xl border border-white/10 bg-surface py-1 shadow-xl"
                >
                  {canReenviar && (
                    <div
                      role="menuitem"
                      className="flex items-center gap-2 px-3 py-2 text-sm text-text-primary hover:bg-white/5"
                    >
                      <MailOutlined
                        fontSize="small"
                        className="text-text-secondary"
                      />
                      <ReenviarAtivacaoButton username={usuario.username} />
                    </div>
                  )}
                  {canResetar && (
                    <div
                      role="menuitem"
                      className="flex items-center gap-2 px-3 py-2 text-sm text-text-primary hover:bg-white/5"
                    >
                      <LockResetOutlined
                        fontSize="small"
                        className="text-text-secondary"
                      />
                      <ResetarSenhaButton username={usuario.username} />
                    </div>
                  )}
                  {(canDesativar || canReativar) && (canReenviar || canResetar) && (
                    <div className="my-1 border-t border-white/10" />
                  )}
                  {canDesativar && (
                    <button
                      type="button"
                      role="menuitem"
                      onClick={() => {
                        setOpen(false)
                        setModal('desativar')
                      }}
                      className="flex w-full items-center gap-2 px-3 py-2 text-sm text-error transition-colors hover:bg-error/10"
                    >
                      <BlockOutlined fontSize="small" />
                      Desativar
                    </button>
                  )}
                  {canReativar && (
                    <button
                      type="button"
                      role="menuitem"
                      onClick={() => {
                        setOpen(false)
                        setModal('reativar')
                      }}
                      className="flex w-full items-center gap-2 px-3 py-2 text-sm text-action-primary transition-colors hover:bg-action-primary/10"
                    >
                      <CheckCircleOutlined fontSize="small" />
                      Reativar
                    </button>
                  )}
                </div>
              </>
            )}
          </div>
        )}
      </div>
      {modal && (
        <DesativarConfirmModal
          username={usuario.username}
          acao={modal}
          onClose={() => {
            setModal(null)
          }}
        />
      )}
    </>
  )
}
