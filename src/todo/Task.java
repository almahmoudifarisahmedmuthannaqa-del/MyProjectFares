package todo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;

    public final String id;
    private String title;
    private String description;
    private int priority; // 1..5 (5 أعلى)
    private LocalDate dueDate; // يمكن أن تكون null
    private TaskStatus status;
    private Set<String> tags;

    // لتحديثات الـHeap (Lazy deletion)
    private long version;

    public Task(String title, String description, int priority, LocalDate dueDate, Set<String> tags) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;
        this.tags = new HashSet<>(tags);
        this.version = 0;
    }

    // نسخة عميقة للاسترجاع في undo
    public Task copy() {
        Task t = new Task(this.title, this.description, this.priority, this.dueDate, this.tags);
        // نفس الـid
        try {
            java.lang.reflect.Field f = Task.class.getDeclaredField("id");
            f.setAccessible(true);
            f.set(t, this.id);
        } catch (Exception ignored) {}
        t.status = this.status;
        t.version = this.version;
        return t;
    }

    public long getVersion() { return version; }
    public void bumpVersion() { version++; }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public TaskStatus getStatus() { return status; }
    public Set<String> getTags() { return new HashSet<>(tags); }

    public void setTitle(String title) { this.title = title; bumpVersion(); }
    public void setDescription(String description) { this.description = description; bumpVersion(); }
    public void setPriority(int priority) { this.priority = priority; bumpVersion(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; bumpVersion(); }
    public void setStatus(TaskStatus status) { this.status = status; bumpVersion(); }
    public void setTags(Set<String> tags) { this.tags = new HashSet<>(tags); bumpVersion(); }

    @Override
    public String toString() {
        String due = (dueDate == null) ? "-" : dueDate.toString();
        return String.format(
                "ID: %s%nTitle: %s%nDesc: %s%nPriority: %d%nDue: %s%nStatus: %s%nTags: %s%n",
                id, title, description, priority, due, status, tags
        );
    }
}
