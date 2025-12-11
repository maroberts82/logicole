package logicole.common.datamodels.abi.staging;

import java.io.Serializable;

public enum EAbiFileType implements Serializable {
    Unknown,
    GhxExport,
    DataQualityIssues,
    DataQualityIssuesResults,
    MmcExceptionResults,
    EditableStagingData,
    EditableStagingDataRejections,
    ApplyImplantAttributeInfoResults,
    ApplyStagingUpdatesToProductionResults,
    ApplyPostProcessingUpdatesResults,
    ApplyUploadedStagingEditsResults,
    UploadCollectionDataResults,
    PackagingWorksheet,
    PackagingWorksheetSummary,
    ApplyPackagingWorksheetRejectionsWorksheet,
    ApplyPackagingWorksheetProcessingSummary,
    ApplyItemResearch,
    ApplyItemResearchFailures,


    SiteCatalogNoABiRecordWorksheet,
    SiteCatalogNoABiRecordWorksheetProcessLog,


    ApplyCommodityTypeAttributeInfoResults,
    ApplyGenericIdUnspscMapAttributeInfoResults,
    ApplyUnspscCriticalItemCategoryMapAttributeInfoResults,
    ApplyUploadedEcriDataResults,
    ApplyNsnsToPackagingRecordsResults,
    MmcExceptionReport,
    PromoteApprovalCandidatesResults,
    ApplyCasingExceptionsResults,
    GhxItemMasterSpreadsheet,
}
