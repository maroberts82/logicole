package logicole.common.datamodels.abi.staging;

import java.util.ArrayList;
import java.util.List;

public class ABiManagerItemResearchUploadFileBuilder{

    public ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder;
    public ABiManagerUploadFileBuilder aBiManagerUploadFailuresFileBuilder;
    public List<ABiCatalogStagingItemResearchRecordSummary> updatedItemResearchRecords = new ArrayList<ABiCatalogStagingItemResearchRecordSummary>();

    public ABiManagerItemResearchUploadFileBuilder(){

    }

    public ABiManagerItemResearchUploadFileBuilder(ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder, ABiManagerUploadFileBuilder aBiManagerUploadFailuresFileBuilder) {
        this.aBiManagerUploadFileBuilder = aBiManagerUploadFileBuilder;
        this.aBiManagerUploadFailuresFileBuilder = aBiManagerUploadFailuresFileBuilder;
    }

    public boolean add (ABiCatalogStagingItemResearchRecordSummary record){
        return updatedItemResearchRecords.add(record);
    }

}
