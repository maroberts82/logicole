package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IDataloadMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.filemanager.FileManagerConfigQueryOptions;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.staging.EFacilityMigrationContent;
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
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.organization.OrganizationService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ApplicationScoped
public class DataloadService extends BaseGatewayService<IDataloadMicroserviceApi> {

    @Inject
    private JmsClient jmsClient;

    @Inject
    DmlssCommunicationsService dmlssCommunicationsService;

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    OrganizationService organizationService;

    public DataloadService() {
        super("RealProperty");
    }

    ///////////////////////////////////////
    /// Installation...
    ///////////////////////////////////////
    public Installation createInstallationFromStagingByCode(String code) {
        Organization installationOrg = organizationService.getOrganizationByOrganizationIdentifier(code);
        Installation installation = null;

        installation = microservice.createInstallationFromStagingRecord(code, installationOrg);

        return installation;
    }

    public List<Installation> createInstallationFromStagingByCodes(List<String> codes) {
        List<Installation> installations = new ArrayList<>();

        for (String code : codes) {
            if (!StringUtil.isEmptyOrNull(code)) {
                Installation installation = createInstallationFromStagingByCode(code);
                if (null != installation) {
                    installations.add(installation);
                }
            }
        }

        return installations;
    }

    private List<Installation> createInstallationFromStagingList(List<StagingInstallation> stagingInstallationList) {
        List<Installation> installations = new ArrayList<>();

        for (StagingInstallation stagingInstallation : stagingInstallationList) {
            //StagingInstallation stagingInstallation1 = createStagingInstallation(stagingInstallation);
            Installation installation = createInstallationFromStagingByCode(stagingInstallation.installationCode);
            installations.add(installation);
        }

        return installations;
    }

    ///////////////////////////////////////
    /// Site ...
    ///////////////////////////////////////
    public Site createSiteFromStagingByCode(String siteUid) {
        Organization siteOrg = organizationService.getOrganizationByOrganizationIdentifier(siteUid);
        Site site = null;

        site = microservice.createSiteFromStagingRecord(siteUid, siteOrg);
        return site;
    }

    public List<Site> createSiteFromStagingByCodes(List<String> siteUids) {
        List<Site> sites = new ArrayList<>();

        for (String siteUid : siteUids) {
            if (!StringUtil.isEmptyOrNull(siteUid)) {
                Site site = createSiteFromStagingByCode(siteUid);
                if (null != site) {
                    sites.add(site);
                }
            }
        }

        return sites;
    }

    public Integer updateSiteLocation() {
        return microservice.updateSiteLocation();
    }

    private List<Site> createSiteFromStagingList(List<StagingSite> stagingSites) {
        List<Site> sites = new ArrayList<>();

        for (StagingSite stagingSite : stagingSites) {
            //StagingSite stagingSite1 = createStagingSite(stagingSite);
            Site site = createSiteFromStagingByCode(stagingSite.rpsuid);
            sites.add(site);
        }

        return sites;
    }

    ///////////////////////////////////////
    /// Facility....
    ///////////////////////////////////////
    public Facility buildFacilityFromStaging(@QueryParam("id") String id) {
        return microservice.createFacilityFromStagingById(id);
    }

    //////////////////////////////////////////////////////
    /// Build Facility collections from Staging Listing.
    /////////////////////////////////////////////////////

    private List<Facility> createFacilityFromStagingList(List<StagingFacility> stagingFacilities) {
    	// set managedByNodeRef 
        List<StagingFacility> newstagingFacilityList = new ArrayList<>();
        for(StagingFacility sFac :  stagingFacilities ) {
            DmlssHost dmlssHost = organizationService.getDmlssHostByDodaac(sFac.siteDodaac);
            if ( dmlssHost != null && dmlssHost.nodeRef != null ) {
                sFac.managedByNodeRef = dmlssHost.nodeRef;
            } else {
                throw new RealPropertyDataLoadException("Failed to find NodeRef !!!");
            }
            newstagingFacilityList.add(sFac);
        }
        return microservice.createFacilityFromStagingList(newstagingFacilityList);
    }

