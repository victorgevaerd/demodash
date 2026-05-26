package com.demodash.backend.modules.usuario.application.impl

import com.demodash.backend.common.application.port.PasswordEncoderPort
import com.demodash.backend.common.exception.domain.ConflictException
import com.demodash.backend.common.exception.domain.ResourceNotFoundException
import com.demodash.backend.modules.ativacao.application.impl.MontarEmailAtivacaoService
import com.demodash.backend.modules.ativacao.application.port.GerarTokenAtivacaoUseCase
import com.demodash.backend.modules.email.domain.port.EmailSender
import com.demodash.backend.modules.membro.domain.model.Membro
import com.demodash.backend.modules.membro.domain.port.MembroRepository
import com.demodash.backend.modules.role.domain.port.RoleRepository
import com.demodash.backend.modules.usuario.application.port.CriarUsuarioUseCase
import com.demodash.backend.modules.usuario.domain.model.Usuario
import com.demodash.backend.modules.usuario.domain.port.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager
import java.time.Clock
import java.util.UUID

@Service
class CriarUsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val membroRepository: MembroRepository,
    private val roleRepository: RoleRepository,
    private val atribuirRoleService: AtribuirRoleService,
    private val gerarTokenAtivacaoUseCase: GerarTokenAtivacaoUseCase,
    private val montarEmailAtivacaoService: MontarEmailAtivacaoService,
    private val emailSender: EmailSender,
    private val passwordEncoderPort: PasswordEncoderPort,
    private val clock: Clock,
) : CriarUsuarioUseCase {
    private val log = LoggerFactory.getLogger(CriarUsuarioService::class.java)

    @Transactional
    override fun execute(command: CriarUsuarioUseCase.CriarUsuarioCommand): Usuario {
        val rolesEncontradas = roleRepository.findAllByIdIn(command.roleIds)
        val rolesNaoEncontradas = command.roleIds - rolesEncontradas.map { it.id }.toSet()
        if (rolesNaoEncontradas.isNotEmpty()) {
            throw ResourceNotFoundException("Perfil", rolesNaoEncontradas.first().toString())
        }

        if (usuarioRepository.findByUsername(command.username) != null) {
            throw ConflictException(
                message = "Username '${command.username}' já está em uso.",
                userAction = "O nome de usuário informado já está cadastrado. Por favor, escolha outro.",
            )
        }

        if (membroRepository.existsByEmail(command.email)) {
            throw ConflictException(
                message = "Email '${command.email}' já está em uso.",
                userAction = "O e-mail informado já está cadastrado. Por favor, utilize outro.",
            )
        }

        if (membroRepository.existsByIdDeMolay(command.idDeMolay)) {
            throw ConflictException(
                message = "ID DeMolay '${command.idDeMolay}' já está em uso.",
                userAction = "O ID DeMolay informado já está cadastrado.",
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
                        ativo = false,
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

        atribuirRoleService.atribuirRoles(novoUsuario.id, command.roleIds)

        val tokenClaro = gerarTokenAtivacaoUseCase.executar(novoUsuario.id)
        val email =
            montarEmailAtivacaoService.montar(
                nomeMembro = membro.nome,
                emailDestino = membro.email,
                tokenClaro = tokenClaro,
            )

        TransactionSynchronizationManager.registerSynchronization(
            object : TransactionSynchronization {
                override fun afterCommit() {
                    try {
                        emailSender.send(email)
                    } catch (e: Exception) {
                        log.warn("Falha ao enviar email de ativação para ${novoUsuario.email}: ${e.message}", e)
                    }
                }
            },
        )

        return novoUsuario
    }
}
