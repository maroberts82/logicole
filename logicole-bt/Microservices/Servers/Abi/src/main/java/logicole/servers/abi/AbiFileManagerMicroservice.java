package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiFileManagerMicroserviceApi;
import logicole.common.datamodels.abi.staging.EABiUploadType;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.ABiFileManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;

@ApplicationScoped
public class AbiFileManagerMicroservice extends Microservice implements IAbiFileManagerMicroserviceApi {
    @Inject
    private ABiFileManager abiFileManager;

    public AbiFileManagerMicroservice() {
        super("ABi File Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiFileManager;
    }

    @Override
    @ApiOperation(value = "Delete the upload history", notes = "The return value will be the number of records deleted.")
    public Integer deleteUploadHistory() {
        return abiFileManager.deleteUploadHistory();
    }

    @Override
    @ApiOperation(value = "Logs message for uploading", notes = "These logs are used for display within Abi")
    public void logUploadMessage(String message) {
        abiFileManager.logUploadMessage(message);
    }

    @Override
    @ApiOperation(value = "Logs error message for uploading", notes = "These logs are used for display within Abi")
    public void logUploadError(String message, Exception ex) {
        abiFileManager.logUploadError(message, ex);
    }

    @Override
    @ApiOperation(value = "validates the upload scriptPro file is correctly formatted to json standards")
    public boolean validateScriptProUploadFile(String uploadedFileName, String tempFileName) throws ApplicationException {
        return abiFileManager.validateScriptProUploadFile(uploadedFileName, tempFileName);
    }

    @Override
    @ApiOperation(value = "converts the gives tab value spreadsheet data to json format")
    public void convertTsvToJson(String uploadedFileName, String tempFileName) throws IOException, ApplicationException {
        abiFileManager.convertTsvToJson(uploadedFileName, tempFileName, true);
    }

    @Override
    @ApiOperation(value = "process file uploads for all non GHX and scriptPro type files")
    public FileManager processDataUpdateUploadFile(EABiUploadType abiUploadType, String uploadedFileName, String tempFileName) throws ApplicationException, IOException {
        return abiFileManager.processDataUpdateUploadFile(abiUploadType, uploadedFileName, tempFileName);
    }

    }
