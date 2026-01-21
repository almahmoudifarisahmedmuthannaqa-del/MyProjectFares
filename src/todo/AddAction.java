package todo;

public class AddAction implements todo.FaresAhmedAlmahmoudi {
    private static final long serialVersionUID = 1L;

    private final Task taskSnapshot;

    public AddAction(Task task) {
        this.taskSnapshot = task.copy();
    }

    @Override
    public void undo(TaskManager mgr) {
        mgr.removeTaskInternal(taskSnapshot.id);
    }

    @Override
    public void redo(TaskManager mgr) {
        mgr.putTaskInternal(taskSnapshot.copy());
    }

    @Override
    public String name() { return "ADD"; }
}
