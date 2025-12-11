package logicole.common.datamodels.abi.staging;

import logicole.common.datamodels.abi.types.StagingUploadUpdateResult;
import logicole.common.datamodels.product.ProductSeqIdInfo;

import java.util.List;

public class ABiManagerUploadFileBuilder {

    public String category;
    public String requestId;
    public String fileName;
    public EAbiFileType abiFileType;
    public String exceptionFilename;
    public StagingRequest stagingRequest;
    public List<ProductSeqIdInfo> productSeqIdInfoList;
    public StagingUploadUpdateResult stagingUploadUpdateResult;
    public ABiCatalogRecordUpdate aBiCatalogRecordUpdate;

    public ABiManagerUploadFileBuilder() {
    }

    public ABiManagerUploadFileBuilder(String category, String requestId, String fileName, EAbiFileType abiFileType, String exceptionFilename, StagingRequest stagingRequest,
                                       List<ProductSeqIdInfo> productSeqIdInfoList, StagingUploadUpdateResult stagingUploadUpdateResult, ABiCatalogRecordUpdate aBiCatalogRecordUpdate) {
        this.category = category;
        this.requestId = requestId;
        this.fileName = fileName;
        this.abiFileType = abiFileType;
        this.exceptionFilename = exceptionFilename;
        this.stagingRequest = stagingRequest;
        this.productSeqIdInfoList = productSeqIdInfoList;
        this.stagingUploadUpdateResult = stagingUploadUpdateResult;
        this.aBiCatalogRecordUpdate = aBiCatalogRecordUpdate;
    }
}
