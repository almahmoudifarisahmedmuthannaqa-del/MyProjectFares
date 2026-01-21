package todo;

public class DeleteAction implements todo.FaresAhmedAlmahmoudi {
    private static final long serialVersionUID = 1L;

    private final Task deleted;

    public DeleteAction(Task deleted) {
        this.deleted = deleted.copy();
    }

    @Override
    public void undo(TaskManager mgr) {
        mgr.putTaskInternal(deleted.copy());
    }

    @Override
    public void redo(TaskManager mgr) {
        mgr.removeTaskInternal(deleted.id);
    }

    @Override
    public String name() { return "DELETE"; }
}
