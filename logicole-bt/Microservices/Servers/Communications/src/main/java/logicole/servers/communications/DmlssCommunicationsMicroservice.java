package logicole.servers.communications;

import logicole.apis.communications.IDmlssCommunicationsMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAllocation;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAttachment;
import logicole.common.datamodels.realproperty.staging.StagingFacilityConfiguration;
import logicole.common.datamodels.realproperty.staging.StagingFacilityFunction;
import logicole.common.datamodels.realproperty.staging.StagingFacilityNote;
import logicole.common.datamodels.realproperty.staging.StagingFacilityOccupancy;
import logicole.common.datamodels.realproperty.staging.StagingFacilityPermit;
import logicole.common.datamodels.realproperty.staging.StagingFacilityReview;
import logicole.common.datamodels.realproperty.staging.StagingInstallation;
import logicole.common.datamodels.realproperty.staging.StagingSite;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsDmlssHostManager;
import logicole.servers.communications.business.DmlssCommunicationsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class DmlssCommunicationsMicroservice extends Microservice implements IDmlssCommunicationsMicroserviceApi {
    @Inject
    private DmlssCommunicationsManager dmlssCommunicationsManager;
    @Inject
    private CommunicationsDmlssHostManager communicationsDmlssHostManager;

    public DmlssCommunicationsMicroservice() {
        super("Communications Dmlss Communications");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = dmlssCommunicationsManager;
    }

    @Override
    public EhrSiteCustomerResponseWrapper getCustomerOrgData(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getCustomerOrgData(dmlssHost);
    }

    @Override
    public List<DmlssOrg> getOrgData(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getOrgData(dmlssHost);
    }

    @Override
    public List<StagingInstallation> getDmlssInstallation(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getDmlssInstallation(dmlssHost);
    }

    @Override
    public List<StagingSite> getDmlssInstallationSite(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getDmlssInstallationSite(dmlssHost);
    }

    @Override
    public List<StagingFacilityNote> getDmlssFacilityNotes(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getDmlssFacilityNotes(dmlssHost);
    }

    @Override
    public List<StagingFacility> getDmlssFacility(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getDmlssFacility(dmlssHost);
    }

    @Override
    public List<StagingFacilityAllocation> getDmlssFacilityAllocation(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityAllocation(hostForDodaac);
    }

    @Override
    public List<StagingFacilityFunction> getDmlssFacilityFunction(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityFunction(hostForDodaac);
    }

    @Override
    public List<StagingFacilityConfiguration> getDmlssFacilityConfiguration(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityConfiguration(hostForDodaac);
    }
    @Override
    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationByFacilityId(DmlssHost dodaac, Integer facilitySerial) {
        return dmlssCommunicationsManager.getDmlssFacilityConfigurationByFacilityId(dodaac, facilitySerial);
    }

    @Override
    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancy(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityOccupancy(hostForDodaac);
    }

    @Override
    public List<StagingFacilityOccupancy> getFacilityOccupancyByFacilityId(DmlssHost hostForDodaac, Integer facilitySerial) {
        return dmlssCommunicationsManager.getFacilityOccupancyByFacilityId(hostForDodaac, facilitySerial);
    }

    @Override
    public List<StagingFacilityPermit> getDmlssFacilityPermit(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityPermit(hostForDodaac);
    }

    @Override
    public List<StagingFacilityPermit> getDmlssFacilityPermitsById(DmlssHost hostForDodaac, Integer facilitySerial) {
        return dmlssCommunicationsManager.getFacilityPermitById(hostForDodaac, facilitySerial);
    }

    @Override
    public List<StagingFacilityReview> getDmlssFacilityReview(DmlssHost hostForDodaac) {
        return dmlssCommunicationsManager.getDmlssFacilityReview(hostForDodaac);
    }
    @Override
    public List<StagingFacilityAttachment> getDmlssFacilityAttachments(DmlssHost hostForDodaac, String facilityId) {
        return dmlssCommunicationsManager.getDmlssFacilityAttachments(hostForDodaac, facilityId);
    }

    @Override
    public byte[] getDmlssFacilityAttachmentBytes(DmlssHost dmlssHost, String facilitySerial, String facilityFileSerial) {
        return dmlssCommunicationsManager.getDmlssFacilityAttachmentBytes(dmlssHost, facilitySerial, facilityFileSerial);
    }


    @Override
    public List<CommunicationsDmlssHost> findActiveHosts() {
        return communicationsDmlssHostManager.findActiveHosts();
    }

    @Override
    public CommunicationsDmlssHost getCommsDmlssHostByDodaac(String dodaac) {
        return communicationsDmlssHostManager.getCommsDmlssHostByDodaac(dodaac);
    }

    @Override
    public CommunicationsDmlssHost saveHost(CommunicationsDmlssHost host) {
        return communicationsDmlssHostManager.saveHost(host);
    }

    @Override
    public void deleteHost(CommunicationsDmlssHost host) {
        communicationsDmlssHostManager.deleteHost(host);
    }

    @Override
    public CommunicationsDmlssHost getCommsDmlssHostById(String id) {
        return communicationsDmlssHostManager.getCommsDmlssHostById(id);
    }

    @Override
    public List<CommunicationsDmlssHost> getCommsDmlssHostsByOrgId(String orgId) {
        return communicationsDmlssHostManager.getCommsDmlssHostsByOrgId(orgId);
    }

    @Override
    public List<DmlssInventoryRecord> getCriticalInventoryItemsFromDmlss(DmlssServerCriticalItemRequest dmlssServerCriticalItemRequest) {
        return dmlssCommunicationsManager.getCriticalInventoryItemsFromDmlss(dmlssServerCriticalItemRequest);
    }

    @Override
    public List<EquipmentRecord> getDmlssEquipmentRecords(Date equipmentLastSyncTime, Integer timeoutInMinutes, DmlssServerRef dmlssServerRef) {
        return dmlssCommunicationsManager.getDmlssEquipmentRecords(dmlssServerRef, equipmentLastSyncTime, timeoutInMinutes);
    }

    @Override
    public DmlssServerConnectivityResult testDmlssServerConnectivity(DmlssServerRef dmlssServerRef) {
        return dmlssCommunicationsManager.testConnectivity(dmlssServerRef);
    }

    @Override
    public List<StagingFacility> getDmlssFacilityRecord(DmlssHost hostForDodaac, Integer facilitySerial) {
        return dmlssCommunicationsManager.getDmlssFacilityRecord(hostForDodaac, facilitySerial);
    }

    @Override
    public List<StagingFacilityAllocation> getDmlssFacilityAllocationRecord(DmlssHost dmlssHost, Integer allocSerial) {
        return dmlssCommunicationsManager.getDmlssFacilityAllocationRecord(dmlssHost, allocSerial);
    }

    @Override
    public List<StagingFacilityAllocation> getDmlssFacilityAllocationByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        return dmlssCommunicationsManager.getDmlssFacilityAllocationByFacilityId(dmlssHost, facilitySerial);
    }

    @Override
    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationRecord(DmlssHost dmlssHost, Integer configSerial) {
        return dmlssCommunicationsManager.getDmlssFacilityConfigurationRecord(dmlssHost, configSerial);
    }

    @Override
    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancyRecord(DmlssHost dmlssHost, Integer occupancySerial) {
        return dmlssCommunicationsManager.getDmlssFacilityOccupancyRecord(dmlssHost, occupancySerial);
    }

    @Override
    public List<StagingFacilityPermit> getDmlssFacilityPermitRecord(DmlssHost dmlssHost, Integer facilitySerial, String permitNumber) {
        return dmlssCommunicationsManager.getDmlssFacilityPermitRecord(dmlssHost, facilitySerial, permitNumber);
    }

    @Override
    public boolean doesPermitAlreadyExist(DmlssHost hostForDodaac, Integer facilitySerial, String permitNumber) {
        return dmlssCommunicationsManager.doesPermitAlreadyExist(hostForDodaac, facilitySerial, permitNumber);
    }

    @Override
    public List<SiteNerCustomer> getSiteNerCustomer(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getSiteNerCustomer(dmlssHost);
    }

    @Override
    public List<StagingFacilityReview> getDmlssFacilityReviewRecord(DmlssHost dmlssHost, Integer facilitySerial, String eventTypeCode) {
        return dmlssCommunicationsManager.getDmlssFacilityReviewRecord(dmlssHost, facilitySerial, eventTypeCode);
    }

    @Override
    public List<StagingFacilityReview> getDmlssFacilityReviewRecordByDesc(DmlssHost dmlssHost, Integer facilitySerial, String eventTypeDesc) {
        return dmlssCommunicationsManager.getDmlssFacilityReviewRecordByDesc(dmlssHost, facilitySerial, eventTypeDesc);
    }


    @Override
    public List<StagingFacilityReview> getDmlssFacilityReviewRecordsByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        return dmlssCommunicationsManager.getDmlssFacilityReviewRecordsByFacilityId(dmlssHost, facilitySerial);
    }

    @Override
    public String getDmlssDodaac(DmlssHost dmlssHost) {
        return dmlssCommunicationsManager.getDmlssDodaac(dmlssHost);
    }

    @Override
    public void updateCommunicationsDmlssHostRef(DmlssHostRef dmlssHostRef) {
        communicationsDmlssHostManager.updateCommunicationsDmlssHostRef(dmlssHostRef);
    }

    @Override
    public void updateCommunicationsDmlssHostRefNodeRef(OrganizationRef nodeRef) {
        communicationsDmlssHostManager.updateCommunicationsDmlssHostRefNodeRef(nodeRef);
    }
}
