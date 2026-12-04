package pl.cezary.requestmanagement.request;

public class RequestNotFoundException extends RuntimeException {
    public RequestNotFoundException(Long id) {
        super("Request " + id + " not found");
    }
}
