package bg.sofia.uni.fmi.mjt.server.request;

// TODO: request returnns a String an every command parses the output of the requester into a String that
// there can be a class InvalidRequest that will returned when the request is invalid and will return a String that says
// invalid command or something
public interface Request {
    String request();
}
