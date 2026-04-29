# Chapter 19 — I/O and NIO

---

## ELI5 — Explain Like You're 10

**I/O** (Input/Output) is how Java talks to the outside world — reading files, writing files, talking over the network. Imagine reading a book one letter at a time (classic I/O) vs using a bookmark system where you can read any page directly (NIO/random access).

---

## Background

Java I/O evolved over time:
- **java.io** (Java 1.0): stream-based, blocking I/O
- **java.nio** (Java 1.4): buffers, channels, selectors — non-blocking possible
- **java.nio.file** (Java 7): modern file API (Files, Path)

For most use cases, use `java.nio.file.Files` — it's the modern, convenient API.

---

## Classic I/O — Streams

### Byte Streams (raw bytes):

```java
// InputStream hierarchy:
// InputStream
// ├── FileInputStream
// ├── ByteArrayInputStream
// ├── FilterInputStream
// │   ├── BufferedInputStream  (add buffering)
// │   ├── DataInputStream      (read primitives)
// │   └── GZIPInputStream      (decompress)

// Reading a file (byte stream):
try (InputStream in = new FileInputStream("file.txt");
     BufferedInputStream bin = new BufferedInputStream(in)) {
    int b;
    while ((b = bin.read()) != -1) {
        System.out.print((char) b);
    }
}

// OutputStream hierarchy similar:
try (OutputStream out = new FileOutputStream("output.txt");
     BufferedOutputStream bout = new BufferedOutputStream(out)) {
    bout.write("hello".getBytes());
}
```

### Character Streams (text with encoding):

```java
// Reader hierarchy:
// Reader
// ├── FileReader       (uses default charset — avoid! specify charset)
// ├── StringReader
// ├── InputStreamReader  (byte stream → char stream with specified charset)
// └── BufferedReader     (line reading, buffering)

// Best practice — always specify charset:
try (Reader reader = new InputStreamReader(
        new FileInputStream("file.txt"), StandardCharsets.UTF_8);
     BufferedReader br = new BufferedReader(reader)) {
    String line;
    while ((line = br.readLine()) != null) {
        System.out.println(line);
    }
}

// Writer:
try (Writer writer = new OutputStreamWriter(
        new FileOutputStream("output.txt"), StandardCharsets.UTF_8);
     BufferedWriter bw = new BufferedWriter(writer)) {
    bw.write("Hello, World!");
    bw.newLine();  // platform-appropriate newline
}

// PrintWriter — convenient println:
try (PrintWriter pw = new PrintWriter(new FileWriter("output.txt"))) {
    pw.println("Hello");
    pw.printf("Name: %s, Age: %d%n", name, age);
}
```

### Decorator Pattern in I/O

Java I/O uses the Decorator pattern — wrap streams to add features:
```java
new BufferedReader(          // adds buffering
  new InputStreamReader(     // converts bytes to chars
    new FileInputStream(     // reads raw bytes
      "file.txt"
    ), StandardCharsets.UTF_8))
```

---

## java.nio.file — Modern File API (Java 7+)

The `Files` utility class should be your first choice for file operations:

```java
import java.nio.file.*;
import java.nio.file.attribute.*;

// Path — immutable representation of a file path:
Path path = Path.of("src/main/resources/data.txt");  // Java 11+
Path absolute = path.toAbsolutePath();
Path normalized = path.normalize();  // resolve . and ..
path.getFileName()   // "data.txt"
path.getParent()     // Path for "src/main/resources"
path.getRoot()       // root component or null

// Files utility methods:
// Read:
String content = Files.readString(path, StandardCharsets.UTF_8);  // Java 11+
List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
byte[] bytes = Files.readAllBytes(path);
Stream<String> lineStream = Files.lines(path, StandardCharsets.UTF_8);  // close it!

// Write:
Files.writeString(path, "content", StandardCharsets.UTF_8);  // Java 11+
Files.write(path, bytes);
Files.write(path, lines, StandardCharsets.UTF_8);
// Append:
Files.writeString(path, "more", StandardOpenOption.APPEND);

// Create:
Files.createFile(path);         // create file (throws if exists)
Files.createDirectory(path);    // create directory
Files.createDirectories(path);  // create full path (like mkdir -p)
Path temp = Files.createTempFile("prefix", ".tmp");

// Copy/Move:
Files.copy(source, dest);
Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
Files.copy(source, dest, StandardCopyOption.COPY_ATTRIBUTES);
Files.move(source, dest, StandardCopyOption.ATOMIC_MOVE);

// Delete:
Files.delete(path);                    // throws if not exists
Files.deleteIfExists(path);            // no exception if not exists

// Check:
Files.exists(path)
Files.isDirectory(path)
Files.isRegularFile(path)
Files.isReadable(path)
Files.size(path)                       // size in bytes
Files.getLastModifiedTime(path)

// Walk directory tree:
try (Stream<Path> walk = Files.walk(startDir)) {
    walk.filter(Files::isRegularFile)
        .filter(p -> p.toString().endsWith(".java"))
        .forEach(System.out::println);
}

// List directory contents (one level):
try (Stream<Path> entries = Files.list(dir)) {
    entries.forEach(System.out::println);
}

// Glob matching:
try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.java")) {
    for (Path entry : stream) {
        System.out.println(entry);
    }
}
```

