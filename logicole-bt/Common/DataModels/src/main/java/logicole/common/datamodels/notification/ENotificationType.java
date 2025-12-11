package logicole.common.datamodels.notification;

public enum ENotificationType {

    INSTALLATION_CREATE("CreateInstallation.html", "Installation Created", "Installation Created", "Real Property"),
    INSTALLATION_SET_INACTIVE("SetInstallationInactive.html", "Installation set Inactive", "Installation set Inactive", "Real Property"),
    INSTALLATION_SET_ACTIVE("SetInstallationActive.html", "Installation set Active", "Installation set Active", "Real Property"),
    INSTALLATION_DELETE("DeleteInstallation.html", "Installation Deleted", "Installation Deleted", "Real Property"),
    SITE_CREATE("CreateSite.html", "Site Created", "Site Created", "Real Property"),
    SITE_SET_ACTIVE("SetSiteActive.html", "Site set Active", "Site set Active", "Real Property"),
    SITE_SET_INACTIVE("SetSiteInactive.html", "Site set Inactive", "Site set Inactive", "Real Property"),
    SITE_DELETED("DeleteSite.html", "Site Deleted", "Site Deleted", "Real Property"),
    FACILITY_CREATE("CreateFacility.html", "Facility Created", "Facility Created", "Real Property"),
    FACILITY_SET_ACTIVE("SetFacilityActive.html", "Facility set Active", "Facility set Active", "Real Property"),
    FACILITY_SET_INACTIVE("SetFacilityInactive.html", "Facility set Inactive", "Facility set Inactive", "Real Property"),
    FACILITY_STATUS_CHANGE("FacilityStatusChange.html", "Facility Operational Status changed", "Facility Operational Status changed", "Real Property"),
    LOAD_ROOM_FROM_DMLSS("LoadDMLSSRoomData.html", "Load DMLSS Space Data", "Load DMLSS Space Data", "Real Property"),
    LOAD_FACILITY_FROM_DMLSS("LoadDMLSSFacilityData.html", "Load DMLSS Facility Data", "Load DMLSS Facility Data", "Real Property"),
    ASSET_STAGING_LOAD_COMPLETE("StagingLoadComplete.html", "Load Asset Staging Data", "Load Asset Staging Data", "Asset"),
    ASSET_STAGING_LOAD_ERROR("StagingLoadError.html", "Load Asset Staging Data", "Load Asset Staging Data", "Asset"),
    WORKORDER_SEND_SERVICE_REQUEST("WorkOrderSendServiceRequest.html",
            "Work Order Service Request Status changed", "Work Order Service Request Status changed", "Maintenance"),
    ASSEMBLAGE_STAGING_WORKFLOW("AssemblageStagingWorkflow.html",
            "Authoritative Assemblage Staging Status changed", "Authoritative Assemblage Staging Status changed", "Assemblage"),
    // TODO: fix for 3.0.0
    // TODO: fix for 3.0.0 - see AuditManager
    AUDIT_SCHEDULED("", "", "", ""),
    AUDIT_COMPLETED("", "", "", ""),
    FLOOR_PLAN_CONVERSION_SUCCEEDED("FloorPlanConversionSucceeded.html", "Upload Floor Plan Succeeded", "Upload Floor Plan Succeeded", "Real Property"),
    FLOOR_PLAN_CONVERSION_FAILED("FloorPlanConversionFailed.html", "Upload Floor Plan Failed", "Upload Floor Plan Failed", "Real Property"),
    IMPORT_COBIE_FILE_SUCCEEDED("ImportCOBieFileSucceeded.html", "Import COBie File Succeeded", "Import COBie File Succeeded", "Real Property"),
    IMPORT_COBIE_FILE_FAILED("ImportCOBieFileFailed.html", "Import COBie File Failed", "Export COBie File Failed", "Real Property"),
    EXPORT_COBIE_FILE_SUCCEEDED("ExportCOBieFileSucceeded.html", "Export COBie File Succeeded", "Import COBie File Succeeded", "Real Property"),
    EXPORT_COBIE_FILE_FAILED("ExportCOBieFileFailed.html", "Export COBie File Failed", "Export COBie File Failed", "Real Property"),
    ASSEMBLAGE_ALLOWANCE_IMPORT_COMPLETE("AllowanceImportComplete.html", "Import Assemblage Allowance File", "Import Assemblage Allowance File", "Assemblage"),
    ASSEMBLAGE_ALLOWANCE_IMPORT_ERROR("AllowanceImportError.html", "Import Assemblage Allowance File", "Import Assemblage Allowance File", "Assemblage");

    public final String fileName;
    public final String subject;
    public final String notificationText;
    public final String subsystem;

    ENotificationType(String status, String subject, String notificationText, String subsystem) {
        this.fileName = status;
        this.subject = subject;
        this.notificationText = notificationText;
        this.subsystem = subsystem;
    }
}
