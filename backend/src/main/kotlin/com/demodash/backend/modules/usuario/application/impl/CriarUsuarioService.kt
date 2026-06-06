package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.modules.ativacao.application.impl.MontarEmailAtivacaoService
import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.email.application.EmailDispatcher
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.AtribuirRoleUseCase
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.application.port.ValidarAtribuicaoRoleUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class CriarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
    private val roleRepository: RoleRepository,
    private val validarAtribuicaoRoleService: ValidarAtribuicaoRoleUseCase,
    private val atribuirRoleService: AtribuirRoleUseCase,
    private val gerarTokenAtivacaoUseCase: GerarTokenAtivacaoUseCase,
    private val montarEmailAtivacaoService: MontarEmailAtivacaoService,
    private val emailDispatcher: EmailDispatcher,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : CriarUsuarioUseCase {
    override fun execute(command: CriarUsuarioUseCase.CriarUsuarioCommand): Usuario {
        // Caller sem ATRIBUIR_ROLE recebe apenas as roles padrão do sistema (payload ignorado).
        val rolesEfetivas: Set<UUID> =
            if (command.callerPodeAtribuirRole) {
                command.roleIds
            } else {
                roleRepository.findPadraoIds()
            }

        validarAtribuicaoRoleService.validar(rolesEfetivas, command.callerSuperuser)

        if (usuarioRepository.findByUsername(command.username) != null) {
            throw ConflictException(
                message = "Username '${command.username}' já está em uso.",
                userAction = "O nome de usuário informado já está cadastrado. Por favor, escolha outro.",
                errorCode = "USERNAME_DUPLICADO",
            )
        }

        if (membroRepository.existsByEmail(command.email)) {
            throw ConflictException(
                message = "Email '${command.email}' já está em uso.",
                userAction = "O e-mail informado já está cadastrado. Por favor, utilize outro.",
                errorCode = "EMAIL_DUPLICADO",
            )
        }

        if (membroRepository.existsByIdDeMolay(command.idDeMolay)) {
            throw ConflictException(
                message = "ID DeMolay '${command.idDeMolay}' já está em uso.",
                userAction = "O ID DeMolay informado já está cadastrado.",
                errorCode = "ID_DEMOLAY_DUPLICADO",
            )
        }

        val membro =
            try {
                membroRepository.save(
                    Membro.create(
                        email = command.email,
                        nome = command.nome,
                        idDeMolay = command.idDeMolay,
                        dataNascimento = command.dataNascimento,
                        dataIniciacao = command.dataIniciacao,
                        dataElevacao = command.dataElevacao,
                        clock = clock,
                    ),
                )
            } catch (ex: DataIntegrityViolationException) {
                throw ConflictException(
                    message = "Registro duplicado detectado durante a criação do membro. Tente novamente.",
                    userAction = "Os dados informados conflitam com um cadastro existente.",
                )
            }

        val novoUsuario =
            try {
                usuarioRepository.save(
                    Usuario.create(
                        username = command.username,
                        email = command.email,
                        passwordHash = passwordEncoderPort.encode(UUID.randomUUID().toString()),
                        clock = clock,
                        superuser = false,
                        pendenteAtivacao = true,
                        deveAlterarSenha = false,
                        membroId = membro.id,
                    ),
                )
            } catch (ex: DataIntegrityViolationException) {
                throw ConflictException(
                    message = "Registro duplicado detectado durante a criação do usuário. Tente novamente.",
                    userAction = "Os dados informados conflitam com um cadastro existente.",
                )
            }

        atribuirRoleService.atribuirRoles(novoUsuario.id, rolesEfetivas)

        val tokenClaro = gerarTokenAtivacaoUseCase.execute(novoUsuario.id)
        val email =
            montarEmailAtivacaoService.montar(
                nomeMembro = membro.nome,
                emailDestino = membro.email,
                tokenClaro = tokenClaro,
            )

        TransactionSynchronizationManager.registerSynchronization(
            object : TransactionSynchronization {
                override fun afterCommit() {
                    emailDispatcher.dispatch(email)
                }
            },
        )

        return novoUsuario
    }
}
