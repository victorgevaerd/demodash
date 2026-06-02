package com.demodash.backend.modules.usuario.infrastructure.web

import com.demodash.backend.modules.ativacao.application.port.ReenviarAtivacaoUseCase
import com.demodash.backend.modules.role.infrastructure.web.dto.RoleResumoResponse
import com.demodash.backend.modules.usuario.application.port.AlterarStatusUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.AtualizarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioAutenticadoUseCase
import com.demodash.backend.modules.usuario.application.port.ConsultarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.GerenciarRolesUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ListarUsuariosUseCase
import com.demodash.backend.modules.usuario.infrastructure.security.UsuarioPrincipal
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarRolesRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.AtualizarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.CriarUsuarioRequest
import com.demodash.backend.modules.usuario.infrastructure.web.dto.MeResponse
import com.demodash.backend.modules.usuario.infrastructure.web.dto.UsuarioResponse
import com.demodash.backend.modules.usuario.infrastructure.web.mapper.UsuarioWebMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.session.FindByIndexNameSessionRepository
import org.springframework.session.Session
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/v1")
class UsuarioController(
    private val criarUsuarioUseCase: CriarUsuarioUseCase,
    private val listarUsuariosUseCase: ListarUsuariosUseCase,
    private val consultarUsuarioUseCase: ConsultarUsuarioUseCase,
    private val atualizarUsuarioUseCase: AtualizarUsuarioUseCase,
    private val alterarStatusUsuarioUseCase: AlterarStatusUsuarioUseCase,
    private val consultarUsuarioAutenticadoUseCase: ConsultarUsuarioAutenticadoUseCase,
    private val reenviarAtivacaoUseCase: ReenviarAtivacaoUseCase,
    private val gerenciarRolesUsuarioUseCase: GerenciarRolesUsuarioUseCase,
    private val sessionRepository: FindByIndexNameSessionRepository<out Session>,
    private val webMapper: UsuarioWebMapper,
) {
    @GetMapping("/me")
    fun getMe(
        @AuthenticationPrincipal userDetails: UserDetails?,
        request: HttpServletRequest,
    ): ResponseEntity<MeResponse> {
        val email =
            userDetails?.username ?: run {
                request.getSession(false)?.invalidate()
                throw AuthenticationCredentialsNotFoundException(
                    "Sessão sem principal associado.",
                )
            }

        val userDomain =
            consultarUsuarioAutenticadoUseCase.execute(email) ?: run {
                request.getSession(false)?.invalidate()
                throw AuthenticationCredentialsNotFoundException(
                    "Usuário autenticado não existe mais.",
                )
            }

        val membro = consultarUsuarioUseCase.execute(userDomain.username).membro
        val authorities = (userDetails as? UsuarioPrincipal)?.authorities?.map { it.authority } ?: emptyList()
        return ResponseEntity.ok(webMapper.toMeResponse(userDomain, membro, authorities))
    }

    @PostMapping("/usuarios")
    @PreAuthorize("hasAuthority('USUARIO:CRIAR')")
    fun criarUsuario(
        @Valid @RequestBody request: CriarUsuarioRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<UsuarioResponse> {
        val command =
            CriarUsuarioUseCase.CriarUsuarioCommand(
                username = request.username,
                email = request.email,
                nome = request.nome,
                idDeMolay = request.idDeMolay,
                dataNascimento = request.dataNascimento,
                dataIniciacao = request.dataIniciacao,
                dataElevacao = request.dataElevacao,
                roleIds = request.roleIds,
                callerSuperuser = principal.superuser,
            )
        val usuarioDomain = criarUsuarioUseCase.execute(command)
        return ResponseEntity.status(HttpStatus.CREATED).body(webMapper.toResponse(usuarioDomain, null))
    }

    @GetMapping("/usuarios")
    @PreAuthorize("hasAuthority('USUARIO:LISTAR')")
    fun listarUsuarios(
        @PageableDefault(size = 20, sort = ["username"], direction = Sort.Direction.ASC) pageable: Pageable,
        @RequestParam(name = "incluirInativos", defaultValue = "false") incluirInativos: Boolean,
    ): ResponseEntity<Page<UsuarioResponse>> {
        val page = listarUsuariosUseCase.execute(pageable, incluirInativos)
        val body = page.map { webMapper.toResponse(it.usuario, it.membro).copy(statusMembro = it.statusMembro?.name) }
        return ResponseEntity.ok(body)
    }

    @PostMapping("/usuarios/{username}/reenviar-ativacao")
    @PreAuthorize(
        "hasAuthority('USUARIO:REENVIAR_ATIVACAO') and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun reenviarAtivacao(
        @PathVariable username: String,
    ): ResponseEntity<Unit> {
        reenviarAtivacaoUseCase.execute(username)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/usuarios/{username}")
    @PreAuthorize("hasAuthority('USUARIO:LISTAR') or @usuarioAcessoExpressao.isSelf(#username, principal)")
    @ResponseStatus(HttpStatus.OK)
    fun consultarUsuarioPorUsername(
        @PathVariable username: String,
    ): ResponseEntity<UsuarioResponse> {
        val result = consultarUsuarioUseCase.execute(username)
        val body = webMapper.toResponse(result.usuario, result.membro).copy(statusMembro = result.statusMembro?.name)
        return ResponseEntity.ok(body)
    }

    @PatchMapping("/usuarios/{username}")
    @PreAuthorize(
        "(hasAuthority('USUARIO:EDITAR') or @usuarioAcessoExpressao.isSelf(#username, principal)) and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    @ResponseStatus(HttpStatus.OK)
    fun atualizarUsuario(
        @PathVariable username: String,
        @RequestBody @Valid request: AtualizarUsuarioRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<UsuarioResponse> {
        val temPermissaoEditar = principal.superuser || principal.authorityNames.contains("USUARIO:EDITAR")
        if (!temPermissaoEditar &&
            request.username != null &&
            !request.username.equals(username, ignoreCase = true)
        ) {
            throw AccessDeniedException("Usuário não tem permissão para alterar o próprio username.")
        }
        if (!temPermissaoEditar &&
            (request.idDeMolay != null || request.dataIniciacao != null || request.dataElevacao != null)
        ) {
            throw AccessDeniedException("Usuário não tem permissão para alterar campos organizacionais.")
        }
        val command = webMapper.toCommand(request)
        val result = atualizarUsuarioUseCase.execute(username, command)
        val body = webMapper.toResponse(result.usuario, result.membro).copy(statusMembro = result.statusMembro?.name)
        return ResponseEntity.ok(body)
    }

    @PatchMapping("/usuarios/{username}/desativar")
    @PreAuthorize(
        "hasAuthority('USUARIO:DESATIVAR') and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    fun desativarUsuario(
        @PathVariable username: String,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<Unit> {
        val usuario = alterarStatusUsuarioUseCase.desativar(username, principal.usuarioId)
        sessionRepository
            .findByIndexNameAndIndexValue(FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME, usuario.email)
            .keys
            .forEach { sessionRepository.deleteById(it) }
        return ResponseEntity.noContent().build()
    }

    @PatchMapping("/usuarios/{username}/reativar")
    @PreAuthorize(
        "hasAuthority('USUARIO:DESATIVAR') and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    fun reativarUsuario(
        @PathVariable username: String,
    ): ResponseEntity<Unit> {
        alterarStatusUsuarioUseCase.reativar(username)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/usuarios/{username}/roles")
    @PreAuthorize("hasAuthority('USUARIO:LISTAR') or @usuarioAcessoExpressao.isSelf(#username, principal)")
    fun listarRolesDoUsuario(
        @PathVariable username: String,
    ): ResponseEntity<List<RoleResumoResponse>> {
        val roles = gerenciarRolesUsuarioUseCase.listarRoles(username)
        return ResponseEntity.ok(roles.map { RoleResumoResponse(it.id, it.nome, it.sistema) })
    }

    @PutMapping("/usuarios/{username}/roles")
    @PreAuthorize(
        "hasAuthority('USUARIO:EDITAR') and @usuarioAcessoExpressao.podeAlterarUsuario(#username)",
    )
    fun atualizarRolesDoUsuario(
        @PathVariable username: String,
        @Valid @RequestBody request: AtualizarRolesRequest,
        @AuthenticationPrincipal principal: UsuarioPrincipal,
    ): ResponseEntity<Unit> {
        gerenciarRolesUsuarioUseCase.atualizarRoles(username, request.roleIds, principal.superuser)
        return ResponseEntity.noContent().build()
    }
}
