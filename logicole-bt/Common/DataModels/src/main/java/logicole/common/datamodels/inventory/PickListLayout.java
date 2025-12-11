package logicole.common.datamodels.inventory;

public class PickListLayout {
    public String breakBy;
    public String sortPrimary;
    public String sortSecondary;
    public String sortTertiary;

    public PickListLayout() {
        breakBy = "Location";
        sortPrimary = "ItemID";
        sortSecondary = "";
        sortTertiary = "";
    }
}
