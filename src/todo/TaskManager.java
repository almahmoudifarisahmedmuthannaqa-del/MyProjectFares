package todo;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskManager {

    private static class HeapEntry implements Serializable {
        private static final long serialVersionUID = 1L;

        final String taskId;
        final int priority;
        final LocalDate dueDate; // null allowed
        final long version;

        HeapEntry(Task t) {
            this.taskId = t.id;
            this.priority = t.getPriority();
            this.dueDate = t.getDueDate();
            this.version = t.getVersion();
        }
    }

    private final Map<String, Task> tasksById = new HashMap<>();

    // أعلى priority أولاً، ثم dueDate الأقرب (null آخر شيء)
    private final PriorityQueue<HeapEntry> heap = new PriorityQueue<>((a, b) -> {
        if (a.priority != b.priority) return Integer.compare(b.priority, a.priority);
        if (a.dueDate == null && b.dueDate == null) return 0;
        if (a.dueDate == null) return 1;
        if (b.dueDate == null) return -1;
        return a.dueDate.compareTo(b.dueDate);
    });

    private final Deque<todo.FaresAhmedAlmahmoudi> undoStack = new ArrayDeque<>();
    private final Deque<todo.FaresAhmedAlmahmoudi> redoStack = new ArrayDeque<>();

    // ===== عمليات داخلية تستخدمها Actions (بدون تسجيل undo/redo) =====
    void putTaskInternal(Task t) {
        tasksById.put(t.id, t);
        heap.offer(new HeapEntry(t)); // lazy
    }

    void removeTaskInternal(String id) {
        tasksById.remove(id);
        // لا نحذف من heap مباشرة (lazy)
    }

    // ===== API للمستخدم =====
    public Task addTask(String title, String desc, int priority, LocalDate due, Set<String> tags) {
        Task t = new Task(title, desc, clampPriority(priority), due, tags);
        putTaskInternal(t);
        undoStack.push(new AddAction(t));
        redoStack.clear();
        return t;
    }

    public boolean editTask(String id, String newTitle, String newDesc, Integer newPriority,
                            LocalDate newDue, TaskStatus newStatus, Set<String> newTags) {
        Task old = tasksById.get(id);
        if (old == null) return false;

        Task before = old.copy();
        Task updated = old.copy();

        if (newTitle != null) updated.setTitle(newTitle);
        if (newDesc != null) updated.setDescription(newDesc);
        if (newPriority != null) updated.setPriority(clampPriority(newPriority));
        if (newDue != null || (newDue == null)) updated.setDueDate(newDue); // allow null set
        if (newStatus != null) updated.setStatus(newStatus);
        if (newTags != null) updated.setTags(newTags);

        putTaskInternal(updated);
        undoStack.push(new EditAction(before, updated));
        redoStack.clear();
        return true;
    }

    public boolean deleteTask(String id) {
        Task t = tasksById.get(id);
        if (t == null) return false;
        Task snap = t.copy();
        removeTaskInternal(id);
        undoStack.push(new DeleteAction(snap));
        redoStack.clear();
        return true;
    }

    public boolean markDone(String id) {
        Task t = tasksById.get(id);
        if (t == null) return false;

        Task before = t.copy();
        Task after = t.copy();
        after.setStatus(TaskStatus.DONE);

        putTaskInternal(after);
        undoStack.push(new MarkDoneAction(before, after));
        redoStack.clear();
        return true;
    }

    public Task getNextTask() {
        while (!heap.isEmpty()) {
            HeapEntry e = heap.peek();
            Task current = tasksById.get(e.taskId);
            if (current == null) { heap.poll(); continue; } // deleted
            if (current.getVersion() != e.version) { heap.poll(); continue; } // outdated
            // ممكن تستثني DONE من "next"
            if (current.getStatus() == TaskStatus.DONE) { heap.poll(); continue; }
            return current;
        }
        return null;
    }

    public List<Task> listAll() {
        return tasksById.values().stream()
                .sorted(Comparator.comparing(Task::getStatus)
                        .thenComparing(Task::getPriority, Comparator.reverseOrder())
                        .thenComparing(t -> t.getDueDate() == null ? LocalDate.MAX : t.getDueDate()))
                .collect(Collectors.toList());
    }

    public List<Task> search(String query) {
        String q = query.toLowerCase(Locale.ROOT);
        return tasksById.values().stream()
                .filter(t -> t.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || t.getTags().stream().anyMatch(tag -> tag.toLowerCase(Locale.ROOT).contains(q)))
                .sorted(Comparator.comparing(Task::getPriority, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public boolean undo() {
        if (undoStack.isEmpty()) return false;
        todo.FaresAhmedAlmahmoudi a = undoStack.pop();
        a.undo(this);
        redoStack.push(a);
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) return false;
        todo.FaresAhmedAlmahmoudi a = redoStack.pop();
        a.redo(this);
        undoStack.push(a);
        return true;
    }

    public Task getById(String id) { return tasksById.get(id); }

    private int clampPriority(int p) {
        if (p < 1) return 1;
        if (p > 5) return 5;
        return p;
    }

    // ===== حفظ/تحميل (بدون مكتبات خارجية) =====
    public void saveToFile(String path) throws IOException {
        List<Task> tasks = new ArrayList<>(tasksById.values());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(tasks);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile(String path) throws IOException, ClassNotFoundException {
        File f = new File(path);
        if (!f.exists()) return;

        List<Task> tasks;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            tasks = (List<Task>) ois.readObject();
        }

        tasksById.clear();
        heap.clear();
        undoStack.clear();
        redoStack.clear();

        for (Task t : tasks) putTaskInternal(t);
    }
}
