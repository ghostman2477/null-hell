package dev.nullhell;

import java.util.List;

/** The highlighted line is replaced as a whole. Only the server reads the verdicts. */
final class Campaign {
    record Patch(String code, boolean correct, String feedback) {}

    record Incident(String title, String topic, String objective, String file,
                    String source, int line, int failureLine, String trace, String hint, List<Patch> patches) {
        public List<String> lines(boolean solved) {
            var lines = new java.util.ArrayList<>(source.lines().toList());
            if (solved) {
                String before = lines.get(line - 1);
                int indent = before.length() - before.stripLeading().length();
                lines.set(line - 1, before.substring(0, indent) + fix().code());
            }
            return lines;
        }

        public Patch fix() {
            return patches.stream().filter(Patch::correct).findFirst().orElseThrow();
        }
    }

    static final List<Incident> LEVELS = List.of(
        new Incident("The missing name", "Core Java",
            "Guest checkout is crashing. Return \"Guest\" for a missing name and trim whitespace from every other name.",
            "Receipt.java", """
            public class Receipt {
                public String displayName(String name) {
                    return name.trim();
                }
            }
            """, 3, 3, "Cannot invoke \"String.trim()\" because \"name\" is null",
            "Which expression checks the reference before calling a method on it?",
            List.of(
                new Patch("return name.isBlank() ? \"Guest\" : name.trim();", false,
                    "isBlank() still needs a String. A guest with a null name would crash here."),
                new Patch("return name == null ? \"Guest\" : name.trim();", true,
                    "The null check runs first. Only a real name reaches trim()."),
                new Patch("return String.valueOf(name).trim();", false,
                    "When name is null, String.valueOf(name) prints the word \"null\" on the receipt. The fallback must be \"Guest\".")
            )),
        new Incident("A hole in the queue", "Java Streams",
            "The alert queue sometimes contains null entries. Return the first non-null address in order, or an empty Optional if none exists.",
            "AlertQueue.java", """
            import java.util.*;

            public class AlertQueue {
                public Optional<String> first(List<String> emails) {
                    return emails.stream()
                        .findFirst();
                }
            }
            """, 6, 6, "The first element passed to Optional.of is null",
            "The list itself exists. Discard missing elements before the terminal operation.",
            List.of(
                new Patch(".filter(Objects::nonNull).findFirst();", true,
                    "Filtering before findFirst() keeps encounter order and naturally returns an empty Optional when all entries are null."),
                new Patch(".findFirst().filter(Objects::nonNull);", false,
                    "Too late. A leading null already causes findFirst() to throw before Optional.filter can run."),
                new Patch(".map(String::trim).findFirst();", false,
                    "A null entry has no trim() method. Mapping it would cause another exception.")
            )),
        new Incident("The silent pager", "Spring Boot",
            "The pager never sends the deployment alert. Mailer is a required Spring bean. Make Spring supply it on startup using constructor injection.",
            "Pager.java", """
            import org.springframework.stereotype.Service;

            @Service
            public class Pager {
                private Mailer mailer;

                public Pager() {}

                public void page() {
                    mailer.send("Deploy failed");
                }
            }
            """, 7, 10, "Cannot invoke \"Mailer.send(String)\" because \"this.mailer\" is null",
            "Spring resolves the parameters of a bean’s sole constructor. Remember to assign the dependency to the field.",
            List.of(
                new Patch("public Pager() { this.mailer = mailer; }", false,
                    "There is no parameter. Both sides point to the same uninitialized field."),
                new Patch("public Pager(Mailer mailer) { mailer = mailer; }", false,
                    "The parameter shadows the field. This assigns the parameter to itself."),
                new Patch("public Pager(Mailer mailer) { this.mailer = mailer; }", true,
                    "Spring supplies the Mailer bean through the only constructor. The assignment stores it on the Pager instance.")
            ))
    );

    private Campaign() {}
}
