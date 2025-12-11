package logicole.common.datamodels.general;

public class PackageUnit implements Comparable<PackageUnit>{
    public static PackageUnit each = new PackageUnit("each", null);
    public String name;
    public PackageBase packageBase;

    // needed for serialization
    public PackageUnit() {}

    public PackageUnit(String name, PackageBase packageBase) {
        this.name = name;
        this.packageBase = packageBase;
    }

    public PackageUnit(String name, int basePackageQty, String basePackageUnit) {
        this.name = name;
        this.packageBase = new PackageBase(basePackageUnit, basePackageQty);
    }

    @Override
    public String toString() {
        if (packageBase != null) {
            return String.format("%s (%s)", name, packageBase);
        }else{
            return name;
        }
    }

    @Override
    public int compareTo(PackageUnit o) {
        int compareValue = this.name.compareTo(o.name);
        if (compareValue == 0) {
            compareValue = this.packageBase.qty == o.packageBase.qty ? 0 : 1;
        }
        if (compareValue == 0) {
            compareValue = this.packageBase.packageUnit.compareTo(o.packageBase.packageUnit);
        }
        return compareValue;
     }
}
