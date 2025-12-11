package logicole.common.datamodels.general.tree;

public class Change<T, U> {
    public T changingObject;
    public EChangeType changeType;
    public U before;
    public U after;

    public enum EChangeType{
        Add,
        Insert,
        Delete,
        Extract,
        Move
    }
}
