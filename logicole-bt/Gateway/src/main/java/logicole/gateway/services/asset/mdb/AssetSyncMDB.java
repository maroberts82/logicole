package logicole.gateway.services.asset.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.asset.sync.AssetAssemblyCategorySyncProcessor;
import logicole.gateway.services.asset.sync.AssetAuthoritativeSourceSyncProcessor;
import logicole.gateway.services.asset.sync.AssetFacilitySubsystemSyncProcessor;
import logicole.gateway.services.asset.sync.AssetFacilitySystemSyncProcessor;
import logicole.gateway.services.asset.sync.AssetFrequencySyncProcessor;
import logicole.gateway.services.asset.sync.AssetGroupSyncProcessor;
import logicole.gateway.services.asset.sync.AssetInstallationSiteSyncProcessor;
import logicole.gateway.services.asset.sync.AssetInstallationSyncProcessor;
import logicole.gateway.services.asset.sync.AssetModalitySyncProcessor;
import logicole.gateway.services.asset.sync.AssetNomenclatureSyncProcessor;
import logicole.gateway.services.asset.sync.AssetOrganizationSyncProcessor;
import logicole.gateway.services.asset.sync.AssetRoomSyncProcessor;
import logicole.gateway.services.asset.sync.AssetSyncProcessor;
import logicole.gateway.services.asset.sync.AssetVendorSyncProcessor;
import logicole.gateway.services.asset.sync.AssetZoneSyncProcessor;
import logicole.gateway.services.asset.sync.CustomFieldSyncProcessor;
import logicole.gateway.services.asset.sync.FacilitySyncProcessor;
import logicole.gateway.services.asset.sync.MaintenanceProcedureSkillSyncProcessor;
import logicole.gateway.services.asset.sync.ManufacturerSyncProcessor;
import logicole.gateway.services.asset.sync.RegulatoryComplianceActionSyncProcessor;
import logicole.gateway.services.asset.sync.RegulatoryComplianceCodeSyncProcessor;
import logicole.gateway.services.asset.sync.TagSyncProcessor;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "AssetSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "AssetSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "AssetSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                   "UpdateType = 'OrganizationRef' " +
                "OR UpdateType = 'FrequencyRef' OR UpdateType = 'FacilitySystemRef' OR UpdateType = 'FacilitySubsystemRef' " +
                "OR UpdateType = 'NomenclatureRef' OR UpdateType = 'AssemblyCategoryRef' " +
                "OR UpdateType = 'SkillRef' OR UpdateType = 'ManufacturerRef' " +
                "OR UpdateType = 'AuthoritativeSourceRef' OR UpdateType = 'ScheduleRef' " +
                "OR UpdateType = 'FacilityRef' OR UpdateType = 'SpaceRef' " +
                "OR UpdateType = 'AssetGroupRef' OR UpdateType = 'TagRef' " +
                "OR UpdateType = 'RegulatoryComplianceActionRef' OR UpdateType = 'RegulatoryComplianceCodeRef' " +
                "OR UpdateType = 'AssetRef' OR UpdateType = 'VendorRef' OR UpdateType = 'ZoneRef' " +
                "OR UpdateType = 'InstallationRef' OR UpdateType = 'SiteRef' OR UpdateType = 'CustomFieldRef' " +
                "OR UpdateType = 'ModalityRef'")
})
public class AssetSyncMDB extends DataReferenceMDB {

