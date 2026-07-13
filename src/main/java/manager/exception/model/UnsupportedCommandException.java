package manager.exception.model;

public class UnsupportedCommandException extends RuntimeException{
    public UnsupportedCommandException(String msg){
        super(msg);
    }
    
}
