package rdb.value;

import rdb.encoding.StringDecoder;

public class StringValueReader implements ValueReader {

    private final StringDecoder stringDecoder;

    public StringValueReader(StringDecoder stringDecoder) {
        this.stringDecoder = stringDecoder;
    }
    @Override
    public boolean supports(int valueType) {
        return valueType == 0;
    }

    @Override
    public String readValue() throws Exception {
        return stringDecoder.readString();
    }
    
}
