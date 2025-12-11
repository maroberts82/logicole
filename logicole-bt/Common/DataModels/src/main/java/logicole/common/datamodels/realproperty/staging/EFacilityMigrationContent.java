package logicole.common.datamodels.realproperty.staging;

public enum EFacilityMigrationContent {
    FACILITY_DATA(true, false),
    FACILITY_ATTACHMENTS(false, true),
    BOTH(true, true);

    public final boolean includesFacilityData;
    public final boolean includesFacilityAttachments;

    EFacilityMigrationContent(boolean includesFacilityData, boolean includesFacilityAttachments){
        this.includesFacilityData = includesFacilityData;
        this.includesFacilityAttachments = includesFacilityAttachments;
    }
}
