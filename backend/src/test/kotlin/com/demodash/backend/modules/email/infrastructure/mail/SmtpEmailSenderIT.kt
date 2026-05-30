package com.demodash.backend.modules.email.infrastructure.mail

import com.demodash.backend.config.BaseIntegrationTest
import com.demodash.backend.modules.email.domain.model.EmailMensagem
import com.demodash.backend.modules.email.domain.port.EmailSender
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Autowired
import java.time.Duration

class SmtpEmailSenderIT : BaseIntegrationTest() {
    @Autowired
    private lateinit var emailSender: EmailSender

    @BeforeEach
    fun setUp() {
        mailpitTestClient.limparCaixaDeEntrada()
    }

    @Test
    fun `deve resolver EmailSender para SmtpEmailSender quando mail estiver habilitado`() {
        // O bean é um proxy AOP (JDK dynamic proxy por causa do @Async).
        // AopUtils.getTargetClass() retorna a classe concreta real por trás do proxy.
        assertThat(AopUtils.getTargetClass(emailSender)).isEqualTo(SmtpEmailSender::class.java)
    }

    @Test
    fun `deve entregar mensagem ao Mailpit`() {
        val mensagem =
            EmailMensagem(
                para = "destino@demodash.test",
                assunto = "Assunto de teste",
                corpo = "Corpo de teste",
            )

        emailSender.send(mensagem)

        await()
            .atMost(Duration.ofSeconds(15))
            .pollInterval(Duration.ofMillis(100))
            .untilAsserted {
                val mensagens = mailpitTestClient.listarMensagens()
                assertThat(mensagens).hasSize(1)
                val capturada = mensagens.first()
                assertThat(capturada.assunto).isEqualTo("Assunto de teste")
                assertThat(capturada.paraPrincipal()).isEqualTo("destino@demodash.test")
                assertThat(capturada.corpo).contains("Corpo de teste")
            }
    }

    @Test
    fun `deve entregar multiplas mensagens a destinatarios distintos`() {
        val destinatarios =
            listOf(
                EmailMensagem("alice@demodash.test", "Convite para Alice", "Olá, Alice!"),
                EmailMensagem("bob@demodash.test", "Convite para Bob", "Olá, Bob!"),
                EmailMensagem("carol@demodash.test", "Convite para Carol", "Olá, Carol!"),
            )

        destinatarios.forEach { emailSender.send(it) }

        await()
            .atMost(Duration.ofSeconds(15))
            .pollInterval(Duration.ofMillis(100))
            .untilAsserted {
                val capturadas = mailpitTestClient.listarMensagens()
                assertThat(capturadas).hasSize(3)

                val enderecosPara = capturadas.map { it.paraPrincipal() }.toSet()
                assertThat(enderecosPara).containsExactlyInAnyOrder(
                    "alice@demodash.test",
                    "bob@demodash.test",
                    "carol@demodash.test",
                )

                destinatarios.forEach { esperada ->
                    val capturada = capturadas.first { it.paraPrincipal() == esperada.para }
                    assertThat(capturada.assunto).isEqualTo(esperada.assunto)
                    assertThat(capturada.corpo).contains(esperada.corpo)
                }
            }
    }

    @Test
    fun `deve usar remetente configurado em MailProperties`() {
        emailSender.send(
            EmailMensagem(
                para = "destino@demodash.test",
                assunto = "Verificação de remetente",
                corpo = "Teste de remetente",
            ),
        )

        await()
            .atMost(Duration.ofSeconds(15))
            .pollInterval(Duration.ofMillis(100))
            .untilAsserted {
                val mensagem = mailpitTestClient.ultimaMensagem()
                assertThat(mensagem).isNotNull()
                // application-integration-test.yml: app.mail.from = test@demodash.test
                assertThat(mensagem!!.remetentePrincipal()).isEqualTo("test@demodash.test")
            }
    }
}
