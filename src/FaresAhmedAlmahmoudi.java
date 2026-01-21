package todo;

import java.io.Serializable;

public interface FaresAhmedAlmahmoudi extends Serializable {
    void undo(TaskManager mgr);
    void redo(TaskManager mgr);
    String name();
}
