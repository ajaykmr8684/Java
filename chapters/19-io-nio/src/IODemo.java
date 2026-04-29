// =============================================================================
// Chapter 19 - I/O & NIO
// =============================================================================
// Run: javac IODemo.java && java IODemo
// =============================================================================

import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;
import java.util.stream.*;

public class IODemo {

    static final Path TEMP_DIR  = Path.of(System.getProperty("java.io.tmpdir"), "java-io-demo");
    static final Path TEST_FILE = TEMP_DIR.resolve("test.txt");
    static final Path CSV_FILE  = TEMP_DIR.resolve("data.csv");
    static final Path COPY_FILE = TEMP_DIR.resolve("copy.txt");

    public static void main(String[] args) throws Exception {
        System.out.println("=== Chapter 19: I/O & NIO ===\n");

        Files.createDirectories(TEMP_DIR);

        demonstrateClassicIO();
        demonstrateNIO2();
        demonstrateChannelIO();
        demonstrateSerialisation();
        demonstrateInMemoryIO();
        runChallenges();

        // cleanup
        Files.walk(TEMP_DIR)
             .sorted(Comparator.reverseOrder())
             .forEach(p -> { try { Files.delete(p); } catch (IOException ignore) {} });
    }

    // -------------------------------------------------------------------------
    static void demonstrateClassicIO() throws Exception {
        System.out.println("--- Classic java.io ---");

        // Write with BufferedWriter
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(TEST_FILE.toFile()), StandardCharsets.UTF_8))) {
            bw.write("Hello, Java I/O!\n");
            bw.write("Line 2 — buffered write\n");
            bw.write("Line 3 — always specify charset!\n");
        }

        // Read with BufferedReader
        System.out.println("  Reading with BufferedReader:");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(TEST_FILE.toFile()), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("    " + line);
            }
        }

        // Append with FileWriter
        try (PrintWriter pw = new PrintWriter(new FileWriter(TEST_FILE.toFile(), true))) {
            pw.println("Appended line 4");
        }

        System.out.printf("  File size: %d bytes%n%n", TEST_FILE.toFile().length());
    }

    // -------------------------------------------------------------------------
    static void demonstrateNIO2() throws Exception {
        System.out.println("--- NIO.2 Path & Files API ---");

        // Write
        Files.writeString(TEST_FILE, "NIO.2 content\nLine 2\nLine 3\n",
            StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);

        // Read all lines
        List<String> lines = Files.readAllLines(TEST_FILE, StandardCharsets.UTF_8);
        System.out.println("  readAllLines: " + lines);

        // Stream-based reading (lazy — good for large files)
        System.out.println("  Files.lines (lazy):");
        try (Stream<String> stream = Files.lines(TEST_FILE, StandardCharsets.UTF_8)) {
            stream.map(String::toUpperCase).forEach(l -> System.out.println("    " + l));
        }

        // File attributes
        BasicFileAttributes attr = Files.readAttributes(TEST_FILE, BasicFileAttributes.class);
        System.out.println("  Size:     " + attr.size() + " bytes");
        System.out.println("  Created:  " + attr.creationTime());
        System.out.println("  Modified: " + attr.lastModifiedTime());

        // Copy & move
        Files.copy(TEST_FILE, COPY_FILE, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("  Copied to: " + COPY_FILE);

        // Walk directory
        System.out.println("  Walk temp dir:");
        try (Stream<Path> walk = Files.walk(TEMP_DIR, 1)) {
            walk.forEach(p -> System.out.println("    " + p.getFileName()));
        }

        // Glob pattern matching
        System.out.println("  Glob *.txt:");
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(TEMP_DIR, "*.txt")) {
            ds.forEach(p -> System.out.println("    " + p.getFileName()));
        }
        System.out.println();
    }

    // -------------------------------------------------------------------------
    static void demonstrateChannelIO() throws Exception {
        System.out.println("--- NIO FileChannel ---");

        // Write via FileChannel + ByteBuffer
        Path chanFile = TEMP_DIR.resolve("channel.bin");
        try (FileChannel fc = FileChannel.open(chanFile,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            ByteBuffer buf = ByteBuffer.allocate(64);
            buf.put("NIO Channel Data\n".getBytes(StandardCharsets.UTF_8));
            buf.flip();      // position=0, limit=written bytes
            fc.write(buf);
        }

        // Read via FileChannel
        try (FileChannel fc = FileChannel.open(chanFile, StandardOpenOption.READ)) {
            ByteBuffer buf = ByteBuffer.allocate(128);
            int bytesRead;
            StringBuilder sb = new StringBuilder();
            while ((bytesRead = fc.read(buf)) != -1) {
                buf.flip();
                byte[] bytes = new byte[buf.remaining()];
                buf.get(bytes);
                sb.append(new String(bytes, StandardCharsets.UTF_8));
                buf.clear();
            }
            System.out.println("  Channel read: " + sb.toString().trim());
        }

        // transferTo — zero-copy file copy
        Path srcFile = TEST_FILE;
        Path dstFile = TEMP_DIR.resolve("transferred.txt");
        try (FileChannel src = FileChannel.open(srcFile, StandardOpenOption.READ);
             FileChannel dst = FileChannel.open(dstFile,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            long transferred = src.transferTo(0, src.size(), dst);
            System.out.println("  transferTo bytes: " + transferred);
        }

        // ByteBuffer positions demo
        System.out.println("  ByteBuffer mechanics:");
        ByteBuffer b = ByteBuffer.allocate(10);
        b.put((byte) 65); b.put((byte) 66); b.put((byte) 67); // ABC
        System.out.printf("    after put:  pos=%d lim=%d cap=%d%n",
            b.position(), b.limit(), b.capacity());
        b.flip();
        System.out.printf("    after flip: pos=%d lim=%d cap=%d%n",
            b.position(), b.limit(), b.capacity());
        byte[] result = new byte[b.remaining()];
        b.get(result);
        System.out.println("    read: " + new String(result));
        b.clear();
        System.out.printf("    after clear: pos=%d lim=%d%n%n",
            b.position(), b.limit());
    }

    // -------------------------------------------------------------------------
    static class Person implements Serializable {
        @Serial private static final long serialVersionUID = 1L;
        final String name;
        final int age;
        transient String password; // NOT serialized

        Person(String name, int age, String password) {
            this.name = name; this.age = age; this.password = password;
        }
        @Override public String toString() {
            return "Person{name=" + name + ", age=" + age + ", password=" + password + "}";
        }
    }

    static void demonstrateSerialisation() throws Exception {
        System.out.println("--- Serialization ---");
        Path serFile = TEMP_DIR.resolve("person.ser");
        Person original = new Person("Alice", 30, "secret123");
        System.out.println("  Original: " + original);

        // Serialize
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(serFile.toFile())))) {
            oos.writeObject(original);
        }
        System.out.println("  Serialized to " + serFile.getFileName());

        // Deserialize
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(serFile.toFile())))) {
            Person loaded = (Person) ois.readObject();
            System.out.println("  Deserialized: " + loaded);
            System.out.println("  password (transient) is: " + loaded.password + " (null — not serialized)\n");
        }
    }

    // -------------------------------------------------------------------------
    static void demonstrateInMemoryIO() throws Exception {
        System.out.println("--- In-Memory Streams (ByteArrayOutputStream) ---");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeInt(42);
            dos.writeDouble(3.14);
            dos.writeUTF("hello");
        }
        byte[] bytes = baos.toByteArray();
        System.out.println("  Written " + bytes.length + " bytes to memory");

        try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(bytes))) {
            System.out.println("  Read back: int=" + dis.readInt()
                + " double=" + dis.readDouble()
                + " string=" + dis.readUTF() + "\n");
        }
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() throws Exception {
        System.out.println("=== Challenges ===\n");

        // Challenge 1: Write + Read CSV
        System.out.println("Challenge #1: CSV Read/Parse");
        String csvContent = "name,dept,salary\nAlice,Engineering,95000\nBob,Marketing,70000\nCarol,Engineering,85000\n";
        Files.writeString(CSV_FILE, csvContent, StandardCharsets.UTF_8);

        try (Stream<String> lines = Files.lines(CSV_FILE)) {
            lines.skip(1)
                 .map(l -> l.split(","))
                 .filter(p -> p[1].equals("Engineering"))
                 .forEach(p -> System.out.printf("  %-8s %s%n", p[0], p[2]));
        }

        // Challenge 2: Word frequency in a file
        System.out.println("\nChallenge #2: Word Frequency");
        String textContent = "the quick brown fox jumps over the lazy dog the fox runs";
        Path textFile = TEMP_DIR.resolve("text.txt");
        Files.writeString(textFile, textContent);

        try (Stream<String> lines = Files.lines(textFile)) {
            lines.flatMap(l -> Arrays.stream(l.split("\\s+")))
                 .collect(java.util.stream.Collectors.groupingBy(
                     w -> w, java.util.stream.Collectors.counting()))
                 .entrySet().stream()
                 .filter(e -> e.getValue() > 1)
                 .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                 .forEach(e -> System.out.println("  " + e.getKey() + ": " + e.getValue()));
        }

        // Challenge 3: File copy benchmark
        System.out.println("\nChallenge #3: Copy Benchmark (Files.copy vs manual buffered)");
        byte[] data = new byte[5 * 1024 * 1024]; // 5 MB
        new Random().nextBytes(data);
        Path bigSrc = TEMP_DIR.resolve("big.bin");
        Path bigDst1 = TEMP_DIR.resolve("big-files-copy.bin");
        Path bigDst2 = TEMP_DIR.resolve("big-manual-copy.bin");
        Files.write(bigSrc, data);

        long t1 = System.nanoTime();
        Files.copy(bigSrc, bigDst1, StandardCopyOption.REPLACE_EXISTING);
        long filesTime = System.nanoTime() - t1;

        long t2 = System.nanoTime();
        try (InputStream is = new BufferedInputStream(new FileInputStream(bigSrc.toFile()), 65536);
             OutputStream os = new BufferedOutputStream(new FileOutputStream(bigDst2.toFile()), 65536)) {
            is.transferTo(os);
        }
        long manualTime = System.nanoTime() - t2;

        System.out.printf("  Files.copy:  %.1f ms%n", filesTime / 1e6);
        System.out.printf("  Manual buf:  %.1f ms%n", manualTime / 1e6);
        System.out.println("  (Files.copy uses OS-level optimizations on most platforms)");
    }
}
