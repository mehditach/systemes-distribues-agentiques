package ma.enset.compteservice.web;

import ma.enset.compteservice.exceptions.CompteIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreursRest {

    @ExceptionHandler(CompteIntrouvableException.class)
    public ProblemDetail compteIntrouvable(CompteIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
