package ao.bripotic.teasydoc.core;

import ao.bripotic.teasydoc.annotation.*;

import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Stream;

import static java.util.Comparator.*;

public final class DocumentationGenerator {

    public static void generateFor(File baseDir, File outputDir) throws Exception{

        if (!baseDir.exists()) {
            System.err.println("[Teasydoc] Tests dir not found!");
            return;
        }

        List<Class<?>> annotatedClasses = new ArrayList<>();
        List<File> files = listClassFiles(baseDir);
        String className;

        for (File file : files) {
            className = toClassName(baseDir, file);
            try {
                Class<?> aClass = Class.forName(className);
                if (aClass.isAnnotationPresent(Requirement.class)) {
                    annotatedClasses.add(aClass);
                }
            }catch (Throwable ignored){}
        }

        if (annotatedClasses.isEmpty()) {
            System.err.println("[Teasydoc] None class with @Requirement found!");
            return;
        }

        StringBuilder global = new StringBuilder("# [Teasydoc] Test Documentation Report\n\n");
        Map<String, StringBuilder> byRequirement = new HashMap<>();

        Requirement requirement;
        Scenario scenario;
        TestDetails details;

        for (Class<?> annotatedClass : annotatedClasses) {
            requirement = annotatedClass.getAnnotation(Requirement.class);
            details = annotatedClass.getAnnotation(TestDetails.class);

            String requirementCode = (requirement != null) ? requirement.code() : "UNSPECIFIED";
            byRequirement.putIfAbsent(requirementCode, new StringBuilder());
            StringBuilder doc = byRequirement.get(requirementCode);

            doc.append("## ").append(annotatedClass.getSimpleName()).append("\n\n");

            if (requirement != null) {
                doc.append("## Requirement: ").append(requirement.code()).append("\n")
                        .append(requirement.description()).append("\n\n")
                        .append("**Reference** ").append(requirement.doc().ref())
                        .append(" (v").append(requirement.doc().version()).append(")\n\n");
            }

            if (details != null) {
                doc.append("### Test Details:\n")
                        .append("- Description: ").append(details.description()).append("\n")
                        .append("- Type: ").append(details.type()).append("\n")
                        .append("- Layer: ").append(details.layer()).append("\n")
                        .append("- Started: ").append(details.startedIn()).append("\n")
                        .append("- Ended: ").append(details.endedIn()).append("\n\n");
            }

            doc.append("### Table of Tests\n\n");
            doc.append("| Scenario | Case | Type | Input | Expected Result | Rule(s) |\n");
            doc.append("|----------|------|------|-------|-----------------|---------|\n");

            for (Method method : annotatedClass.getDeclaredMethods()) {
                scenario = method.getAnnotation(Scenario.class);
                if (scenario == null) continue;

                Scenario finalScenario = scenario;
                Stream.of(scenario.cases()).sorted(comparing(Case::code)).forEach(aCase -> {
                    System.out.printf("| %s | %s |\n", finalScenario.code(), aCase.code());
                });

                for (Case aCase : scenario.cases()) {
                    doc.append("| ").append(scenario.code()).append(" - ").append(scenario.title())
                        .append(" | ").append(aCase.code())
                        .append(" | ").append(aCase.type())
                        .append(" | ").append(escapeMarkdown(aCase.input()))
                        .append(" | ").append(escapeMarkdown(aCase.expectedResult()))
                        .append(" | ");

                    if (aCase.rules().length == 0) doc.append("- |\n");
                    else {
                        List<String> ruleTexts = new LinkedList<>();
                        for (Rule rule : aCase.rules()) ruleTexts.add(rule.code());
                        doc.append(String.join(", ", ruleTexts)).append(" |\n");
                    }
                }
            }

            doc.append("\n");

            for (Method method : annotatedClass.getDeclaredMethods()) {
                scenario = method.getAnnotation(Scenario.class);
                if (scenario == null) continue;

                doc.append("### Scenario ").append(scenario.code()).append(": ").append(scenario.title()).append("\n");

                for (Case aCase : scenario.cases()) {
                    doc.append("- **Case ").append(aCase.code()).append("** (").append(aCase.type()).append(")\n")
                            .append(" - Input: ").append(aCase.input()).append("\n")
                            .append(" - Expected: ").append(aCase.expectedResult()).append("\n");

                    for (Rule rule : aCase.rules()) {
                        doc.append(" - Rule: ").append(rule.code())
                                .append(" - ").append(rule.description()).append("\n");
                    }
                    doc.append("\n");
                }
                doc.append("\n");
            }

            doc.append("## Traceability Diagram (Mermaid)\n");
            doc.append("```mermaid\n");
            doc.append("graph TD\n");

            if (requirement != null) {
                doc.append(" ").append(requirement.code()).append("[")
                        .append(requirement.code()).append(" - Requirement]\n");
                for (Method method : annotatedClass.getDeclaredMethods()) {
                    scenario = method.getAnnotation(Scenario.class);
                    if (scenario == null) continue;
                    doc.append(" ").append(requirement.code()).append(" --> ").append(scenario.code()).append("\n");
                    for (Case aCase: scenario.cases()){
                        doc.append(" ").append(scenario.code()).append(" --> ").append(aCase.code()).append("\n");
                        for (Rule rule : aCase.rules()) {
                            doc.append(" ").append(aCase.code()).append(" --> ").append(rule.code()).append("\n");
                        }
                    }
                    doc.append("\n");
                }
                doc.append("```\n");
            }
        }

        if (!outputDir.exists()) {
            boolean created = outputDir.mkdirs();
            if (created) System.out.println("[Teasydoc] Documentation test file created successfully!");
        }

        // Unified document
        File globalFile = new File(outputDir, "test-report.md");
        try(FileWriter writer = new FileWriter("docs/test-report.md", StandardCharsets.UTF_8)) {
            global.append("[Teasydoc] Unified documentation of ")
                    .append(annotatedClasses.size())
                    .append(" test classes.\n\n");

            for (Map.Entry<String, StringBuilder> e : byRequirement.entrySet()) {
                global.append("## ").append(e.getKey()).append("\n\n").append(e.getValue()).append("\n");
            }
            writer.write(global.toString());
        }

        // Individual by requirement
        for (Map.Entry<String, StringBuilder> e : byRequirement.entrySet()) {
            File file = new File(outputDir, e.getKey() + ".md");
            try(FileWriter writer = new FileWriter(file, StandardCharsets.UTF_8)) {
                writer.write("# Requirement " + e.getKey() + " \n\n" + e.getValue());
            }
        }

        System.out.println("[Teasydoc] Documentation(s) generated in: " + outputDir.getAbsolutePath());
    }

    private static String escapeMarkdown(String value) {
        if (value == null || value.isBlank()) return "-";
        return value.replace("|", "\\|").replace("\n", " ");
    }

    private static List<File> listClassFiles(File dir) {
        List<File> list = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files == null) return list;
        for (File file: files) {
            if (file.isDirectory()) list.addAll(listClassFiles(file));
            else if (file.getName().endsWith(".class")) list.add(file);
        }
        return list;
    }

    private static String toClassName(File baseDir, File classFile) {
        String basePath = baseDir.getAbsolutePath();
        String absPath = classFile.getAbsolutePath();
        return absPath.substring(basePath.length()+1)
                .replace(File.separatorChar, '.')
//                .replace("\\.class$", "")
                .replaceAll(".class[$]?", "");
    }
}