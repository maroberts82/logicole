export class StagingRequestType {
  public static readonly GHX_DATA_EXPORT: string = 'GhxDataExport';
  public static readonly MMC_EXCEPTION_REPORT: string = 'mmcExceptionReport';
  public static readonly APPLY_STAGING_CHANGES_TO_PRODUCTION: string = 'applyStagingUpdates';
  public static readonly UPDATE_STAGING_IMPLANT_ATTRIBUTE: string = 'updateImplantStaging';
  public static readonly OFFLINE_EDITING_SPREADSHEET: string = 'offlineEditingSpreadsheet';
  public static readonly PACKAGING_WORKSHEET: string = 'gtinPackagingWorksheet';
  public static readonly SITE_CATALOG_NO_ABI_RECORD_WORKSHEET: string = 'siteCatalogNoABiRecordWorksheet';
  public static readonly UPDATE_GENERIC_ID_UNSPSC_MAP_ATTRIBUTE: string = 'updateGenericIdUnspscMapStaging';
  public static readonly UPDATE_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP_ATTRIBUTE: string = 'updateCriticalItemCategoryUnspscMapStaging';
  public static readonly APPLY_NSNS_TO_PACKAGING_RECORDS: string = 'applyNsnsToPackagingRecords';
  public static readonly PROMOTE_APPROVAL_CANDIDATES: string = 'promoteApprovalCandidates';
  public static readonly APPLY_CASING_EXCEPTIONS: string = 'applyCasingExceptions';
}