### Watch Service — File System Events

```java
WatchService watcher = FileSystems.getDefault().newWatchService();
Path dir = Path.of("/tmp");
dir.register(watcher,
    StandardWatchEventKinds.ENTRY_CREATE,
    StandardWatchEventKinds.ENTRY_MODIFY,
    StandardWatchEventKinds.ENTRY_DELETE);

while (true) {
    WatchKey key = watcher.take();  // blocks until event
    for (WatchEvent<?> event : key.pollEvents()) {
        Path changed = (Path) event.context();
        System.out.println(event.kind() + ": " + changed);
    }
    key.reset();  // must reset to receive further events!
}
```

---

## NIO — Buffers and Channels

NIO uses **Buffers** (data containers) and **Channels** (bidirectional I/O endpoints).

```java
// Buffer — like a byte array with position/limit/capacity:
ByteBuffer buf = ByteBuffer.allocate(1024);  // heap buffer
ByteBuffer direct = ByteBuffer.allocateDirect(1024);  // off-heap, faster for I/O

// Buffer positions:
// capacity: total size
// limit: end of data/writable area
// position: current read/write point

// Write mode:
buf.put((byte) 65);  // write 'A'; position advances

// Flip — switch write mode to read mode:
buf.flip();  // limit = position; position = 0

// Read mode:
while (buf.hasRemaining()) {
    byte b = buf.get();  // read and advance position
}

// Clear — reset for writing again:
buf.clear();  // position = 0, limit = capacity

// FileChannel — for file I/O:
try (FileChannel channel = FileChannel.open(
        Path.of("file.txt"),
        StandardOpenOption.READ)) {
    ByteBuffer buffer = ByteBuffer.allocate(4096);
    while (channel.read(buffer) != -1) {
        buffer.flip();
        // process buffer
        buffer.clear();
    }
}

// Memory-mapped file — efficient for large files:
try (FileChannel fc = new RandomAccessFile("large.dat", "rw").getChannel()) {
    MappedByteBuffer mbb = fc.map(FileChannel.MapMode.READ_WRITE, 0, fc.size());
    // Direct access to file content in memory
    mbb.put(0, (byte) 42);  // writes directly to file!
}
```

---

## Serialization

```java
// Make class serializable:
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;  // version control
    private String name;
    private transient int age;  // transient — NOT serialized
    private static int count;   // static — NOT serialized
}

// Serialize:
try (ObjectOutputStream oos = new ObjectOutputStream(
        new FileOutputStream("person.ser"))) {
    oos.writeObject(new Person("Alice", 30));
}

// Deserialize:
try (ObjectInputStream ois = new ObjectInputStream(
        new FileInputStream("person.ser"))) {
    Person p = (Person) ois.readObject();
}
```

**Serialization warnings:**
- Security: malicious serialized data can execute arbitrary code. Use Java 17+ serial filters or avoid Java serialization entirely.
- Versioning: changing `serialVersionUID` or class structure breaks compatibility.
- Alternative: JSON (Jackson, Gson), Protocol Buffers, Avro — safer and more portable.

---

## Interview Questions

### Basic

**Q1: What is the difference between byte streams and character streams?**
Byte streams (`InputStream`/`OutputStream`): read/write raw bytes, for binary data. Character streams (`Reader`/`Writer`): handle text with character encoding (char → bytes conversion). Use `InputStreamReader`/`OutputStreamWriter` to bridge between them, always specifying charset (e.g., `StandardCharsets.UTF_8`).

**Q2: Why use `BufferedReader` instead of `FileReader`?**
`FileReader` reads one character at a time — one system call per character, very slow. `BufferedReader` reads a large buffer (default 8KB) at once, then returns chars from buffer — far fewer system calls. For line-by-line reading: `BufferedReader.readLine()`.

**Q3: What is try-with-resources and why is it important for I/O?**
Java 7+ feature: resources declared in `try()` header are auto-closed when block exits. Critical for I/O because streams must be closed to flush buffers and release OS file handles. Without closing: data may not be written, file handles exhausted.

