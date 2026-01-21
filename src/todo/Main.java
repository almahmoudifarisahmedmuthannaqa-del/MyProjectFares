package todo;

import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final String SAVE_FILE = "tasks.dat";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TaskManager mgr = new TaskManager();

        // تحميل تلقائي
        try {
            mgr.loadFromFile(SAVE_FILE);
        } catch (Exception ignored) {}

        while (true) {
            System.out.println("\n==== Task Manager (Java) ====");
            System.out.println("1) Add task");
            System.out.println("2) Edit task");
            System.out.println("3) Delete task");
            System.out.println("4) Mark done");
            System.out.println("5) Show next task");
            System.out.println("6) Search (title/tag)");
            System.out.println("7) List all");
            System.out.println("8) Undo");
            System.out.println("9) Redo");
            System.out.println("10) Save");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> add(sc, mgr);
                    case "2" -> edit(sc, mgr);
                    case "3" -> del(sc, mgr);
                    case "4" -> done(sc, mgr);
                    case "5" -> next(mgr);
                    case "6" -> search(sc, mgr);
                    case "7" -> list(mgr);
                    case "8" -> System.out.println(mgr.undo() ? "Undo OK" : "Nothing to undo");
                    case "9" -> System.out.println(mgr.redo() ? "Redo OK" : "Nothing to redo");
                    case "10" -> save(mgr);
                    case "0" -> {
                        save(mgr);
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void add(Scanner sc, TaskManager mgr) {
        System.out.print("Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Description: ");
        String desc = sc.nextLine().trim();

        System.out.print("Priority (1-5): ");
        int p = Integer.parseInt(sc.nextLine().trim());

        LocalDate due = readDate(sc, "Due date (YYYY-MM-DD) or empty: ");

        Set<String> tags = readTags(sc);

        Task t = mgr.addTask(title, desc, p, due, tags);
        System.out.println("Added.\n" + t);
    }

    private static void edit(Scanner sc, TaskManager mgr) {
        System.out.print("Task ID: ");
        String id = sc.nextLine().trim();

        Task existing = mgr.getById(id);
        if (existing == null) {
            System.out.println("Not found.");
            return;
        }
        System.out.println("Current:\n" + existing);

        System.out.print("New title (empty keep): ");
        String title = sc.nextLine();
        if (title.isBlank()) title = null;

        System.out.print("New description (empty keep): ");
        String desc = sc.nextLine();
        if (desc.isBlank()) desc = null;

        System.out.print("New priority 1-5 (empty keep): ");
        String pr = sc.nextLine().trim();
        Integer p = pr.isBlank() ? null : Integer.parseInt(pr);

        System.out.print("New due date (YYYY-MM-DD), '-' to clear, empty keep: ");
        String dueIn = sc.nextLine().trim();
        LocalDate due = null;
        boolean dueProvided = true;
        if (dueIn.isBlank()) dueProvided = false;
        else if (dueIn.equals("-")) due = null;
        else due = LocalDate.parse(dueIn);

        System.out.print("New status (TODO/DOING/DONE) empty keep: ");
        String st = sc.nextLine().trim();
        TaskStatus status = st.isBlank() ? null : TaskStatus.valueOf(st.toUpperCase(Locale.ROOT));

        System.out.print("New tags comma-separated (empty keep): ");
        String tagsLine = sc.nextLine();
        Set<String> tags = null;
        if (!tagsLine.isBlank()) {
            tags = parseTags(tagsLine);
        }

        // إذا لم يزوّد due أبداً نتركه كما هو
        LocalDate dueToSet = dueProvided ? due : existing.getDueDate();

        boolean ok = mgr.editTask(id, title, desc, p, dueToSet, status, tags);
        System.out.println(ok ? "Edited." : "Failed.");
        System.out.println("Now:\n" + mgr.getById(id));
    }

    private static void del(Scanner sc, TaskManager mgr) {
        System.out.print("Task ID: ");
        String id = sc.nextLine().trim();
        System.out.println(mgr.deleteTask(id) ? "Deleted." : "Not found.");
    }

    private static void done(Scanner sc, TaskManager mgr) {
        System.out.print("Task ID: ");
        String id = sc.nextLine().trim();
        System.out.println(mgr.markDone(id) ? "Marked DONE." : "Not found.");
    }

    private static void next(TaskManager mgr) {
        Task t = mgr.getNextTask();
        if (t == null) System.out.println("No pending tasks.");
        else System.out.println("Next task:\n" + t);
    }

    private static void search(Scanner sc, TaskManager mgr) {
        System.out.print("Search query (title/tag): ");
        String q = sc.nextLine().trim();
        List<Task> res = mgr.search(q);
        if (res.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        System.out.println("Results (" + res.size() + "):");
        for (Task t : res) {
            System.out.println("--------------------------------");
            System.out.println(t);
        }
    }

    private static void list(TaskManager mgr) {
        List<Task> all = mgr.listAll();
        if (all.isEmpty()) {
            System.out.println("No tasks.");
            return;
        }
        System.out.println("All tasks (" + all.size() + "):");
        for (Task t : all) {
            System.out.println("--------------------------------");
            System.out.println(t);
        }
    }

    private static void save(TaskManager mgr) {
        try {
            mgr.saveToFile(SAVE_FILE);
            System.out.println("Saved to " + SAVE_FILE);
        } catch (Exception e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    private static LocalDate readDate(Scanner sc, String prompt) {
        System.out.print(prompt);
        String in = sc.nextLine().trim();
        if (in.isBlank()) return null;
        return LocalDate.parse(in);
    }

    private static Set<String> readTags(Scanner sc) {
        System.out.print("Tags (comma-separated) or empty: ");
        String line = sc.nextLine();
        if (line.isBlank()) return new HashSet<>();
        return parseTags(line);
    }

    private static Set<String> parseTags(String line) {
        Set<String> tags = new HashSet<>();
        for (String s : line.split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) tags.add(t);
        }
        return tags;
    }
}
