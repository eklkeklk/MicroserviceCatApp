package exceptions;

public class CatNotFoundException extends Exception {
    public CatNotFoundException(String message) {
        super(message);
    }
}
