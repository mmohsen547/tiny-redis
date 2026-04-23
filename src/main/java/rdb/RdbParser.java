package rdb;

import java.util.List;

import rdb.encoding.LengthDecoder;
import rdb.encoding.StringDecoder;
import rdb.model.ParsedContext;
import rdb.model.ParsedEntry;
import rdb.opcode.RdbOpCoder;
import rdb.opcode.RdbToken;
import rdb.opcode.RdbTokenType;
import rdb.value.StringValueReader;
import rdb.value.ValueReader;

public class RdbParser {
    private final RdbInput input;
    private final LengthDecoder lengthDecoder;
    private final StringDecoder stringDecoder;
    private final RdbOpCoder rdbOpCoder;
    private final List<ValueReader> valueReaders;

    public RdbParser(RdbInput input) {
        this.input = input;
        this.lengthDecoder = new LengthDecoder(input);
        this.stringDecoder = new StringDecoder(input, lengthDecoder);
        this.rdbOpCoder = new RdbOpCoder(input);
        this.valueReaders = List.of(new StringValueReader(stringDecoder));
    }

    public void parse(ParsedEntryHandler handler) throws Exception {
        readHeader();
        ParsedContext context = new ParsedContext(0);
        while (true) {
            RdbToken token = rdbOpCoder.nextToken();

            switch (token.getType()) {
                case RdbTokenType.SELECT_DB:
                    context.setCurrentDbIndex((int) lengthDecoder.readLength().getValue());
                    break;

                case RdbTokenType.EXPIRE_TIME_MS:
                    context.setCurrentExpireAtMillis(lengthDecoder.readLength().getValue());

                case RdbTokenType.EXPIRE_TIME_SEC:
                    context.setCurrentExpireAtMillis(lengthDecoder.readLength().getValue() * 1000);
                    break;

                case RdbTokenType.VALUE_TYPE:
                    ValueReader reader = getValueReader(token.getValueType());
                    String key = stringDecoder.readString();
                    String value = reader.readValue();
                    ParsedEntry entry = new ParsedEntry(
                            context.getCurrentDbIndex(),
                            key,
                            value,
                            context.getCurrentExpireAtMillis());

                    handler.handle(entry);
                    context.setCurrentExpireAtMillis(-1);
                    break;

                case RdbTokenType.EOF:
                    return;

                case RdbTokenType.RESIZE_DB:
                    lengthDecoder.readLength();
                    lengthDecoder.readLength();
                    break;

                case RdbTokenType.AUX:
                     stringDecoder.readString();
                     stringDecoder.readString();
                     break;

                default:
                    break;
            }
        }
    }

    private ValueReader getValueReader(int valueType) {
        for (ValueReader reader : valueReaders) {
            if (reader.supports(valueType)) {
                return reader;
            }
        }
        throw new IllegalStateException("Unsupported value type: " + valueType);

    }

    private void readHeader() throws Exception {
        byte[] header = input.readBytes(9);
        String magic = new String(header, 0, 5, java.nio.charset.StandardCharsets.UTF_8);
        String versionStr = new String(header, 5, 4, java.nio.charset.StandardCharsets.UTF_8);

        if (!"REDIS".equals(magic)) {
            throw new IllegalStateException("Invalid RDB file: incorrect magic string");
        }

        try {
            int version = Integer.parseInt(versionStr);
            if (version < 1 || version > 12) {
                throw new IllegalStateException("Unsupported RDB version: " + version);
            }

        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid RDB file: version is not a number");
        }
    }
}