    private List<Facility> createFacilityNoteFromStagingList(List<StagingFacilityNote> stagingFacilityNotes) {
        return microservice.createFacilityNoteFromStagingList(stagingFacilityNotes);
    }

    private List<FacilityAllocation> createFacilityAllocationFromStagingList(List<StagingFacilityAllocation> stagingFacilityAllocations) {
        return microservice.createFacilityAllocationFromStagingList(stagingFacilityAllocations);
    }

    private List<FacilityFunction> createFacilityFunctionFromStagingList(List<StagingFacilityFunction> stagingFacilityFunctionList) {
        return microservice.createFacilityFunctionFromStagingList(stagingFacilityFunctionList);
    }

    private List<FacilityConfiguration> createFacilityConfigurationFromStagingList(List<StagingFacilityConfiguration> stagingFacilityConfigurationList) {
        return microservice.createFacilityConfigurationFromStagingList(stagingFacilityConfigurationList);
    }

    private List<FacilityOccupancy> createFacilityOccupancyFromStagingList(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) {
        return microservice.createFacilityOccupancyFromStagingList(stagingFacilityOccupancyList);
    }

    private List<FacilityPermit> createFacilityPermitFromStagingList(List<StagingFacilityPermit> stagingFacilityPermitList) {
        return microservice.createFacilityPermitFromStagingList(stagingFacilityPermitList);
    }

    private List<FacilityReview> createFacilityReviewFromStagingList(List<StagingFacilityReview> stagingFacilityReviewList) {
        return microservice.createFacilityReviewFromStagingList(stagingFacilityReviewList);
    }

    public List<Attachment> createFacilityAttachmentsFromStagingList(List<StagingFacilityAttachment> stagingFacilityAttachmentList) {
        return microservice.createFacilityAttachmentsFromStagingList(stagingFacilityAttachmentList);
    }
    //////////////////////////////////
    // Create Staging Collections...
    /////////////////////////////////

    public List<StagingInstallation> addInstallationToStaging(List<StagingInstallation> stagingInstallations) {
        return microservice.insertStagingInstallation(stagingInstallations);
    }

    public List<StagingSite> addSiteToStaging(List<StagingSite> stagingSites) {
        return microservice.insertStagingSite(stagingSites);
    }

    ////////////////////////////////////
    /// Load DMLSS Data into Logicole...
    ////////////////////////////////////

    public List<StagingFacilityAttachment> addFacilityAttachmentsToStaging(List<StagingFacilityAttachment> stagingFacilityAttachments) {
        return microservice.insertStagingFacilityAttachments(stagingFacilityAttachments);
    }

    public List<Installation> loadDmlssInstallation(String dodaac) {
        List<StagingInstallation> stagingInstallationList = dmlssCommunicationsService.getDmlssInstallation(dodaac);
        return createInstallationFromStagingList(stagingInstallationList);
    }

    public List<Site> loadDmlssInstallationSite(String dodaac) {
        List<StagingSite> stagingSites = dmlssCommunicationsService.getDmlssInstallationSite(dodaac);
        return createSiteFromStagingList(stagingSites);
    }

    private void verifyDodaac(String dodaac, Stream<String> stream) {
        if (stream.filter((x) -> Objects.equals(x, dodaac) == false).findFirst().isPresent()) {
            throw new RealPropertyDataLoadException(String.format("Dmlss Server for dodaac %s returned records with a different dodaac", dodaac));
        }
    }

    private List<Facility> loadDmlssFacility(String dodaac) {
        List<StagingFacility> stagingFacilities = dmlssCommunicationsService.getDmlssFacility(dodaac);

        stagingFacilities = stagingFacilities.stream()
                .filter(sf -> sf.siteDodaac.equalsIgnoreCase(dodaac))
                .collect(Collectors.toList());

        stagingFacilities = microservice.insertStagingFacilities(stagingFacilities);

        return createFacilityFromStagingList(stagingFacilities);
    }

