package logicole.servers.communications.business;

import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.dmlss.DmlssInventoryRecord;
import logicole.common.datamodels.dmlss.DmlssOrg;
import logicole.common.datamodels.dmlss.DmlssServerConnectivityResult;
import logicole.common.datamodels.dmlss.DmlssServerCriticalItemRequest;
import logicole.common.datamodels.dmlss.DmlssServerRef;
import logicole.common.datamodels.dmlss.EhrSiteCustomerResponseWrapper;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.equipment.request.SiteNerCustomer;
import logicole.common.datamodels.organization.DmlssHost;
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
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.CommunicationException;
import logicole.servers.communications.dao.ISQLDataDmlssDao;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.TransactionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.sql.DataSource;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Set;

@RequestScoped
public class DmlssCommunicationsManager extends BaseHttpTransmitManager {
    @Inject
    private MybatisConnectionFactory connectionFactory;
    @Inject
    private ConfigurationManager configurationManager;

    private static final String DB_DRIVER = "oracle.jdbc.driver.OracleDriver";

    protected SqlSession getSession(DmlssServerRef dmlssServerRef) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();
        if (transmitPropertyRecord.dmlssDbUrlPattern == null || dmlssServerRef.ip == null || dmlssServerRef.hostname == null) {
            String msg = String.format("Values must exist. dmlssDbUrlPattern - %s, ip - %s, hostname - %s",
                    transmitPropertyRecord.dmlssDbUrlPattern, dmlssServerRef.ip, dmlssServerRef.hostname);
            throw new ApplicationException(msg);
        }
        String dbUrl = transmitPropertyRecord.dmlssDbUrlPattern.replaceAll("<ip>", dmlssServerRef.ip)
                .replaceAll("<hostname>", dmlssServerRef.hostname);
        return getSession(dbUrl, configurationManager.getDmlssDbId(), configurationManager.getDmlssDbPw(), 0);
    }

    protected SqlSession getSession(DmlssServerRef dmlssServerRef, int timeoutInMinutes) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();
        if (transmitPropertyRecord.dmlssDbUrlPattern == null || dmlssServerRef.ip == null || dmlssServerRef.hostname == null) {
            String msg = String.format("Values must exist. dmlssDbUrlPattern - %s, ip - %s, hostname - %s",
                    transmitPropertyRecord.dmlssDbUrlPattern, dmlssServerRef.ip, dmlssServerRef.hostname);
            throw new ApplicationException(msg);
        }
        String dbUrl = transmitPropertyRecord.dmlssDbUrlPattern.replaceAll("<ip>", dmlssServerRef.ip)
                .replaceAll("<hostname>", dmlssServerRef.hostname);
        return getSession(dbUrl, configurationManager.getDmlssDbId(), configurationManager.getDmlssDbPw(), timeoutInMinutes);
    }

    protected SqlSession getSession(DmlssHost dmlssHost) {
        TransmitPropertyRecord transmitPropertyRecord = getTransmitPropertyRecord();
        if (transmitPropertyRecord.dmlssDbUrlPattern == null || dmlssHost.ip == null || dmlssHost.hostname == null) {
            String msg = String.format("Values must exist. dmlssDbUrlPattern - %s, ip - %s, hostname - %s",
                    transmitPropertyRecord.dmlssDbUrlPattern, dmlssHost.ip, dmlssHost.hostname);
            throw new ApplicationException(msg);
        }
        String dbUrl = transmitPropertyRecord.dmlssDbUrlPattern.replaceAll("<ip>", dmlssHost.ip)
                .replaceAll("<hostname>", dmlssHost.hostname);
        return getSession(dbUrl, configurationManager.getDmlssDbId(), configurationManager.getDmlssDbPw(), 0);
    }

    protected SqlSession getSession(String url, String username, String password, int timeoutInMinutes) {
        DataSource dataSource = new UnpooledDataSource(DB_DRIVER, url, username, password);

        try {
            TransactionFactory transactionFactory = new JdbcTransactionFactory();
            Environment environment = new Environment("development", transactionFactory, dataSource);
            Configuration configuration = new Configuration(environment);
            if (timeoutInMinutes > 0) {
                configuration.setDefaultStatementTimeout(timeoutInMinutes * 60);
            }
            SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
            return sqlSessionFactory.openSession();
        } catch (Exception e) {
            // Fortify Note: Using broad catch of Exception so we can turn all exceptions into a CommunicationsException.
            logger.error(e.getMessage() + " username:" + username);
            throw new CommunicationException("Unable to establish a SQL Session");
        }
    }

    public EhrSiteCustomerResponseWrapper getCustomerOrgData(DmlssHost dmlssHost) {
        EhrSiteCustomerResponseWrapper wrapper = new EhrSiteCustomerResponseWrapper();

        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            wrapper.ehrSiteCustomers = dao.getDmlssEhrSiteCustomers();
        } catch (ApplicationException e) {
            wrapper.exceptionMessage = e.getMessage();
        }

        return wrapper;
    }

    public List<DmlssOrg> getOrgData(DmlssHost dmlssHost) {
        List<DmlssOrg> orgList;

        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            orgList = dao.getOrgData();
        }

        return orgList;
    }

    public List<StagingInstallation> getDmlssInstallation(DmlssHost dmlssHost) {
        List<StagingInstallation> stagingInstallationList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingInstallationList = dao.getInstallation();
        }
        return stagingInstallationList;
    }

    public List<StagingSite> getDmlssInstallationSite(DmlssHost dmlssHost) {
        List<StagingSite> stagingSites;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingSites = dao.getDmlssInstallationSite();
        }
        return stagingSites;
    }

    public List<StagingFacilityNote> getDmlssFacilityNotes(DmlssHost dmlssHost) {
        List<StagingFacilityNote> stagingFacilityNotes;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityNotes = dao.getFacilityNote();
        }
        return stagingFacilityNotes;

    }

    public List<StagingFacility> getDmlssFacility(DmlssHost dmlssHost) {

        List<StagingFacility> stagingFacilitys;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilitys = dao.getFacility();
        }
        return stagingFacilitys;

    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocation(DmlssHost dmlssHost) {
        List<StagingFacilityAllocation> stagingFacilityAllocations;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityAllocations = dao.getFacilityAllocation();
        }
        return stagingFacilityAllocations;


    }

    public List<StagingFacilityFunction> getDmlssFacilityFunction(DmlssHost dmlssHost) {
        List<StagingFacilityFunction> stagingFacilityFunctionList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityFunctionList = dao.getFacilityFunction();
        }
        return stagingFacilityFunctionList;

    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfiguration(DmlssHost dmlssHost) {
        List<StagingFacilityConfiguration> stagingFacilityConfigurationList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityConfigurationList = dao.getFacilityConfiguration();
        }
        return stagingFacilityConfigurationList;

    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        List<StagingFacilityConfiguration> stagingFacilityConfigurationList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityConfigurationList = dao.getDmlssFacilityConfigurationByFacilityId(facilitySerial);
        }
        return stagingFacilityConfigurationList;

    }

    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancy(DmlssHost dmlssHost) {
        List<StagingFacilityOccupancy> stagingFacilityOccupancyList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityOccupancyList = dao.getFacilityOccupancy();
        }
        return stagingFacilityOccupancyList;

    }

    public List<StagingFacilityOccupancy> getFacilityOccupancyByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        List<StagingFacilityOccupancy> stagingFacilityOccupancyList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityOccupancyList = dao.getFacilityOccupancyByFacilityId(facilitySerial);
        }
        return stagingFacilityOccupancyList;

    }

    public List<StagingFacilityPermit> getDmlssFacilityPermit(DmlssHost dmlssHost) {
        List<StagingFacilityPermit> stagingFacilityPermitList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityPermitList = dao.getFacilityPermit();
        }
        return stagingFacilityPermitList;

    }

    public List<StagingFacilityPermit> getFacilityPermitById(DmlssHost dmlssHost, Integer facilitySerial) {
        List<StagingFacilityPermit> stagingFacilityPermitList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityPermitList = dao.getFacilityPermitById(facilitySerial);
        }
        return stagingFacilityPermitList;

    }

    public List<StagingFacilityReview> getDmlssFacilityReview(DmlssHost dmlssHost) {
        List<StagingFacilityReview> stagingFacilityReviewList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityReviewList = dao.getFacilityReview();
        }
        return stagingFacilityReviewList;

    }

    public List<StagingFacilityAttachment> getDmlssFacilityAttachments(DmlssHost dmlssHost, String facilitySerial) {
        List<StagingFacilityAttachment> stagingFacilityAttachmentList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);

            if (facilitySerial == null) {
                stagingFacilityAttachmentList = dao.getAllFacilityAttachments();
            } else {
                try {
                    Integer intSerial = Integer.valueOf(facilitySerial);
                    stagingFacilityAttachmentList = dao.getFacilityAttachments(intSerial);
                } catch (NumberFormatException e) {
                    throw new ApplicationException("invalid Facility serial - " + facilitySerial, e);
                }
            }
        }
        return stagingFacilityAttachmentList;

    }

    public byte[] getDmlssFacilityAttachmentBytes(DmlssHost dmlssHost, String facilitySerial, String facilityFileSerial) {
        byte[] facilityAttachmentBytes = null;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            facilityAttachmentBytes = dao.getFacilityAttachmentBytes(Integer.valueOf(facilitySerial), Integer.valueOf(facilityFileSerial));
        }

        return facilityAttachmentBytes;
    }

    public String testConnectivity(DmlssHost dmlssHost) {
        String testResult;

        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            testResult = dao.testConnectivity();
        }

        return testResult;
    }

    public List<EquipmentRecord> getDmlssEquipmentRecords(DmlssServerRef dmlssServerRef, Date equipmentLastSyncTime, Integer timeoutInMinutes) {
        Instant equipmentLastSyncTimeInstant;

        equipmentLastSyncTimeInstant = equipmentLastSyncTime.toInstant();
        OffsetDateTime odt = equipmentLastSyncTimeInstant.atOffset(ZoneOffset.UTC);
        DateTimeFormatter f = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"); // format Oracle wants
        String updateDate = odt.format(f);

        List<EquipmentRecord> equipmentRecords;
        try (SqlSession session = getSession(dmlssServerRef, timeoutInMinutes)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            equipmentRecords = dao.getDmlssEquipmentRecords(updateDate);
        }
        return equipmentRecords;
    }

    public DmlssServerConnectivityResult testConnectivity(DmlssServerRef dmlssServerRef) {
        DmlssServerConnectivityResult result = new DmlssServerConnectivityResult();

        try (SqlSession session = getSession(dmlssServerRef)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            String testResult = dao.testConnectivity();
            result.status = DmlssServerConnectivityResult.EStatus.Succeeded;
        } catch (ApplicationException e) {
            result.status = DmlssServerConnectivityResult.EStatus.Failed;
            result.errorMessage = e.getMessage();
        }

        return result;
    }

    public List<DmlssInventoryRecord> getCriticalInventoryItemsFromDmlss(DmlssServerCriticalItemRequest request) {
        List<DmlssInventoryRecord> dmlssInventoryRecords;

        DmlssServerRef dmlssServerRef = request.dmlssServerRef;
        Set<Integer> itemSerials = request.itemSerials;


        try (SqlSession session = getSession(dmlssServerRef, request.timeoutInMinutes)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            dmlssInventoryRecords = dao.getDmlssInventoryByItemSerials(itemSerials);
        } catch (Exception e) {
            // Fortify Note: Using the broad catch of Exception so we can turn any exceptions into CommunicationException.
            throw new CommunicationException(e);
        }

        return dmlssInventoryRecords;
    }

    public List<StagingFacility> getDmlssFacilityRecord(DmlssHost dmlssHost, Integer facilitySerial) {

        List<StagingFacility> stagingFacilitys;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilitys = dao.getDmlssFacilityRecord(facilitySerial);
        }
        return stagingFacilitys;
    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocationRecord(DmlssHost dmlssHost, Integer allocSerial) {
        List<StagingFacilityAllocation> stagingFacilityAllocations;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityAllocations = dao.getDmlssFacilityAllocationRecord(allocSerial);
        }
        return stagingFacilityAllocations;
    }

    public List<StagingFacilityAllocation> getDmlssFacilityAllocationByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        List<StagingFacilityAllocation> stagingFacilityAllocations;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityAllocations = dao.getDmlssFacilityAllocationByFacilityId(facilitySerial);
        }
        return stagingFacilityAllocations;
    }

    public List<StagingFacilityConfiguration> getDmlssFacilityConfigurationRecord(DmlssHost dmlssHost, Integer configSerial) {
        List<StagingFacilityConfiguration> stagingFacilityConfigurationList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityConfigurationList = dao.getDmlssFacilityConfigurationRecord(configSerial);
        }
        return stagingFacilityConfigurationList;
    }

    public List<StagingFacilityOccupancy> getDmlssFacilityOccupancyRecord(DmlssHost dmlssHost, Integer occupancySerial) {
        List<StagingFacilityOccupancy> stagingFacilityOccupancyList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityOccupancyList = dao.getDmlssFacilityOccupancyRecords(occupancySerial);
        }
        return stagingFacilityOccupancyList;
    }

    public List<StagingFacilityPermit> getDmlssFacilityPermitRecord(DmlssHost dmlssHost, Integer facilitySerial, String permitNumber) {
        List<StagingFacilityPermit> stagingFacilityPermitList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityPermitList = dao.getDmlssFacilityPermitRecord(facilitySerial, permitNumber);
        }
        return stagingFacilityPermitList;
    }

    public boolean doesPermitAlreadyExist(DmlssHost dmlssHost, Integer facilitySerial, String permitNumber) {
        boolean doesPermitAlreadyExist = false;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            List<StagingFacilityPermit> permits = dao.getBasicFacilityPermits(facilitySerial, permitNumber);
            doesPermitAlreadyExist = (permits.isEmpty() == false);
        }
        return doesPermitAlreadyExist;
    }

    public List<StagingFacilityReview> getDmlssFacilityReviewRecord(DmlssHost dmlssHost, Integer facilitySerial, String eventTypeCode) {
        List<StagingFacilityReview> stagingFacilityReviewList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityReviewList = dao.getDmlssFacilityReviewRecord(facilitySerial, eventTypeCode);
        }
        return stagingFacilityReviewList;
    }

    public List<StagingFacilityReview> getDmlssFacilityReviewRecordByDesc(DmlssHost dmlssHost, Integer facilitySerial, String eventTypeDesc) {
        List<StagingFacilityReview> stagingFacilityReviewList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityReviewList = dao.getDmlssFacilityReviewRecordByDesc(facilitySerial, eventTypeDesc);
        }
        return stagingFacilityReviewList;
    }

    public List<StagingFacilityReview> getDmlssFacilityReviewRecordsByFacilityId(DmlssHost dmlssHost, Integer facilitySerial) {
        List<StagingFacilityReview> stagingFacilityReviewList;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            stagingFacilityReviewList = dao.getDmlssFacilityReviewRecordsByFacilityId(facilitySerial);
        }
        return stagingFacilityReviewList;
    }

    public List<SiteNerCustomer> getSiteNerCustomer(DmlssHost dmlssHost) {
        List<SiteNerCustomer> customerOrgList;

        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            customerOrgList = dao.getSiteNerCustomer();
        }
        return customerOrgList;
    }

    public String getDmlssDodaac(DmlssHost dmlssHost) {
        String dmlssDodaac = null;
        try (SqlSession session = getSession(dmlssHost)) {
            ISQLDataDmlssDao dao = connectionFactory.getIDmlssDao(session);
            dmlssDodaac = dao.getDmlssDodaac();
        }
        return dmlssDodaac;
    }

}
