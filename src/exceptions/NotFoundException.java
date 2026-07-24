package exceptions;

public class NotFoundException extends BankingException {
    public NotFoundException(String message) {
        super(message);
    }
}
