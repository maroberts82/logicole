package logicole.gateway.services.communications;

import logicole.apis.communications.IDmlssCommunicationsMicroserviceApi;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.dmlss.*;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.dmlss.EquipmentRecordPullServerRequest;
import logicole.gateway.services.realproperty.DataloadService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class DmlssCommunicationsService extends BaseGatewayService<IDmlssCommunicationsMicroserviceApi> {

    @Inject
    CommunicationsTransmitService communicationsTransmitService;

    @Inject
    DataloadService dataloadService;

    public DmlssCommunicationsService() {
        super("DmlssCommunications");
    }


    protected DmlssHost getDmlssHostByDodaac(String dodaac) {

        DmlssHost hostForDodaac = communicationsTransmitService.getDmlssHostByDodaac(dodaac);

        if (hostForDodaac == null || hostForDodaac.ip == null) {
            final String dmlssHostError = CommunicationsTransmitService.DMLSS_HOST_ERROR + dodaac;
            logger.error(dmlssHostError);
            throw new ApplicationException(dmlssHostError);
        }
        return hostForDodaac;
    }

    public List<EhrSiteCustomer> getCustomerOrgData(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        EhrSiteCustomerResponseWrapper wrapper = microservice.getCustomerOrgData(hostForDodaac);
        if (!StringUtil.isEmptyOrNull(wrapper.exceptionMessage)) {
            throw new ApplicationException(wrapper.exceptionMessage);
        }
        return wrapper.ehrSiteCustomers;
    }

    public List<DmlssOrg> getOrgData(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        return microservice.getOrgData(hostForDodaac);
    }

    //////////////////////////////////////
    /// GET DMLSS Data into Staging....
    ///////////////////////////////////////
    public List<StagingInstallation> getDmlssInstallation(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingInstallation> stagingInstallations = microservice.getDmlssInstallation(hostForDodaac);
        return dataloadService.addInstallationToStaging(stagingInstallations);
    }

    public List<StagingSite> getDmlssInstallationSite(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingSite> stagingSites = microservice.getDmlssInstallationSite(hostForDodaac);
        return dataloadService.addSiteToStaging(stagingSites);
    }

    public List<StagingFacility> getDmlssFacility(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacility> stagingFacilities = microservice.getDmlssFacility(hostForDodaac);
        return stagingFacilities;
    }

    public List<StagingFacilityNote> getDmlssFacilityNotes(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityNote> stagingFacilityNotes = microservice.getDmlssFacilityNotes(hostForDodaac);
        return stagingFacilityNotes;
    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocation(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityAllocation> stagingFacilityAllocations = microservice.getDmlssFacilityAllocation(hostForDodaac);
        return stagingFacilityAllocations;
    }

    public List<StagingFacilityFunction> getDmlssFacilityFunction(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityFunction> stagingFacilityFunctions = microservice.getDmlssFacilityFunction(hostForDodaac);
        return stagingFacilityFunctions;
    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfiguration(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityConfiguration> stagingFacilityConfigurations = microservice.getDmlssFacilityConfiguration(hostForDodaac);
        return stagingFacilityConfigurations;
    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationByFacilityId(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityConfiguration> stagingFacilityConfigurations =
                microservice.getDmlssFacilityConfigurationByFacilityId(hostForDodaac,facilitySerial);
        return stagingFacilityConfigurations;
    }


    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancy(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityOccupancy> stagingFacilityOccupancies = microservice.getDmlssFacilityOccupancy(hostForDodaac);
        return stagingFacilityOccupancies;
    }

    public List<StagingFacilityOccupancy> getFacilityOccupancyByFacilityId(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityOccupancy> stagingFacilityOccupancies = microservice.getFacilityOccupancyByFacilityId(hostForDodaac, facilitySerial);
        return stagingFacilityOccupancies;
    }

    public List<StagingFacilityPermit> getDmlssFacilityPermit(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityPermit> stagingFacilityPermits = microservice.getDmlssFacilityPermit(hostForDodaac);
        return stagingFacilityPermits;
    }

    public List<StagingFacilityPermit> getDmlssFacilityPermit(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityPermit> stagingFacilityPermits = microservice.getDmlssFacilityPermitsById(hostForDodaac, facilitySerial);
        return stagingFacilityPermits;
    }

    public List<StagingFacilityReview> getDmlssFacilityReview(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityReview> stagingFacilityReviews = microservice.getDmlssFacilityReview(hostForDodaac);
        return stagingFacilityReviews;
    }

    public List<StagingFacilityAttachment> getDmlssFacilityAttachments(String dodaac, String facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityAttachment> stagingFacilityAttachments = microservice.getDmlssFacilityAttachments(hostForDodaac, facilitySerial);
        return stagingFacilityAttachments;
    }

    public List<CommunicationsDmlssHost> findActiveHosts() {
        return microservice.findActiveHosts();
    }

    public CommunicationsDmlssHost saveHost(CommunicationsDmlssHost host) {
        return microservice.saveHost(host);
    }

    public void deleteHost(CommunicationsDmlssHost host) {
        microservice.deleteHost(host);
    }

    public CommunicationsDmlssHost getCommsDmlssHostById(String id) {
        return microservice.getCommsDmlssHostById(id);
    }

    public List<DmlssInventoryRecord> getDmlssInventoryRecords(Map.Entry<DmlssServerRef, Set<Integer>> dodaacSerialMapEntry, int timeoutInMinutes) {

        List<DmlssInventoryRecord> dmlssInventoryRecords = new ArrayList<>();

        DmlssServerRef dmlssServerRef = dodaacSerialMapEntry.getKey();
        Set<Integer> itemSerials = dodaacSerialMapEntry.getValue();

        logger.info("CIP - start - getting Dmlss Records from {}", dmlssServerRef.dodaac);

        if (dodaacSerialMapEntry.getValue().size() > 0) {
            DmlssServerCriticalItemRequest request = new DmlssServerCriticalItemRequest();
            request.dmlssServerRef = dmlssServerRef;
            request.itemSerials = itemSerials;
            request.timeoutInMinutes = timeoutInMinutes;
            dmlssInventoryRecords = microservice.getCriticalInventoryItemsFromDmlss(request);
        }

        logger.info("CIP - done  - getting Dmlss Records from {}", dmlssServerRef.dodaac);
        return dmlssInventoryRecords;
    }

    public DmlssServerConnectivityResult testDmlssServerConnectivity(DmlssServerRef dmlssServerRef) {
        return microservice.testDmlssServerConnectivity(dmlssServerRef);
    }

    public List<StagingFacility> getDmlssFacilityRecord(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacility> stagingFacilitys = microservice.getDmlssFacilityRecord(hostForDodaac, facilitySerial);
        return stagingFacilitys;
    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocationRecord(String dodaac, Integer allocSerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityAllocation> stagingFacilityAllocations = microservice.getDmlssFacilityAllocationRecord(hostForDodaac, allocSerial);
        return stagingFacilityAllocations;
    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocationByFacilityId(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityAllocation> stagingFacilityAllocations = microservice.getDmlssFacilityAllocationByFacilityId(hostForDodaac, facilitySerial);
        return stagingFacilityAllocations;
    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationRecord(String dodaac, Integer configSerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityConfiguration> stagingFacilityConfigurations = microservice.getDmlssFacilityConfigurationRecord(hostForDodaac, configSerial);
        return stagingFacilityConfigurations;
    }

    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancyRecord(String dodaac, Integer occupancySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityOccupancy> stagingFacilityOccupancies = microservice.getDmlssFacilityOccupancyRecord(hostForDodaac, occupancySerial);
        return stagingFacilityOccupancies;
    }

    public boolean doesPermitAlreadyExist(String dodaac, Integer facilitySerial, String permitNumber) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        boolean doesPermitAlreadyExist = microservice.doesPermitAlreadyExist(hostForDodaac, facilitySerial, permitNumber);
        return doesPermitAlreadyExist;
    }

    public List<StagingFacilityReview> getDmlssFacilityReviewRecord(String dodaac, Integer facilitySerial, String eventTypeCode, String eventTypeDesc) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityReview> stagingFacilityReviews ;
        if (StringUtil.isEmptyOrNull(eventTypeCode)) {
            stagingFacilityReviews = microservice.getDmlssFacilityReviewRecordByDesc(hostForDodaac, facilitySerial, eventTypeDesc);
        } else {
            stagingFacilityReviews = microservice.getDmlssFacilityReviewRecord(hostForDodaac, facilitySerial, eventTypeCode);
        }
        return stagingFacilityReviews;
    }

    public List<EquipmentRecord> getDmlssEquipmentRecords(EquipmentRecordPullServerRequest equipmentRecordPullServerRequest) {
        return microservice.getDmlssEquipmentRecords(
                equipmentRecordPullServerRequest.startingEquipmentRecordDate,
                equipmentRecordPullServerRequest.dmlssFunctionRequest.recurringFunction.configuration.timeout/60,
                equipmentRecordPullServerRequest.serverTransaction.dmlssServerRef);
    }

    public List<StagingFacilityReview> getDmlssFacilityReviewRecordsByFacilityId(String dodaac, Integer facilitySerial) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<StagingFacilityReview> stagingFacilityReviews = microservice.getDmlssFacilityReviewRecordsByFacilityId(hostForDodaac, facilitySerial);
        return stagingFacilityReviews;
    }

    public String getDmlssDodaac(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        String dmlssDodaac = microservice.getDmlssDodaac(hostForDodaac);
        return dmlssDodaac;
    }

    public List<SiteNerCustomer> getDmlssSiteNerCustomer(String dodaac) {
        DmlssHost hostForDodaac = getDmlssHostByDodaac(dodaac);
        List<SiteNerCustomer> siteNerCustomerList = microservice.getSiteNerCustomer(hostForDodaac);
        return siteNerCustomerList;
    }

    public byte[] getDmlssFacilityAttachmentBytes(StagingFacilityAttachment stagingFacilityAttachment) {
        DmlssHost dmlssHost = getDmlssHostByDodaac(stagingFacilityAttachment.siteDodaac);
        byte[] result = microservice.getDmlssFacilityAttachmentBytes(dmlssHost, stagingFacilityAttachment.dmlssFacilitySerial, stagingFacilityAttachment.fileSerial);
        return result;
    }

    public void updateCommunicationsDmlssHostRef(DmlssHostRef dmlssHostRef) {
        microservice.updateCommunicationsDmlssHostRef(dmlssHostRef);
    }

    public void updateCommunicationsDmlssHostRefNodeRef(OrganizationRef nodeRef) {
        microservice.updateCommunicationsDmlssHostRefNodeRef(nodeRef);
    }
}