    private List<Facility> loadDmlssFacility(String dodaac, String facilitySerial) {
        List<StagingFacility> stagingFacilities = dmlssCommunicationsService.getDmlssFacility(dodaac);

        stagingFacilities = stagingFacilities.stream()
                .filter(sf -> (sf.siteDodaac.equalsIgnoreCase(dodaac) && sf.dmlssFacilitySerial.equalsIgnoreCase(facilitySerial)))
                .collect(Collectors.toList());

        stagingFacilities = microservice.insertStagingFacilities(stagingFacilities);

        return createFacilityFromStagingList(stagingFacilities);
    }

    private List<FacilityAllocation> loadDmlssFacilityAllocation(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityAllocation> stagingFacilityAllocations = dmlssCommunicationsService.getDmlssFacilityAllocation(dodaac);

        stagingFacilityAllocations = stagingFacilityAllocations.stream()
                                                               .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                               .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                               .collect(Collectors.toList());

        stagingFacilityAllocations = microservice.insertStagingFacilityAllocations(stagingFacilityAllocations);

        return createFacilityAllocationFromStagingList(stagingFacilityAllocations);
    }

    private List<Facility> loadDmlssFacilityNote(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityNote> stagingFacilityNotes = dmlssCommunicationsService.getDmlssFacilityNotes(dodaac);

        stagingFacilityNotes = stagingFacilityNotes.stream()
                                                   .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                   .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                   .collect(Collectors.toList());

        stagingFacilityNotes = microservice.insertStagingFacilityNotes(stagingFacilityNotes);

        return createFacilityNoteFromStagingList(stagingFacilityNotes);
    }

    public List<Attachment> loadDmlssFacilityAttachments(String dodaac, String facilitySerial) {
        List<StagingFacilityAttachment> stagingFacilityAttachments =
                    dmlssCommunicationsService.getDmlssFacilityAttachments(dodaac, facilitySerial);

        if (stagingFacilityAttachments.size() == 0) {
            return new ArrayList<>();
        }
        verifyDodaac(dodaac, stagingFacilityAttachments.stream().map(x -> x.siteDodaac));

        Path sharedFileRoot = Paths.get(fileManagerAdminService.getConfigurationByName(FileManagerConfigQueryOptions.FILE_REPO_SHARED_PATH).value);
        Path dmlssFileDirectory = Paths.get("DMLSSData", "FacilityAttachments", dodaac);

        for (StagingFacilityAttachment stagingFacilityAttachment : stagingFacilityAttachments) {
            Path filename = Paths.get(stagingFacilityAttachment.dmlssFacilitySerial + '_' + stagingFacilityAttachment.siteDodaac + '_' + stagingFacilityAttachment.fileName);
            Path relativePathFilename = dmlssFileDirectory.resolve(filename);
            Path sourcePathFilename = sharedFileRoot.resolve(relativePathFilename);

            try {
                if (sourcePathFilename.toFile().exists() == false) {
                    stagingFacilityAttachment.filePath = "";
                    stagingFacilityAttachment.fileSize = "0";
//                    byte[] dmlssFacilityAttachmentBytes = dmlssCommunicationsService.getDmlssFacilityAttachmentBytes(stagingFacilityAttachment);
//                    try (FileOutputStream fos = new FileOutputStream(sourcePathFilename.toString())) {
//                        fos.write(dmlssFacilityAttachmentBytes);
//                    }
//                    stagingFacilityAttachment.fileManager = fileManagerAdminService.uploadUnmanagedFileWithName(sourcePathFilename.toString(), dmlssFileDirectory.toString(), stagingFacilityAttachment.fileName);
                }else {
                    stagingFacilityAttachment.fileManager = fileManagerAdminService.uploadUnmanagedFile(sourcePathFilename.toString(), dmlssFileDirectory.toString());
                }
            } catch (Exception e) {
                // Fortify Note: Leaving this as an broad catch exception because the for loop needs to continue processing
                //               after all exceptions.
                logger.error("Error retrieving file {}. {}", sourcePathFilename, e);
            }
        }

        stagingFacilityAttachments = addFacilityAttachmentsToStaging(stagingFacilityAttachments); // create the staging entry

        return createFacilityAttachmentsFromStagingList(stagingFacilityAttachments);              // create the mongo facility attachment
    }


