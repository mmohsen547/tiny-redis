# Tiny Redis

Tiny Redis is a lightweight Redis-compatible server implemented from scratch in Java. It was built to explore networking, protocol design, persistence, and distributed systems concepts.


## Features

- Networking
  - TCP server listening on a configurable port (`--port`, default `6379`)
  - One thread per client connection
- RESP support
  - Parses RESP arrays of bulk strings for incoming commands
  - Encodes simple strings, bulk strings, arrays, null bulk strings, and errors in RESP
- Implemented commands
  - `PING`
  - `ECHO <message>`
  - `SET <key> <value>`
  - `SET <key> <value> EX <seconds>`
  - `SET <key> <value> PX <milliseconds>`
  - `GET <key>`
  - `KEYS <pattern>`
  - `CONFIG GET dir`
  - `CONFIG GET dbfilename`
  - `INFO replication`
  - `REPLCONF listening-port <port>`
  - `REPLCONF capa psync2`
  - `PSYNC ? -1`
- Persistence
  - Loads data from an RDB file at startup using `--dir` and `--dbfilename`
  - Supports string values from the RDB parser
  - Restores expiration metadata for loaded entries
- Replication-related behavior
  - Can start in replica mode with `--replicaof "<host> <port>"`
  - Performs an initial master handshake (`PING`, `REPLCONF`, `PSYNC`)
  - Responds to replication handshake commands when running as a master

## How It Works

The server accepts a client connection, reads a RESP command, parses it into arguments, executes the command against the in-memory store, and writes a RESP-encoded response back to the client.

Each client is handled in its own thread. On startup, the server attempts to load keys from the configured RDB file before accepting connections. The code also includes basic replication handshake support, but not full master-replica synchronization or command propagation.

## Requirements

- Java 21
- Maven

## Getting Started

Clone the repository:

```sh
git clone git@github.com:mmohsen547/tiny-redis.git
cd tiny-redis
```

Build the project with Maven:

```sh
mvn -B package -Ddir=target/dist
```

Run the server:

```sh
java -jar target/dist/codecrafters-redis.jar
```

Run on a different port:

```sh
java -jar target/dist/codecrafters-redis.jar --port 6380
```

Run with an RDB file location:

```sh
java -jar target/dist/codecrafters-redis.jar --dir . --dbfilename dump.rdb
```

Start in replica mode:

```sh
java -jar target/dist/codecrafters-redis.jar --port 6381 --replicaof "127.0.0.1 6379"
```

## Acknowledgments

This project was developed through the CodeCrafters Redis challenge, which guides participants through building a Redis-compatible server from scratch.
