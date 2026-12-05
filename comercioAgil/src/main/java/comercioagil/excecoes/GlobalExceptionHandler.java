package comercioagil.excecoes;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.format.DateTimeParseException;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "REGRA_DE_NEGOCIO",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler(DadosDuplicadosException.class)
    public ResponseEntity<ErroResponse> tratarDadosDuplicados(DadosDuplicadosException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.CONFLICT.value(),
                "DADOS_DUPLICADOS",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.NOT_FOUND.value(),
                "NAO_ENCONTRADO",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resposta);
    }

    @ExceptionHandler(AutenticacaoException.class)
    public ResponseEntity<ErroResponse> tratarAutenticacao(AutenticacaoException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "NAO_AUTORIZADO",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(resposta);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(IllegalArgumentException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "DADOS_INVALIDOS",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacaoCampos(MethodArgumentNotValidException ex) {
        List<FieldError> erros = ex.getBindingResult().getFieldErrors();
        String mensagem = "Campos obrigatórios não preenchidos corretamente.";
        if (erros != null && !erros.isEmpty()) {
            FieldError primeiro = erros.get(0);
            mensagem = "Campo '" + primeiro.getField() + "': " + primeiro.getDefaultMessage();
        }
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "VALIDACAO_CAMPOS",
                mensagem
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler(DateTimeParseException.class)
    public ResponseEntity<ErroResponse> tratarDataInvalida(DateTimeParseException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "DATA_INVALIDA",
                "Formato de data inválido. Utilize o padrão AAAA-MM-DD (ex: 2026-12-04)."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "JSON_INVALIDO",
                "Os dados enviados estão mal formatados ou possuem valor/tipo incompatível."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErroResponse> tratarParametroInvalido(Exception ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.BAD_REQUEST.value(),
                "PARAMETRO_INVALIDO",
                "Parâmetro obrigatório ausente ou com tipo inválido na requisição."
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                "METODO_NAO_PERMITIDO",
                "Método HTTP '" + ex.getMethod() + "' não suportado para esta rota."
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(resposta);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> tratarRotaNaoEncontrada(NoResourceFoundException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.NOT_FOUND.value(),
                "ROTA_NAO_ENCONTRADA",
                "O recurso ou endpoint solicitado não foi encontrado."
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resposta);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarIntegridadeBanco(DataIntegrityViolationException ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.CONFLICT.value(),
                "INTEGRIDADE_DADOS",
                "Operação bloqueada: este registro está vinculado a outros dados no sistema."
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroGeral(Exception ex) {
        ErroResponse resposta = new ErroResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "ERRO_INTERNO",
                "Ocorreu um erro interno inesperado no servidor."
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
    }
}
