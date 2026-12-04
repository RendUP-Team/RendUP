package com.example.templatespring.service.ia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.templatespring.config.XaiProperties;
import com.example.templatespring.exception.IAIndisponivelException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class IAServiceTest {

    private static final String ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";

    private RestTemplate restTemplate;
    private MockRestServiceServer server;
    private IAService service;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        service = new IAService(
                restTemplate,
                new XaiProperties(true, "chave-teste", "https://api.groq.com/openai/v1", "modelo-teste",
                        3_000L, 800, 1_000L, 2_000L));
    }

    @AfterEach
    void verifyRequests() {
        server.verify();
    }

    @Test
    void trataErroHttpSemExporOConteudoDoProvedor() {
        server.expect(requestTo(ENDPOINT))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":{\"message\":\"segredo do provedor\"}}"));

        IAIndisponivelException exception = assertThrows(
                IAIndisponivelException.class,
                () -> service.responder("Explique a simulação"));

        assertThat(exception.getMessage()).isEqualTo("O provedor do assistente está indisponível no momento.");
        assertThat(exception.getMessage()).doesNotContain("segredo do provedor");
    }

    @Test
    void trataTimeoutComoIndisponibilidadeControlada() {
        server.expect(requestTo(ENDPOINT))
                .andRespond(withException(new SocketTimeoutException("timeout")));

        IAIndisponivelException exception = assertThrows(
                IAIndisponivelException.class,
                () -> service.responder("Explique a simulação"));

        assertThat(exception.getMessage()).isEqualTo("O provedor do assistente está indisponível no momento.");
    }

    @Test
    void rejeitaPayloadInvalidoOuSemConteudo() {
        server.expect(requestTo(ENDPOINT))
                .andRespond(withSuccess("{\"choices\":[{\"message\":{}}]}", MediaType.APPLICATION_JSON));

        IAIndisponivelException exception = assertThrows(
                IAIndisponivelException.class,
                () -> service.responder("Explique a simulação"));

        assertThat(exception.getMessage()).isEqualTo("A IA não retornou uma resposta válida.");
    }

    @Test
    void rejeitaRespostaTruncadaDoProvedor() {
        server.expect(requestTo(ENDPOINT))
                .andRespond(withSuccess(
                        "{\"choices\":[{\"finish_reason\":\"length\",\"message\":{\"content\":\"resposta parcial\"}}]}",
                        MediaType.APPLICATION_JSON));

        IAIndisponivelException exception = assertThrows(
                IAIndisponivelException.class,
                () -> service.responder("Explique a simulação"));

        assertThat(exception.getMessage()).isEqualTo("A IA não retornou uma resposta válida.");
    }
}
