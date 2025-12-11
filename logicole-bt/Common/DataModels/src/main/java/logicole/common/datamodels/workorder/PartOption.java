package logicole.common.datamodels.workorder;

public class PartOption {
    public String partNumber;
    public String partDescription;

    public PartOption() {
        // no arg constructor needed for serialization
    }

    public PartOption(String partNumber, String partDescription) {
        this.partNumber = partNumber;
        this.partDescription = partDescription;
    }
}
