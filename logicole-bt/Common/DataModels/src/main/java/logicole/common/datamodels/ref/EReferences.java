package logicole.common.datamodels.ref;

public enum EReferences {
    FACILITY("FacilityRef"),
    SPACE("SpaceRef"),
    ROLE("RoleRef"),
    USER_PROFILE("UserProfileRef"),
    ASSEMBLY_CATEGORY("AssemblyCategoryRef"),
    FACILITY_SYSTEM("FacilitySystemRef"),
    FACILITY_SUBSYSTEM("FacilitySubsystemRef"),
    SPECIALTY("SpecialtyRef"),
    SKILL("SkillRef"),
    ASSET("AssetRef"),
    ASSET_GROUP_REF("AssetGroupRef"),
    ASSET_NOMENCLATURE("NomenclatureRef"),
    ASSET_MODALITY("ModalityRef"),
    ASSET_MANUFACTURER("ManufacturerRef"),
    MEC("MinimumEssentialCharacteristicsRef"),
    FREQUENCY("FrequencyRef"),
    FUNDING_SOURCE("FundingSourceRef"),
    FUNDING_NODE("FundingNodeRef"),
    PURCHASE_CARD("PurchaseCardRef"),
    ORDER("OrderRef"),
    ORDER_ITEM("OrderItemRef"),
    ORDER_INFORMATION("OrderInformationRef"),
    TRANSACTION_PURPOSE("TransactionPurposeCodeRef"),
    PROVIDER("ProviderRef"),
    BUYER_SELLER_ACCOUNT("BuyerSellerAccountRef"),
    INVENTORY_DESTRUCTION_METHOD("DestructionMethodRef"),
    INVENTORY_GAIN_TYPE("GainTypeRef"),
    INVENTORY_AUDIT("InventoryAuditRef"),
    INVENTORY_SYSTEM("InventorySystemRef"),
    INVENTORY_LOCATION_TYPE("LocationTypeRef"),
    INVENTORY_LOSS_TYPE("LossTypeRef"),
    INVENTORY_STORAGE_LOCATION("StorageLocationRef"),
    INVENTORY_STRATIFICATION("StratificationRef"),
    INVENTORY_RETURN_STATUS("ReturnStatusRef"),
    INVENTORY_RETURN_TYPE("ReturnTypeRef"),
    ORDER_BUYER("BuyerRef"),
    SALE_FULFILLMENT("FulfillmentRef"),
    SALE_SELLER("SellerRef"),
    SALE_CUSTOMER_CONTRACT("CustomerContractRef"),
    SALE_CALL_NUM_RANGE("CallNumRangeRef"),
    SALE_SELLER_TYPE("SellerTypeRef"),
    //        RECEIPT_DUEIN(Duein)
    SPACE_MANAGEMENT_OCCUPANT("OccupantRef"),
    DELIVERY_DUEOUT("DueOutRef"),
    ORGANIZATION("OrganizationRef"),
    ENDPOINT("EndpointRef"),
    STATE("StateRef"),
    ELEMENT("ElementRef"),
    REPORT("BiReportRef"),
    PERMISSION("PermissionRef"),
    AUDIT_STATUS("AuditStatusRef"),
    AUDIT_TYPE("AuditTypeRef"),
    FEATURE_FLAG("FeatureFlagRef"),
    SLEP_CATALOG("SlepCatalogRef"),
    //Real Property
    INSTALLATION("InstallationRef"),
    SITE("SiteRef"),
    WORK_ORDER("WorkOrderRef"),
    WORK_ORDER_IMPACT_TYPE_REF("ImpactTypeRef"),
    WORK_ORDER_IMPACT_REASON_REF("ImpactReasonRef"),
    WORKFLOW_PROCESSING("WorkflowProcessingRef"),
    USER_REQUEST_REQUIREMENT("UserRequirementRef"),

    DMLSS_HOST("DmlssHostRef"),
    CRITICAL_ITEM_CATEGORY("CriticalItemCategoryRef"),
    ABI_CATALOG_RECORD("ABiCatalogRecordRef"),

    AUTHORITATIVE_SOURCE_REF("AuthoritativeSourceRef"),
    ASSET_SCHEDULE_REF("ScheduleRef"),
    ASSET_MAINTENANCE_PROCEDURE_REF("MaintenanceProcedureRef"),
    TAG("TagRef"),
    CUSTOM_FIELD("CustomFieldRef"),
    ASSET_REF("AssetRef"),
    ASSET_VENDOR_REF("VendorRef"),
    ASSET_ZONE_REF("ZoneRef"),
    REGULATORY_COMPLIANCE_ACTION("RegulatoryComplianceActionRef"),
    REGULATORY_COMPLIANCE_CODE("RegulatoryComplianceCodeRef"),
    ITEM_REF("ItemRef"),
    MAINTENANCE_PLAN("MaintenancePlanRef"),
    JOB_CLASS("JobClassRef"),
    TECHNICIAN("TechnicianRef"),
    CUSTODIAN_REF("CustodianRef"),
    ASSEMBLAGE_ITEM("AssemblageItemRef"),
    MISCELLANEOUS_SUPPLY("MiscellaneousSupplyRef"),
    GENERIC_PART("GenericPartRef"),
    TEST_EQUIPMENT_SPECIAL_TOOL("TestEquipmentSpecialToolRef");

    public final String doName;

    EReferences(String doName) {
        this.doName = doName;
    }

    @Override
    public String toString() {
        return doName;
    }

}
