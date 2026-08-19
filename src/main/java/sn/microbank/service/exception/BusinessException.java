package sn.microbank.service.exception;

/** Exception levee lorsqu'une regle metier n'est pas respectee (solde insuffisant, compte bloque, etc). */
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }
}
