package logicole.common.datamodels.abi.item;

public interface IItemTaskRequestDetailCallback {
    void addInformation(String id, String informationMessage);

    void addError(String id, String errorMessage);

    void addException(String id, Exception exception);
}