    private List<FacilityFunction> loadDmlssFacilityFunction(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityFunction> stagingFacilityFunctions = dmlssCommunicationsService.getDmlssFacilityFunction(dodaac);

        stagingFacilityFunctions = stagingFacilityFunctions.stream()
                                                           .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                           .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                           .collect(Collectors.toList());

        stagingFacilityFunctions = microservice.insertStagingFacilityFunctions(stagingFacilityFunctions);
        return createFacilityFunctionFromStagingList(stagingFacilityFunctions);
    }

    private List<FacilityConfiguration> loadDmlssFacilityConfiguration(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityConfiguration> stagingFacilityConfigurations = dmlssCommunicationsService.getDmlssFacilityConfiguration(dodaac);

        stagingFacilityConfigurations = stagingFacilityConfigurations.stream()
                                                                     .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                                     .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                                     .collect(Collectors.toList());

        stagingFacilityConfigurations = microservice.insertStagingFacilityConfigurations(stagingFacilityConfigurations);

        return createFacilityConfigurationFromStagingList(stagingFacilityConfigurations);
    }

    private List<FacilityOccupancy> loadDmlssFacilityOccupancy(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityOccupancy> stagingFacilityOccupancies = dmlssCommunicationsService.getDmlssFacilityOccupancy(dodaac);

        stagingFacilityOccupancies = stagingFacilityOccupancies.stream()
                                                               .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                               .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                               .collect(Collectors.toList());

        stagingFacilityOccupancies = microservice.insertStagingFacilityOccupancies(stagingFacilityOccupancies);
        return createFacilityOccupancyFromStagingList(stagingFacilityOccupancies);
    }

    private List<FacilityPermit> loadDmlssFacilityPermit(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityPermit> stagingFacilityPermits = dmlssCommunicationsService.getDmlssFacilityPermit(dodaac);

        stagingFacilityPermits = stagingFacilityPermits.stream()
                                                       .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                       .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                       .collect(Collectors.toList());

        stagingFacilityPermits = microservice.insertStagingFacilityPermits(stagingFacilityPermits);
        return createFacilityPermitFromStagingList(stagingFacilityPermits);
    }

    private List<FacilityReview> loadDmlssFacilityReview(Set<String> newFacilitySerials, String dodaac) {
        List<StagingFacilityReview> stagingFacilityReviews = dmlssCommunicationsService.getDmlssFacilityReview(dodaac);

        stagingFacilityReviews = stagingFacilityReviews.stream()
                                                       .filter(sfa -> sfa.siteDodaac.equalsIgnoreCase(dodaac))
                                                       .filter(sfa -> newFacilitySerials.contains(sfa.dmlssFacilitySerial))
                                                       .collect(Collectors.toList());

        stagingFacilityReviews = microservice.insertStagingFacilityReviews(stagingFacilityReviews);
        return createFacilityReviewFromStagingList(stagingFacilityReviews);
    }

    public void loadFacilitiesFromDmlss(String dodaac, EFacilityMigrationContent facilityMigrationContent) {
        if (StringUtil.isEmptyOrNull(dodaac)) {
            throw new InvalidParameterException("DODAAC must not be null or empty");
        }

        jmsClient.sendTextMessageToQueue(dodaac + ":" + facilityMigrationContent, "AuthoritativeDataManager_Request", AuthoritativeDataManagerMDB.JMS_TYPE_LOAD_FAC_REQUEST, null);
    }

    public void loadDmlssRealPropertyData(String dodaac, EFacilityMigrationContent facilityMigrationContent) {
        loadDmlssInstallation(dodaac);
        loadDmlssInstallationSite(dodaac);

        loadFacilitiesFromDmlss(dodaac, facilityMigrationContent);
    }

