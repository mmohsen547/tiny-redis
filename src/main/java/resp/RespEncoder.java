package resp;
public class RespEncoder {
    public static String encodeBulkString(String str) {
        if (str == null) {
            return "$-1\r\n";
        }
        return "$" + str.length() + "\r\n" + str + "\r\n";
    }

    public static String encodeArrayOfBulkStrings(String[] elements) {
        StringBuilder sb = new StringBuilder();
        sb.append("*").append(elements.length).append("\r\n");
        for (String element : elements) {
            sb.append(encodeBulkString(element));
        }
        return sb.toString();
    }
    
    public static String encodeSimpleString(String str) {
        return "+" + str + "\r\n";
    }

    public static String encodeError(String errorMessage) {
        return "-" + errorMessage + "\r\n";
    }

    public static String encodeInteger(long value) {
        return ":" + value + "\r\n";
    }

    public static String encodeNullBulkString() {
        return "$-1\r\n";
    }

    public static String encodeNullArray() {
        return "*-1\r\n";
    }

}
