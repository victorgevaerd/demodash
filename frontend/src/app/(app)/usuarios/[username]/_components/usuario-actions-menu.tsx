'use client'

import BlockOutlined from '@mui/icons-material/BlockOutlined'
import CheckCircleOutlined from '@mui/icons-material/CheckCircleOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import LockResetOutlined from '@mui/icons-material/LockResetOutlined'
import MailOutlined from '@mui/icons-material/MailOutlined'
import Link from 'next/link'
import { useState } from 'react'

import {
  reenviarAtivacao,
  solicitarResetSenhaUsuario,
} from '@/app/(app)/configuracoes/usuarios/_actions'
import { Menu, MenuItem } from '@/components/ui/menu'
import { mapUsuarioError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'
import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { UsuarioItem } from '../../../configuracoes/usuarios/_types'
import { DesativarConfirmModal } from './desativar-confirm-modal'

type Props = {
  usuario: UsuarioItem
  me: MeData
}

export function UsuarioActionsMenu({ usuario, me }: Readonly<Props>) {
  const [modal, setModal] = useState<'desativar' | 'reativar' | null>(null)
  const [reenviarLoading, setReenviarLoading] = useState(false)
  const [resetarLoading, setResetarLoading] = useState(false)
  const [statusMsg, setStatusMsg] = useState<string | null>(null)

  const isSelf = me.id === usuario.id
  const podeMutar = me.superuser || !usuario.superuser
  const canEdit = podeMutar && (isSelf || hasAuthority(me, Permissions.USUARIO_EDITAR))
  // Reenvio apenas para pendentes não-bloqueados: evita bypass de USUARIO:DESATIVAR.
  const canReenviar =
    podeMutar &&
    usuario.pendente_ativacao &&
    !usuario.bloqueado &&
    hasAuthority(me, Permissions.USUARIO_REENVIAR_ATIVACAO)
  // Reset de senha só faz sentido para contas plenamente ativas.
  const canResetar =
    podeMutar &&
    !usuario.bloqueado &&
    !usuario.pendente_ativacao &&
    hasAuthority(me, Permissions.USUARIO_RESETAR_SENHA)
  // Desativar = bloquear: qualquer conta não-bloqueada (inclusive pendentes).
  const canDesativar =
    podeMutar && hasAuthority(me, Permissions.USUARIO_DESATIVAR) && !isSelf && !usuario.bloqueado
  // Reativar = desbloquear: apenas contas já bloqueadas.
  const canReativar =
    podeMutar && hasAuthority(me, Permissions.USUARIO_DESATIVAR) && !isSelf && usuario.bloqueado
  const hasMenuItems = canReenviar || canResetar || canDesativar || canReativar

  if (!canEdit && !hasMenuItems) return null

  async function handleReenviar() {
    setReenviarLoading(true)
    setStatusMsg(null)
    const result = await reenviarAtivacao(usuario.username)
    setReenviarLoading(false)
    applyActionResult(result, {
      mapper: mapUsuarioError,
      onSuccess: () => {
        setStatusMsg('Email de ativação reenviado.')
      },
      setGlobalError: err => {
        setStatusMsg(err ?? 'Erro ao reenviar ativação.')
      },
    })
  }

  async function handleResetar() {
    setResetarLoading(true)
    setStatusMsg(null)
    await solicitarResetSenhaUsuario(usuario.username)
    setResetarLoading(false)
    setStatusMsg('Email de reset de senha enviado.')
  }

  return (
    <>
      <div className="flex flex-col items-end gap-1">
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
            <Menu ariaLabel="Mais ações">
              {canReenviar && (
                <MenuItem
                  icon={<MailOutlined fontSize="small" />}
                  onClick={() => void handleReenviar()}
                  disabled={reenviarLoading}
                >
                  {reenviarLoading ? 'Enviando...' : 'Reenviar ativação'}
                </MenuItem>
              )}
              {canResetar && (
                <MenuItem
                  icon={<LockResetOutlined fontSize="small" />}
                  onClick={() => void handleResetar()}
                  disabled={resetarLoading}
                >
                  {resetarLoading ? 'Enviando...' : 'Resetar senha'}
                </MenuItem>
              )}
              {(canDesativar || canReativar) && (canReenviar || canResetar) && <MenuItem divider />}
              {canDesativar && (
                <MenuItem
                  icon={<BlockOutlined fontSize="small" />}
                  variant="danger"
                  onClick={() => {
                    setModal('desativar')
                  }}
                >
                  Desativar
                </MenuItem>
              )}
              {canReativar && (
                <MenuItem
                  icon={<CheckCircleOutlined fontSize="small" />}
                  variant="action"
                  onClick={() => {
                    setModal('reativar')
                  }}
                >
                  Reativar
                </MenuItem>
              )}
            </Menu>
          )}
        </div>
        {statusMsg && (
          <p
            role="status"
            aria-live="polite"
            className="text-xs text-text-secondary"
          >
            {statusMsg}
          </p>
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
