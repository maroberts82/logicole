package logicole.common.datamodels.abi.types;

public final class PackagingInputGroup {
    public Integer groupNumber;
    public String gtin;
    public String hibcc;
    public String gudidIdentifierType;
    public String packageUnit;
    public String packageQuantity;

    protected PackagingInputGroup() {

    }

    public static PackagingInputGroup getGroup(PackagingWorksheetRecordType inputRecord, int group) {
        PackagingInputGroup gpig = new PackagingInputGroup();
        gpig.groupNumber = group;
        switch (group) {
            case 1:
                gpig.gtin = inputRecord.gtin1;
                gpig.hibcc = inputRecord.hibcc1;
                gpig.gudidIdentifierType = inputRecord.gudidIdentifierType1;
                gpig.packageUnit = inputRecord.packageUnit1;
                gpig.packageQuantity = inputRecord.packageQuantity1;
                break;
            case 2:
                gpig.gtin = inputRecord.gtin2;
                gpig.hibcc = inputRecord.hibcc2;
                gpig.gudidIdentifierType = inputRecord.gudidIdentifierType2;
                gpig.packageUnit = inputRecord.packageUnit2;
                gpig.packageQuantity = inputRecord.packageQuantity2;
                break;
            case 3:
                gpig.gtin = inputRecord.gtin3;
                gpig.hibcc = inputRecord.hibcc3;
                gpig.gudidIdentifierType = inputRecord.gudidIdentifierType3;
                gpig.packageUnit = inputRecord.packageUnit3;
                gpig.packageQuantity = inputRecord.packageQuantity3;
                break;
            default:
                break;
        }
        return gpig;
    }
}
