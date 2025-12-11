package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemCatalogImportDataMicroserviceApi;
import logicole.common.datamodels.abi.item.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.CatalogDataLoadService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class ItemCatalogImportDataService extends BaseGatewayService<IItemCatalogImportDataMicroserviceApi> implements IItemTaskRequestDetailCallback{

    @Inject
    private ItemTaskRequestService itemTaskRequestService;
    @Inject
    private ItemCatalogImportDataService itemCatalogImportDataService;

    @Inject
    private CatalogDataLoadService catalogDataLoadService;

    public static final String PROCESS_CATALOG_IMPORT_DATA = "ProcessCatalogImportData";

    public ItemCatalogImportDataService() {
        super("ItemCatalogDataImport");
    }

    public List<CatalogImportData> getAllCatalogImportData() {
        return microservice.getAllCatalogImportData();
    }

    public List<Date> getRequestDateList() {
        return microservice.getRequestDateList();
    }

    public List<CatalogImportData> getCatalogImportDataByRequestDate(Date requestDate) {
        return microservice.getCatalogImportDataByRequestDate(requestDate);
    }

    public CatalogImportData getCatalogImportDataById(String id) {
        return microservice.getCatalogImportDataById(id);
    }

    public List<CatalogImportData> getCatalogImportDataByRequestName(String requestName) {
        return microservice.getCatalogImportDataByRequestName(requestName);
    }

    public List<CatalogImportData> getCatalogImportDataByRequestId(String requestId) {
        return microservice.getCatalogImportDataByRequestId(requestId);
    }

    public CatalogImportData updateCatalogImportData(CatalogImportData catalogUploadData) {
        return microservice.updateCatalogImportData(catalogUploadData);
    }

    public Integer deleteCatalogImportDataByIdList(List<String> idsToDelete) {
        return microservice.deleteCatalogImportDataByIdList(idsToDelete);
    }

    public List<ItemTaskRequestResponse> processCatalogImportDataIdList(List<String> idsToProcess) {
        List<CatalogImportData> recordsToProcess = microservice.getCatalogImportDataByIds(idsToProcess);

        List<ItemTaskRequestResponse> responses = new ArrayList<>();
        for (CatalogImportData record : recordsToProcess) {
            ItemTaskRequest request = null;
            try {
                JSONUtil jsonUtil = new JSONUtil();
                request = new ItemTaskRequest();
                request.requestName = itemTaskRequestService.generateRequestName(PROCESS_CATALOG_IMPORT_DATA);
                request.requestType = PROCESS_CATALOG_IMPORT_DATA;
                request.argumentList.add(jsonUtil.serialize(record));
                request.status = ItemTaskRequest.STATUS_QUEUED;
                request.pkiDn = currentUserBT.getpkiDn();
                request = itemTaskRequestService.saveRequest(request);

                ItemTaskRequestResponse response = new ItemTaskRequestResponse();
                response.requestName = request.requestName;
                response.requestType = request.requestType;

                itemTaskRequestService.sendRequest(request);
                String message = "Process Catalog Upload Request for Item Identifier '" + record.itemId + "' was queued for processing.";
                itemTaskRequestService.addInformationMessage(request.getId(), PROCESS_CATALOG_IMPORT_DATA, message);
                response.notes.add(message);
                responses.add(response);
            } catch (Exception ioe) {
                String message = "Record with Item Identifier '" + record.itemId + "' could not be processed: " + ioe.getMessage();
                this.logger.error(message);
                if ((Objects.nonNull(request)) && (Objects.nonNull(request.getId()))) {
                    itemTaskRequestService.addErrorMessage(request.getId(), PROCESS_CATALOG_IMPORT_DATA, message);
                    itemTaskRequestService.addException(request.getId(), PROCESS_CATALOG_IMPORT_DATA, ioe);
                }
                throw new FatalProcessingException("An error occurred while processing record Item Identifier = '" + record.itemId + "'");
            }

        }
        return responses;
    }

    public void processCatalogImportDataRequest(ItemTaskRequest request) {
        String requestId = request.getId();
        String category = PROCESS_CATALOG_IMPORT_DATA;
        CatalogImportData record = null;
        try {
            itemTaskRequestService.updateStatus(requestId, ItemTaskRequest.STATUS_PROCESSING);
            record = getCatalogImportData(request);
            catalogDataLoadService.buildCatalogForVACustomers(record, requestId, this);
            updateImportDataStatus(record,ItemTaskRequest.STATUS_COMPLETE);
            itemTaskRequestService.updateStatus(requestId, ItemTaskRequest.STATUS_COMPLETE);
        } catch (IOException ioe) {
            itemTaskRequestService.updateStatus(requestId, ItemTaskRequest.STATUS_ERROR);
            String message = "Error processing import request.";
            request = itemTaskRequestService.addErrorMessage(requestId, category, message);
            request = itemTaskRequestService.addException(requestId, category, ioe);
            if (Objects.nonNull(record)) {
                updateImportDataStatus(record, ItemTaskRequest.STATUS_ERROR);
            }
            throw new ApplicationException(message, ioe);
        }
    }

    @Override
    public void addInformation(String id, String informationMessage) {
        itemTaskRequestService.addInformationMessage(id, PROCESS_CATALOG_IMPORT_DATA, informationMessage);
    }

    @Override
    public void addError(String id, String errorMessage) {
        itemTaskRequestService.addErrorMessage(id, PROCESS_CATALOG_IMPORT_DATA, errorMessage);
    }

    @Override
    public void addException(String id, Exception exception) {
        itemTaskRequestService.addException(id, PROCESS_CATALOG_IMPORT_DATA, exception);
    }


    protected void updateImportDataStatus(CatalogImportData record, String status) {
        record.processedDate = new Date();
        record.processingStatus = status;
        record.isProcessed = true;
        itemCatalogImportDataService.updateCatalogImportData(record);
    }

    protected CatalogImportData getCatalogImportData(ItemTaskRequest request) throws IOException {
        String catalogImportDataJson = request.argumentList.get(0);
        JSONUtil jsonUtil = new JSONUtil();
        return jsonUtil.deserialize(catalogImportDataJson, CatalogImportData.class);
    }

}