    public void processLoadFacilityRequest(String dodaac, EFacilityMigrationContent facilityMigrationContent) {
        String dmlssDodaac = dmlssCommunicationsService.getDmlssDodaac(dodaac);
        logger.info("FI - got Dmlss Dodaac: {}", dmlssDodaac);

        if (!Objects.equals(dmlssDodaac, dodaac)) {
            logger.info("FI - Exiting with exception.  Dmlss dodaac doesn't match expectations");
            throw new ApplicationException(String.format("The Dmlss dodaac requested (%s) doesn't match the actual servers Dodaac (%s)", dodaac, dmlssDodaac));
        }

        logger.info("FI - Deleting existing information for dodaac {}", dodaac);
        microservice.deleteDataBeforeload(dodaac, null, facilityMigrationContent);

        try {
            if (facilityMigrationContent == EFacilityMigrationContent.FACILITY_DATA || facilityMigrationContent == EFacilityMigrationContent.BOTH) {
                logger.info("FI - Loading Facility data");
                List<Facility> newFacilities = loadDmlssFacility(dodaac);

                Set<String> newFacilitySerials = newFacilities.stream().map(facility -> facility.dmlssFacilitySerial.toString()).collect(Collectors.toSet());
                processFacilitySerials(newFacilitySerials, dodaac);

            }

            if (facilityMigrationContent == EFacilityMigrationContent.FACILITY_ATTACHMENTS || facilityMigrationContent == EFacilityMigrationContent.BOTH) {
                logger.info("FI - Loading Facility Attachment data");
                loadDmlssFacilityAttachments(dodaac, null);
            }
            logger.info("FI - Completed all Facility data loads");
        } catch (RealPropertyDataLoadException exception) {
            logger.info("FI - Error during data load.  Error: {}", StringUtil.getExceptionText(exception));
            microservice.deleteDataBeforeload(dodaac, null, facilityMigrationContent);
            logger.info("FI - Removed data due to error condition.  Processing terminated.");
            throw exception;
        }
    }

    public void processFacilitySerials(Set<String> newFacilitySerials, String dodaac) {
        logger.info("FI - Loading Facility Note data");
        loadDmlssFacilityNote(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Allocation data");
        loadDmlssFacilityAllocation(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Function data");
        loadDmlssFacilityFunction(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Configuration data");
        loadDmlssFacilityConfiguration(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Occupancy data");
        loadDmlssFacilityOccupancy(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Permit data");
        loadDmlssFacilityPermit(newFacilitySerials, dodaac);
        logger.info("FI - Loading Facility Review data");
        loadDmlssFacilityReview(newFacilitySerials, dodaac);

    }

    public void loadDmlssFacilityFromDmlss(String dodaac, String facilitySerial, EFacilityMigrationContent facilityMigrationContent) {

        logger.info("FI - Deleting existing information for dodaac {}, {}", dodaac, facilitySerial);
        microservice.deleteDataBeforeload(dodaac, facilitySerial, facilityMigrationContent);

        try {
            if (facilityMigrationContent.includesFacilityData) {
                logger.info("FI - Loading Facility data");
                Set<String> ids = new HashSet<>();
                ids.add(facilitySerial);
                loadDmlssFacility(dodaac, facilitySerial);
                processFacilitySerials(ids, dodaac);
            }

            if (facilityMigrationContent.includesFacilityAttachments) {
                logger.info("FI - Loading Facility Attachment data for {}, {}", dodaac, facilitySerial);
                loadDmlssFacilityAttachments(dodaac, facilitySerial);
            }
            logger.info("FI - Completed all Facility data loads");
        } catch (RealPropertyDataLoadException exception) {
            logger.info("FI - Error during data load.  Error: {}", StringUtil.getExceptionText(exception));
            microservice.deleteDataBeforeload(dodaac, facilitySerial, facilityMigrationContent);
            logger.info("FI - Removed data due to error condition.  Processing terminated.");
            throw exception;
        }


    }

    public List<StagingFacility> getDmlssFacilities(String dodaac) {
        return dmlssCommunicationsService.getDmlssFacility(dodaac);
    }
}