**Q4: What is `Path` and `Files` in Java 7+?**
`Path` (java.nio.file): immutable, type-safe representation of a file system path (replaces `File`). `Files`: utility class with static methods for file operations (read, write, copy, move, delete, walk, etc.). Use these instead of `java.io.File` for all new code.

**Q5: What is `transient` in serialization?**
Marks a field as NOT to be serialized. Use for: passwords/sensitive data, caches/computed values, non-serializable fields. Transient fields get their default value on deserialization (null for objects, 0 for int, etc.).

### Intermediate

**Q6: What is the difference between `Files.copy()` and `Files.move()`?**
`copy()`: creates a copy, source remains. `move()`: renames/moves, source deleted. `move()` with `ATOMIC_MOVE` option: either succeeds completely or fails completely (no partial state). `copy()` can specify `REPLACE_EXISTING` and `COPY_ATTRIBUTES`.

**Q7: What is a ByteBuffer and the flip() method?**
`ByteBuffer` is an NIO data container with position, limit, capacity. Write mode: write data, position advances. `flip()` switches to read mode: sets limit = current position, resets position to 0. You then read from 0 to limit. Common bug: forgetting to flip before reading.

**Q8: What is a memory-mapped file?**
Maps a file (or portion) directly into the process's virtual address space (`MappedByteBuffer`). Reads/writes go directly to file without read()/write() system calls. Efficient for large file random access. OS manages paging. Used by databases and other high-performance I/O systems.

**Q9: What is `serialVersionUID` and why is it important?**
A version identifier for serialized classes. During deserialization, the stream's version must match the class's version — if different, `InvalidClassException` is thrown. Explicitly declare it to prevent auto-generation (which changes with any class change). Change it intentionally when backward compatibility is intentionally broken.

**Q10: What is the difference between `FileInputStream` and `FileReader`?**
`FileInputStream`: raw byte stream (for binary files, images, etc.). `FileReader`: character stream (for text files), uses default system charset — avoid it! Use `InputStreamReader(new FileInputStream(...), StandardCharsets.UTF_8)` for explicit charset control.

### Advanced / Tricky

**Q11: Why should you avoid `FileReader` and `FileWriter`?**
They use the system default charset (`Charset.defaultCharset()`), which varies by OS/JVM settings. Code that works on your machine (UTF-8 on Mac/Linux) may break on another (Windows-1252 on Windows). Always specify charset explicitly using `InputStreamReader`/`OutputStreamWriter` with `StandardCharsets.UTF_8`.

**Q12: What is the Decorator pattern in java.io?**
`java.io` uses Decorator: stream classes wrap other streams to add features. `BufferedReader` wraps `Reader` to add buffering. `GZIPInputStream` wraps `InputStream` to add decompression. You compose features by nesting: `new BufferedReader(new InputStreamReader(new GZIPInputStream(socket.getInputStream()), UTF_8))`.

**Q13: What are the risks of Java serialization?**
Security: malicious serialized data can trigger gadget chains leading to remote code execution (log4shell-like attacks). Performance: slow and verbose. Tight coupling: serialized form is tied to class structure. Java 9+ added deserialization filters. Modern alternative: JSON (Jackson), Protocol Buffers, or record serialization.

**Q14: How do you read a large file efficiently in Java?**
`Files.lines()` returns a lazy Stream — reads line by line without loading entire file. `BufferedReader.lines()` similar. For binary: `FileChannel` with `ByteBuffer`. For very large files: memory-mapped (`MappedByteBuffer`). Avoid: `Files.readAllLines()` or `Files.readAllBytes()` for files larger than available memory.

**Q15: What is `StandardOpenOption` and what are common options?**
Options for `Files.open()` and channel operations. Common: `READ`, `WRITE`, `APPEND` (add to end), `CREATE` (create if not exists), `CREATE_NEW` (fail if exists), `TRUNCATE_EXISTING` (overwrite), `ATOMIC_MOVE` (for move operations), `SYNC` (force OS sync to disk).

---

## Quick Reference

| Stream Type | Purpose | Example |
|-------------|---------|---------|
| FileInputStream | Read bytes from file | Images, binary |
| FileOutputStream | Write bytes to file | Binary output |
| InputStreamReader | Bytes → chars | Text reading with charset |
| OutputStreamWriter | Chars → bytes | Text writing with charset |
| BufferedReader | Buffered line reading | readLine() |
| BufferedWriter | Buffered writing | newLine() |
| PrintWriter | Formatted output | println(), printf() |

| Files method | Action |
|-------------|--------|
| readString / writeString | Java 11+, whole file |
| readAllLines | List<String> |
| lines() | Stream<String>, lazy |
| readAllBytes / write | byte[] |
| copy / move | File operations |
| walk / list | Directory traversal |
| createDirectories | mkdir -p |
| deleteIfExists | Safe delete |
