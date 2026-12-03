package atf.governance.maven;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Properties;

/** Isolated Maven launcher. Paths and arguments travel as UTF-8 data, including on Windows. */
public final class MavenAuditBootstrap {
    private MavenAuditBootstrap() { }

    public static Properties read(Path file) throws IOException {
        var values = new Properties();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { values.load(reader); }
        return values;
    }

    /** Writes the input and the one standalone bootstrap class into a new, caller-owned phase. Returns the real boot JAR. */
    public static Path prepare(Path home, Path project, Path scratch, Path phase, List<String> arguments) throws IOException {
        List<Path> candidates;
        try (var files = Files.list(home.resolve("boot"))) {
            candidates = files.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().matches("plexus-classworlds-[0-9.]+\\.jar")).toList();
        }
        if (candidates.size() != 1) throw new IOException("QUALITY-MAVEN: use one Maven installation with its Classworlds boot JAR");
        Path boot = candidates.getFirst();
        Files.createDirectories(scratch);
        var values = new Properties();
        values.setProperty("maven.home", home.toString());
        values.setProperty("classworlds.conf", home.resolve("bin/m2.conf").toString());
        values.setProperty("maven.multiModuleProjectDirectory", project.toString());
        values.setProperty("java.io.tmpdir", scratch.toString());
        values.setProperty("boot.jar", boot.toString());
        values.setProperty("argument.count", Integer.toString(arguments.size()));
        for (int i = 0; i < arguments.size(); i++) values.setProperty("argument." + i, arguments.get(i));
        Path classFile = phase.resolve("bootstrap").resolve(MavenAuditBootstrap.class.getName().replace('.', '/') + ".class");
        Files.createDirectories(classFile.getParent());
        try (var bytes = MavenAuditBootstrap.class.getResourceAsStream("MavenAuditBootstrap.class")) {
            if (bytes == null) throw new IOException("QUALITY-RUNNER: missing bootstrap class in the selected Governance Kit");
            Files.copy(bytes, classFile);
        }
        Path config = phase.resolve("maven.properties");
        boolean created = false;
        try (var stream = Files.newOutputStream(config, StandardOpenOption.CREATE_NEW);
             var writer = new java.io.OutputStreamWriter(stream, StandardCharsets.UTF_8)) {
            created = true;
            values.store(writer, "Maven audit inputs encoded as UTF-8");
        } catch (IOException failure) {
            Files.deleteIfExists(classFile);
            if (created) Files.deleteIfExists(config);
            throw failure;
        }
        return boot;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Expected one UTF-8 Maven properties file");
        var values = read(Path.of(args[0]));
        for (String key : List.of("maven.home", "classworlds.conf", "maven.multiModuleProjectDirectory", "java.io.tmpdir"))
            System.setProperty(key, values.getProperty(key));
        int count = Integer.parseInt(values.getProperty("argument.count"));
        String[] arguments = new String[count];
        for (int i = 0; i < count; i++) arguments[i] = values.getProperty("argument." + i);
        URL boot = Path.of(values.getProperty("boot.jar")).toUri().toURL();
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        try (var loader = new URLClassLoader(new URL[]{boot}, ClassLoader.getSystemClassLoader())) {
            Thread.currentThread().setContextClassLoader(loader);
            Class.forName("org.codehaus.plexus.classworlds.launcher.Launcher", true, loader)
                    .getMethod("main", String[].class).invoke(null, (Object) arguments);
        } finally { Thread.currentThread().setContextClassLoader(previous); }
    }
}
