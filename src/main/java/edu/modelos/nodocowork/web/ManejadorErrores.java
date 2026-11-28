package edu.modelos.nodocowork.web;

import edu.modelos.nodocowork.dominio.ConflictoException;
import edu.modelos.nodocowork.dominio.NoEncontradoException;
import edu.modelos.nodocowork.dominio.PagoRechazadoException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// TRADUCTOR DE ERRORES: el dominio lanza excepciones sin saber de HTTP; aqui se convierten
// en codigos de estado y en el JSON {"error": "..."}.
@RestControllerAdvice
public class ManejadorErrores {

    private ResponseEntity<Map<String, String>> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> peticionInvalida(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());                    // 400
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(NoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());                      // 404
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, String>> conflicto(ConflictoException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());                       // 409
    }

    @ExceptionHandler(PagoRechazadoException.class)
    public ResponseEntity<Map<String, String>> pagoRechazado(PagoRechazadoException e) {
        return responder(HttpStatus.PAYMENT_REQUIRED, e.getMessage());               // 402
    }

    // JSON mal escrito o con un tipo incorrecto (por ejemplo una fecha invalida)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST, "Cuerpo de la peticion invalido: revisa el JSON y el formato de los campos");
    }

    // Parametro de ruta o query con tipo incorrecto (por ejemplo /api/reservas/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return responder(HttpStatus.BAD_REQUEST, "Parametro invalido: " + e.getName());
    }

    // Falta un parametro obligatorio de la query
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> parametroFaltante(MissingServletRequestParameterException e) {
        return responder(HttpStatus.BAD_REQUEST, "Falta el parametro: " + e.getParameterName());
    }
}