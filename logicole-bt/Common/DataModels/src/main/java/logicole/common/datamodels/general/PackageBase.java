package logicole.common.datamodels.general;

public class PackageBase {
    public String packageUnit;
    public int qty;

    // needed for serialization
    public PackageBase() {}

    public PackageBase(String packageUnit, int qty) {
        this.packageUnit = packageUnit;
        this.qty = qty;
    }

    @Override
    public String toString() {
        return String.format("%d %s", qty, packageUnit);
    }
}
