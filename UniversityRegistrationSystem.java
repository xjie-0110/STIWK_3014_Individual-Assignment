import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

public class UniversityRegistrationSystem {

    static ConcurrentHashMap<String, String> records = new ConcurrentHashMap<>();

    static String[] courses = {"CS101", "CS102", "CS103", "CS104", "CS105"};

    public static void main(String[] args) {
        task1();
        task2();
        task3();
        task4();
        task5();
    }

    // ============================================================
    // TASK 1: Concurrent List (CopyOnWriteArrayList)
    // ============================================================
    static void task1() {
        System.out.println("========== TASK 1: CONCURRENT LIST ==========");

        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();

        for (int i = 0; i < 55; i++) {
            list.add(courses[i % courses.length]);
        }

        System.out.println("All registration records:");
        System.out.println(list);

        System.out.println("Total registration requests: " + list.size());

        System.out.println("Does CS103 exist? " + list.contains("CS103"));
        System.out.println("Does CS999 exist? " + list.contains("CS999"));

        System.out.println("Record at index 10: " + list.get(10));
        System.out.println();
    }

    // ============================================================
    // TASK 2: Concurrent Set (CopyOnWriteArraySet)
    // ============================================================
    static void task2() {
        System.out.println("========== TASK 2: CONCURRENT SET ==========");

        CopyOnWriteArraySet<String> set = new CopyOnWriteArraySet<>();

        set.add("CS101");
        set.add("CS102");
        set.add("CS103");
        set.add("CS104");

        System.out.println("Add CS101 again: " + set.add("CS101"));
        System.out.println("Add CS103 again: " + set.add("CS103"));
        System.out.println("Unique course codes: " + set);
        System.out.println("Does CS102 exist? " + set.contains("CS102"));

        set.remove("CS102");
        System.out.println("After removing CS102: " + set);
        System.out.println("Size: " + set.size());
        System.out.println();
    }

    // ============================================================
    // TASK 3: Concurrent Map (ConcurrentHashMap)
    // ============================================================
    static void task3() {
        System.out.println("========== TASK 3: CONCURRENT MAP ==========");

        for (int i = 1; i <= 60; i++) {
            String studentId = String.format("S%03d", i);
            records.put(studentId, courses[i % courses.length]);
        }
        System.out.println("Records added: " + records.size());

        System.out.println("Course of S001: " + records.get("S001"));

        records.replace("S001", "CS105");
        System.out.println("Course of S001 after update: " + records.get("S001"));

        records.put("S002", "CS101");
        records.put("S002", "CS102");
        System.out.println("S002 inserted twice, current value: " + records.get("S002"));

        System.out.println("Does S010 exist? " + records.containsKey("S010"));
        System.out.println("Does S999 exist? " + records.containsKey("S999"));

        records.remove("S010");
        System.out.println("After removing S010, exists? " + records.containsKey("S010"));

        System.out.println("All registrations:");
        for (Map.Entry<String, String> entry : records.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
        System.out.println("Total registrations: " + records.size());
        System.out.println();
    }

    // ============================================================
    // TASK 4: Concurrent Queue (ConcurrentLinkedQueue)
    // ============================================================
    static void task4() {
        System.out.println("========== TASK 4: CONCURRENT QUEUE ==========");

        ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();

        queue.offer("S001");
        queue.offer("S002");
        queue.offer("S003");
        queue.offer("S004");
        queue.offer("S005");

        System.out.println("First request waiting: " + queue.peek());

        String request;
        while ((request = queue.poll()) != null) {
            System.out.println("Processing " + request);
        }

        System.out.println("Is queue empty? " + queue.isEmpty());
        System.out.println();
    }

    // ============================================================
    // TASK 5: Parallel Stream Analysis (uses the data from Task 3)
    // ============================================================
    static void task5() {
        System.out.println("========== TASK 5: PARALLEL STREAM ANALYSIS ==========");

        long total = records.values()
                .parallelStream()
                .filter(course -> course.equals("CS101"))
                .count();
        System.out.println("Total students in CS101: " + total);

        ConcurrentMap<String, Long> totals = records.values()
                .parallelStream()
                .collect(Collectors.groupingByConcurrent(
                        course -> course,
                        Collectors.counting()));
        System.out.println("Students per course: " + totals);

        totals.entrySet().stream()
                .max(Map.Entry.<String, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .ifPresent(e -> System.out.println(
                        "Most popular course: " + e.getKey() + " : " + e.getValue()));

        CopyOnWriteArraySet<String> threadNames = new CopyOnWriteArraySet<>();
        System.out.println("Thread names during parallel processing:");
        records.entrySet().parallelStream().forEach(e -> {
            String name = Thread.currentThread().getName();
            threadNames.add(name);
            System.out.println(name + " processing " + e.getKey() + " (" + e.getValue() + ")");
        });
        System.out.println("Different threads used: " + threadNames);

        long sequentialTotal = records.values()
                .stream()
                .filter(course -> course.equals("CS101"))
                .count();
        System.out.println("CS101 using stream() = " + sequentialTotal
                + ", using parallelStream() = " + total);
    }
}