package manager.exception.model;

public class InvalidDeviceCategoryException extends RuntimeException{
    public InvalidDeviceCategoryException(String msg){
        super(msg);
    }
}
