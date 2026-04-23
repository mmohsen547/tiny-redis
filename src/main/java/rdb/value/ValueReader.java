package rdb.value;

public interface ValueReader {

    boolean supports(int valueTyep);
    String readValue() throws Exception;
    
}