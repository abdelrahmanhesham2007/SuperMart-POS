import javax.tools.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Compiler {
    public static void main(String[] args) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) { System.err.println("No compiler found"); System.exit(1); }
        List<File> files = new ArrayList<>();
        Files.walk(Paths.get("src")).filter(p -> p.toString().endsWith(".java")).forEach(p -> files.add(p.toFile()));
        System.out.println("Compiling " + files.size() + " files...");
        new File("out").mkdirs();
        StandardJavaFileManager fm = compiler.getStandardFileManager(null, null, null);
        DiagnosticCollector<JavaFileObject> diag = new DiagnosticCollector<>();
        boolean ok = compiler.getTask(null, fm, diag, Arrays.asList("-d","out"), null, fm.getJavaFileObjectsFromFiles(files)).call();
        fm.close();
        for (Diagnostic<?> d : diag.getDiagnostics()) if (d.getKind()==Diagnostic.Kind.ERROR) System.out.println("ERROR line "+d.getLineNumber()+": "+d.getMessage(null));
        System.out.println(ok ? "BUILD SUCCESS" : "BUILD FAILED");
        System.exit(ok ? 0 : 1);
    }
}
