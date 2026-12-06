package org.example;

import org.example.visitor.ABCAnalyser.Counts;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

record MetricsReport(Set<String> names, Map<String, Integer> depths, Map<String, Integer> fields,
                     Map<String, Integer> overrides, Map<String, Counts> abc) {

    void print() {
        for (String name : names) {
            Counts counts = abc.get(name);
            System.out.printf("%s: глубина=%s, поля=%s, переопределения=%s, A=%d, B=%d, C=%d, ABC=%.6f%n",
                    name, depths.get(name), fields.get(name), overrides.get(name),
                    counts.a(), counts.b(), counts.c(), counts.abc());
        }
        Counts total = totalAbc();
        System.out.printf("Максимальная глубина наследования: %d%n", maxDepth());
        System.out.printf("Средняя глубина наследования: %f%n", average(depths));
        System.out.printf("Среднее количество полей в классе: %f%n", average(fields));
        System.out.printf("Среднее количество переопределённых методов: %f%n", average(overrides));
        System.out.printf("Весь JAR: A=%d, B=%d, C=%d, ABC=%.6f%n", total.a(), total.b(), total.c(), total.abc());
    }

    String toJson() {
        StringJoiner classes = new StringJoiner(",\n");
        for (String name : names) {
            classes.add("    {\"name\": " + quote(name) + ", \"inheritanceDepth\": " + depths.get(name)
                    + ", \"fieldCount\": " + fields.get(name) + ", \"overrideCount\": " + overrides.get(name)
                    + ", \"abc\": " + abcJson(abc.get(name)) + "}");
        }
        return String.format(Locale.ROOT, """
                {
                  "summary": {
                    "classCount": %d,
                    "maxInheritanceDepth": %d,
                    "averageInheritanceDepth": %s,
                    "averageFields": %s,
                    "averageOverrides": %s,
                    "abc": %s
                  },
                  "classes": [
                %s
                  ]
                }
                """, depths.size(), maxDepth(), average(depths), average(fields),
                average(overrides), abcJson(totalAbc()), classes);
    }

    private int maxDepth() {
        return depths.values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    private static double average(Map<String, Integer> values) {
        return values.values().stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    private Counts totalAbc() {
        long a = 0;
        long b = 0;
        long c = 0;
        for (Counts counts : abc.values()) {
            a += counts.a();
            b += counts.b();
            c += counts.c();
        }
        return new Counts(a, b, c);
    }

    private static String abcJson(Counts counts) {
        return String.format(Locale.ROOT, "{\"a\": %d, \"b\": %d, \"c\": %d, \"value\": %s}",
                counts.a(), counts.b(), counts.c(), counts.abc());
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"', '\\' -> json.append('\\').append(character);
                default -> {
                    if (character < 0x20 || Character.isSurrogate(character)) {
                        json.append("\\u%04x".formatted((int) character));
                    } else {
                        json.append(character);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
