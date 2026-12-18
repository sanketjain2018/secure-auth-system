package in.sj.secureauth.exception;

@SuppressWarnings("serial")
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}