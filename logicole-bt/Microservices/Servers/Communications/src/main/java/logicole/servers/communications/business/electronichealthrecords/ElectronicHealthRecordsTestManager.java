package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EhrTestStatusRecordDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class ElectronicHealthRecordsTestManager extends BaseManager {
    private static final String MESSAGE_PART = "DODAAC = %s\r\n" +
        "Customer Account ID = %s\r\n" +
        "Purchase Order Status Type = %s\r\n" +
        "Purchase Order Number = %s\r\n" +
        "Result = %s";

    @Inject
    private EhrTestStatusRecordDao ehrTestStatusRecordDao;
    @Inject
    private JSONUtil jsonUtil;

    public List<EhrTestStatusRecord> getTestStatusRecordsByDateRange(Date startDate, Date endDate) {
        return ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByDodaac(Date startDate, Date endDate, String dodaac) {
        return ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate, dodaac);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByCustomer(Date startDate,
                                                                    Date endDate,
                                                                    String dodaac,
                                                                    String customerId) {
        return ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate, dodaac, customerId);
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgementTest(PurchaseOrderStatus status) {
        EhrTestStatusRecord ehrTestStatusRecord = null;
        String message;
        EhrRequestResponse requestResponse = new EhrRequestResponse();
        requestResponse.stagingRequestId = UUID.randomUUID().toString();

        try {
            message = jsonUtil.serialize(status);
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Acknowledgement successful.";
        } catch (IOException ex) {
            message = String.format("ERROR: Could not process PO ACK.\r%nExceptionType: %s\r%n%s",
                ex.getClass().getName(), StringUtil.getExceptionText(ex,  true));
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Acknowledgement failed.";
        } finally {
            ehrTestStatusRecordDao.insert(ehrTestStatusRecord);
            logger.info(String.format("Test EHR Purchase Order Acknowledgement: \r%n" +
                    MESSAGE_PART,
                status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                requestResponse.notes));
        }

        return requestResponse;
    }

    public EhrRequestResponse processPurchaseOrderChangeTest(PurchaseOrderStatus status) {
        EhrTestStatusRecord ehrTestStatusRecord = null;
        String message;
        EhrRequestResponse requestResponse = new EhrRequestResponse();
        requestResponse.stagingRequestId = UUID.randomUUID().toString();

        try {
            message = jsonUtil.serialize(status);
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Change Notice successful.";
        } catch (IOException ex) {
            message = String.format("ERROR: Could not process PO Change Notice.\r%nExceptionType: %s\r%n%s",
                ex.getClass().getName(), StringUtil.getExceptionText(ex,  true));
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Change Notice failed.";
        } finally {
            ehrTestStatusRecordDao.insert(ehrTestStatusRecord);
            logger.info(String.format("Test EHR Purchase Order Change Notice: \r\n" +
                    MESSAGE_PART,
                status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                requestResponse.notes));
        }

        return requestResponse;
    }

    public EhrRequestResponse processShippingNoticeTest(PurchaseOrderStatus status) {
        EhrTestStatusRecord ehrTestStatusRecord = null;
        String message;
        EhrRequestResponse requestResponse = new EhrRequestResponse();
        requestResponse.stagingRequestId = UUID.randomUUID().toString();
        requestResponse.notes = "Test EHR Purchase Order Shipping Notice successful.";

        try {
            message = jsonUtil.serialize(status);
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Shipping Notice successful.";
        } catch (IOException ex) {
            message = String.format("ERROR: Could not process PO Ship Notice.\r%nExceptionType: %s\r%n%s",
                ex.getClass().getName(), StringUtil.getExceptionText(ex,  true));
            ehrTestStatusRecord = createRecordToInsert(status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                message);
            requestResponse.notes = "Test EHR Purchase Order Shipping Notice failed.";
        } finally {
            ehrTestStatusRecordDao.insert(ehrTestStatusRecord);
            logger.info(String.format("Test EHR Purchase Order Change Notice: \r\n" +
                    MESSAGE_PART,
                status.dodaac,
                status.customerAccountId,
                status.purchaseOrderStatusType,
                status.purchaseOrderNumber,
                requestResponse.notes));
        }

        return requestResponse;
    }

    protected EhrTestStatusRecord createRecordToInsert(String dodaac,
                                                    String customerAccountId,
                                                    String purchaseOrderStatusType,
                                                    String purchaseOrderNumber,
                                                    String message) {
        EhrTestStatusRecord ehrTestStatusRecord = new EhrTestStatusRecord();
        ehrTestStatusRecord.entryDate = new Date();
        ehrTestStatusRecord.dodaac = dodaac;
        ehrTestStatusRecord.customerAccountId = customerAccountId;
        ehrTestStatusRecord.purchaseOrderStatusType = purchaseOrderStatusType;
        ehrTestStatusRecord.purchaseOrderNumber = purchaseOrderNumber;
        ehrTestStatusRecord.message = message;

        return ehrTestStatusRecord;
    }
}
