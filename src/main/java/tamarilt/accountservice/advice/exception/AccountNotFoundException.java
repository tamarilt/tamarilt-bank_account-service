package tamarilt.accountservice.advice.exception;

/**
 * Исключение для случаев, когда счёт не найден в системе
 */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
