package tamarilt.accountservice.advice.exception;

/**
 * Исключение для случаев, когда на счёте недостаточно средств
 */
public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
