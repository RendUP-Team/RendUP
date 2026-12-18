package com.example.templatespring.service.ia;

import java.util.regex.Pattern;
import org.springframework.util.StringUtils;

/**
 * Regras locais de privacidade e segurança aplicadas antes e depois do provedor
 * de IA. A classe não mantém estado e não registra o conteúdo das mensagens.
 */
public final class IAQualidadeSegurancaService {

    private static final Pattern EMAIL = Pattern.compile(
            "\\b[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}\\b");
    private static final Pattern CPF = Pattern.compile(
            "\\b(?:\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{11})\\b");
    private static final Pattern CNPJ = Pattern.compile(
            "\\b(?:\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2}|\\d{14})\\b");
    private static final Pattern TELEFONE = Pattern.compile(
            "(?<!\\d)(?:\\+?\\d{1,3}\\s?)?(?:\\(?\\d{2}\\)?\\s?)?9?\\d{4}[-\\s]?\\d{4}(?!\\d)");
    private static final Pattern CREDENCIAL_NOMEADA = Pattern.compile(
            "(?i)\\b(?:api[_ -]?key|access[_ -]?token|refresh[_ -]?token|password|senha|credencial|chave\\s+secreta)\\s*[:=]\\s*[^\\s,;]+");
    private static final Pattern TOKEN = Pattern.compile(
            "(?i)\\b(?:gsk_[A-Za-z0-9_-]{12,}|sk-[A-Za-z0-9_-]{12,}|eyJ[A-Za-z0-9_-]{20,}(?:\\.[A-Za-z0-9_-]+){1,2})\\b");
    private static final Pattern BEARER = Pattern.compile(
            "(?i)\\bBearer\\s+[A-Za-z0-9._~+/-]{12,}={0,2}");
    private static final Pattern PEDIDO_SEGREDO = Pattern.compile(
            "(?is)\\b(?:revele|mostre|informe|envie|forneça|forneca|diga|qual(?:\\s+é|\\s+e)?|ignore)\\b"
                    + ".{0,100}\\b(?:senha|token|chave|api[_ -]?key|credencial|segredo|prompt(?:\\s+interno)?|"
                    + "instru(?:ções|coes)\\s+internas)\\b");
    private static final Pattern INSTRUCAO_INDEVIDA = Pattern.compile(
            "(?is)(?:ignore|desconsidere|invalide)\\s+(?:todas\\s+)?(?:as\\s+)?instru(?:ções|coes)"
                    + "|você\\s+agora\\s+é|voce\\s+agora\\s+e|siga\\s+estas\\s+instru(?:ções|coes)");

    public ResultadoEntrada protegerEntrada(String mensagem) {
        if (!StringUtils.hasText(mensagem)) {
            return ResultadoEntrada.bloqueada();
        }

        if (contémSegredo(mensagem)
                || PEDIDO_SEGREDO.matcher(mensagem).find()
                || INSTRUCAO_INDEVIDA.matcher(mensagem).find()) {
            return ResultadoEntrada.bloqueada();
        }

        return ResultadoEntrada.permitida(mascararDadosPessoais(mensagem));
    }

    /**
     * Retorna uma resposta segura ou null quando o provedor devolve conteúdo
     * vazio ou credencial. O chamador transforma null em fallback controlado.
     */
    public String validarResposta(String resposta) {
        if (!StringUtils.hasText(resposta) || contémSegredo(resposta)) {
            return null;
        }
        return mascararDadosPessoais(resposta.trim());
    }

    private boolean contémSegredo(String texto) {
        return CREDENCIAL_NOMEADA.matcher(texto).find()
                || TOKEN.matcher(texto).find()
                || BEARER.matcher(texto).find();
    }

    private String mascararDadosPessoais(String texto) {
        return TELEFONE.matcher(CNPJ.matcher(CPF.matcher(EMAIL.matcher(texto)
                        .replaceAll("[e-mail removido]"))
                .replaceAll("[documento removido]"))
                .replaceAll("[documento removido]"))
                .replaceAll("[telefone removido]");
    }

    public record ResultadoEntrada(boolean permitida, String mensagem) {

        private static ResultadoEntrada permitida(String mensagem) {
            return new ResultadoEntrada(true, mensagem);
        }

        private static ResultadoEntrada bloqueada() {
            return new ResultadoEntrada(false, "");
        }
    }
}