    @Inject
    private AssetAssemblyCategorySyncProcessor assetAssemblyCategorySyncProcessor;
    @Inject
    private AssetFrequencySyncProcessor assetFrequencySyncProcessor;
    @Inject
    private AssetFacilitySystemSyncProcessor assetFacilitySystemSyncProcessor;
    @Inject
    private AssetFacilitySubsystemSyncProcessor assetFacilitySubsystemSyncProcessor;
    @Inject
    private AssetGroupSyncProcessor assetGroupSyncProcessor;
    @Inject
    private AssetModalitySyncProcessor assetModalitySyncProcessor;
    @Inject
    private AssetNomenclatureSyncProcessor assetNomenclatureSyncProcessor;
    @Inject
    private AssetOrganizationSyncProcessor assetOrganizationSyncProcessor;
    @Inject
    private ManufacturerSyncProcessor manufacturerSyncProcessor;
    @Inject
    private AssetAuthoritativeSourceSyncProcessor assetAuthoritativeSourceSyncProcessor;
    @Inject
    private MaintenanceProcedureSkillSyncProcessor maintenanceProcedureSkillSyncProcessor;
    @Inject
    private FacilitySyncProcessor facilitySyncProcessor;
    @Inject
    private TagSyncProcessor tagSyncProcessor;
    @Inject
    private CustomFieldSyncProcessor customFieldSyncProcessor;
    @Inject
    private AssetSyncProcessor assetSyncProcessor;
    @Inject
    private AssetVendorSyncProcessor assetVendorSyncProcessor;
    @Inject
    private AssetZoneSyncProcessor assetZoneSyncProcessor;
    @Inject
    private RegulatoryComplianceActionSyncProcessor regulatoryComplianceActionSyncProcessor;
    @Inject
    private RegulatoryComplianceCodeSyncProcessor regulatoryComplianceCodeSyncProcessor;
    @Inject
    private AssetInstallationSyncProcessor assetInstallationSyncProcessor;
    @Inject
    private AssetInstallationSiteSyncProcessor assetInstallationSiteSyncProcessor;
    @Inject
    private AssetRoomSyncProcessor assetRoomSyncProcessor;

    @PostConstruct
    protected void setupProcessors() {
        this.syncManager.addProcessor(EReferences.ORGANIZATION.toString(), assetOrganizationSyncProcessor);
        this.syncManager.addProcessor(EReferences.FREQUENCY.toString(), assetFrequencySyncProcessor);
        this.syncManager.addProcessor(EReferences.FACILITY_SYSTEM.toString(), assetFacilitySystemSyncProcessor);
        this.syncManager.addProcessor(EReferences.FACILITY_SUBSYSTEM.toString(), assetFacilitySubsystemSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_MODALITY.toString(), assetModalitySyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_NOMENCLATURE.toString(), assetNomenclatureSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSEMBLY_CATEGORY.toString(), assetAssemblyCategorySyncProcessor);
        this.syncManager.addProcessor(EReferences.SKILL.toString(), maintenanceProcedureSkillSyncProcessor);
        this.syncManager.addProcessor(EReferences.REGULATORY_COMPLIANCE_ACTION.toString(), regulatoryComplianceActionSyncProcessor);
        this.syncManager.addProcessor(EReferences.REGULATORY_COMPLIANCE_CODE.toString(), regulatoryComplianceCodeSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_MANUFACTURER.toString(), manufacturerSyncProcessor);
        this.syncManager.addProcessor(EReferences.AUTHORITATIVE_SOURCE_REF.toString(), assetAuthoritativeSourceSyncProcessor);
        this.syncManager.addProcessor(EReferences.FACILITY.toString(), facilitySyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_GROUP_REF.toString(), assetGroupSyncProcessor);
        this.syncManager.addProcessor(EReferences.TAG.toString(), tagSyncProcessor);
        this.syncManager.addProcessor(EReferences.CUSTOM_FIELD.toString(), customFieldSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET.toString(), assetSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_VENDOR_REF.toString(), assetVendorSyncProcessor);
        this.syncManager.addProcessor(EReferences.ASSET_ZONE_REF.toString(), assetZoneSyncProcessor);
        this.syncManager.addProcessor(EReferences.INSTALLATION.toString(), assetInstallationSyncProcessor);
        this.syncManager.addProcessor(EReferences.SITE.toString(), assetInstallationSiteSyncProcessor);
        this.syncManager.addProcessor(EReferences.SPACE.toString(), assetRoomSyncProcessor);
    }
}
