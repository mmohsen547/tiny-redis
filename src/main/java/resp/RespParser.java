package resp;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RespParser {

    public static List<String> parseArrayOfBulkStrings(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        if (line == null || !line.startsWith("*")) {
            throw new IOException("Expected array of bulk strings");
        }
        int numElements = Integer.parseInt(line.substring(1));
        List<String> elements = new ArrayList<>();
        for (int i = 0; i < numElements; i++) {
            String bulkHeader = reader.readLine();
            if (bulkHeader == null || !bulkHeader.startsWith("$")) {
                throw new IOException("Expected bulk string header");
            }
            int bulkLength = Integer.parseInt(bulkHeader.substring(1));
            String bulkString = readExactly(reader, bulkLength);
            elements.add(bulkString);
            reader.readLine();
        }
        return elements;
    }

    private static String readExactly(BufferedReader reader, int length) throws IOException {
        char[] buffer = new char[length];
        int read = reader.read(buffer, 0, length);
        if (read != length) {
            throw new IOException("Could not read expected number of characters");
        }
        return new String(buffer);
    }
}
