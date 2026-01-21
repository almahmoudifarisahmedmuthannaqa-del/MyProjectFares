package todo;

public class MarkDoneAction implements todo.FaresAhmedAlmahmoudi {
    private static final long serialVersionUID = 1L;

    private final Task before;
    private final Task after;

    public MarkDoneAction(Task before, Task after) {
        this.before = before.copy();
        this.after = after.copy();
    }

    @Override
    public void undo(TaskManager mgr) {
        mgr.putTaskInternal(before.copy());
    }

    @Override
    public void redo(TaskManager mgr) {
        mgr.putTaskInternal(after.copy());
    }

    @Override
    public String name() { return "MARK_DONE"; }
}
