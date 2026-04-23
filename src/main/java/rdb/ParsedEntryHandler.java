package rdb;

import rdb.model.ParsedEntry;

public interface ParsedEntryHandler {
    void handle(ParsedEntry entry) throws Exception;
}


