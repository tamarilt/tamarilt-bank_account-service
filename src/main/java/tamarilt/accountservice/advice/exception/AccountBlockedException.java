package tamarilt.accountservice.advice.exception;

/**
 * Исключение для случаев, когда счёт заблокирован и операция невозможна
 */
public class AccountBlockedException extends RuntimeException {
    public AccountBlockedException(String message) {
        super(message);
    }
}
