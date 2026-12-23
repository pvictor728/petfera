package io.github.pvictor728.petfera.erro;

import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.InvalidTypeIdException;

@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(NaoEncontradoException.class)
    ProblemDetail naoEncontrado(NaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflitoException.class)
    ProblemDetail conflito(ConflitoException e) {
        return problema(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    ProblemDetail regraDeNegocio(RegraNegocioException e) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    // Cobre pedidos simultâneos, que passam pela verificação do service.
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail violacaoNoBanco(DataIntegrityViolationException e) {
        return problema(HttpStatus.CONFLICT, "Conflito com um registro existente");
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail inesperado(Exception e) {
        log.error("Erro inesperado", e);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro inesperado. Tente de novo em instantes.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        Map<String, String> campos = new TreeMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.merge(erro.getField(), erro.getDefaultMessage(), (a, b) -> a + "; " + b));
        return invalidos(e, campos, headers, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        Map<String, String> campos = new TreeMap<>();
        e.getParameterValidationResults().forEach(parametro -> parametro.getResolvableErrors().forEach(erro ->
                campos.put(parametro.getMethodParameter().getParameterName(), erro.getDefaultMessage())));
        return invalidos(e, campos, headers, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException e, HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        String detalhe = valorInvalido(e.getValue(), e.getRequiredType());
        if (e instanceof MethodArgumentTypeMismatchException erro) {
            detalhe = erro.getName() + ": " + detalhe;
        }
        return handleExceptionInternal(e, problema(HttpStatus.BAD_REQUEST, detalhe), headers, status, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException e, HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        String detalhe = switch (e.getCause()) {
            case InvalidFormatException erro -> valorInvalido(erro.getValue(), erro.getTargetType());
            case InvalidTypeIdException erro -> "Informe caracteristicas.classe: ANFIBIO, AVE, MAMIFERO ou REPTIL";
            case null, default -> "JSON inválido";
        };
        return handleExceptionInternal(e, problema(HttpStatus.BAD_REQUEST, detalhe), headers, status, pedido);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object corpo, HttpHeaders headers, HttpStatusCode status, WebRequest pedido) {
        ResponseEntity<Object> resposta = super.handleExceptionInternal(e, corpo, headers, status, pedido);
        if (resposta != null && resposta.getBody() instanceof ProblemDetail problema) {
            problema.setTitle(titulo(status));
        }
        return resposta;
    }

    private ResponseEntity<Object> invalidos(
            Exception e, Map<String, String> campos, HttpHeaders headers, WebRequest pedido) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos");
        problema.setProperty("campos", campos);
        return handleExceptionInternal(e, problema, headers, HttpStatus.BAD_REQUEST, pedido);
    }

    private static String valorInvalido(Object valor, Class<?> tipo) {
        String detalhe = "Valor inválido: " + valor;
        return tipo != null && tipo.isEnum()
                ? detalhe + ". Use um destes: " + Arrays.toString(tipo.getEnumConstants())
                : detalhe;
    }

    private static ProblemDetail problema(HttpStatus status, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo(status));
        return problema;
    }

    private static String titulo(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "Pedido inválido";
            case 404 -> "Não encontrado";
            case 405 -> "Método não aceito";
            case 409 -> "Conflito";
            case 415 -> "Formato não aceito";
            case 422 -> "Regra não atendida";
            default -> status.is5xxServerError() ? "Erro no servidor" : "Pedido recusado";
        };
    }
}
