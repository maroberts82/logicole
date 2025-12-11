import {ViewModeType} from '../models/view-mode-type.enum';
import {MatchOptionType} from '../models/match-option-type.enum';
import {Observable, of} from 'rxjs';
import {AbiCatalogStagingRecord} from '../models/abi-catalog-staging-record.model';
import {AbiCatalogStatistics} from '../models/abi-catalog-statistics.model';
import {FileRef} from '@lc-app-models';


export class AbiStagingManagementApiServiceMock {
  public lastViewMode: string = null;
  public lastMatchOption: string = null;
  public lastPageNumber: any;
  public lastRowsPerPage: any;
  public packagingEditModeEnabled: boolean = false;
  public allowPublishedRecordEditing: boolean = false;

  constructor() {
  }

  public goToPageIndex(pageIndex: number): void {

  }

  public setInitialRecord(record: any): void {

  }

  public resetSelectedRecord(): void {

  }

  public selectedRecordHasChanges(): boolean {
    return true;
  }

  public updateProductsDataRecord(updatedRecord: any): void {

  }

  public searchRecords(mode: string, matchOption: string, filterData: string): Observable<AbiCatalogStagingRecord[]> {
    return of();
  }

  public getRecordById(id: string) {
    return of();
  }

  public updateRecord(updatedRecord) {
    return of();
  }

  public createRecord() {
    return of();
  }

  public deleteRecord(recordToDelete) {
    return of();
  }

  public getStatistics(): Observable<AbiCatalogStatistics> {
    return of(new AbiCatalogStatistics());
  }

  public canRecordBeApproved(recordToApprove) {
    return of();
  }

  public requestApprovalForRecord(recordRequestingApproval) {
    return of();
  }

  public approveRecord(recordToApprove) {
    return of();
  }

  public markRecordIncomplete(id: string) {
    return of();
  }

  public generateGHXItemMasterSpreadsheet() {
    return of();
  }

  public generateMmcExceptionReport() {
    return of();
  }

  public getStagingRequests(showSubtasks: boolean) {
    return of();
  }

  public autoPurgeOldRequests() {
    return of();
  }

  public getPriorStagingRequestCount(olderThanDays: number) {
    return of();
  }

  public deleteStagingRequest(stagingRequestId: string) {
    return of();
  }

  public deletePriorStagingRequests(olderThanDays: number) {
    return of();
  }

  public getDownloadFiles() {
    return of();
  }

  public downloadABiFile(id) {
    return of();
  }

  public deleteABiFile(id) {
    return of();
  }

  public getScriptProExtractUploadRelativePath() {
    return of();
  }

  public getGhxExtractUploadRelativePath() {
    return of();
  }

  public applyStagingChangesToProduction(startIndex: number, finalEndIndex: number, chunkSize: number) {
    return of();
  }

  public getInUseRecordsCount() {
    return of();
  }

  public updateStagingImplantAttributes() {
    return of();
  }

  public updateCommodityTypeAttributes() {
    return of();
  }

  public updateGenericIdUnspscMapAttributes() {
    return of();
  }

  public applyNsnsToPackagingRecords() {
    return of();
  }

  public promoteApprovalCandidates(catalogSource: string) {
    return of();
  }

  public generateStagingEditingSpreadsheet(mode: string, matchOption: string, filterData: string) {
    return of();
  }

  public generatePackagingWorksheet(mode: string, matchOption: string, filterData: string) {
    return of();
  }

  public generateSiteCatalogNoABiRecordWorksheet(minimumGroupSize: number, minimumOrderAmount: number, mmcIdExists: boolean, manufacturerNameRange: string) {
    return of();
  }

  public validateRecord(record) {
    return of();
  }

  public setLastViewModeByViewModeType(viewMode: ViewModeType) {

  }

  public setLastMatchOptionByMatchOptionType(matchOption: MatchOptionType) {

  }

  public getLastViewMode(): string {
    return 'this.lastViewMode';
  }

  public getLastMatchOption(): string {
    return 'this.lastMatchOption';
  }

  public getViewModeStrings(): Array<string> {
    const viewModeStrings: Array<string> = [];
    viewModeStrings.push('Show In Use Records');
    viewModeStrings.push('Show Incomplete Records');
    viewModeStrings.push('Show Incomplete In Use Records');
    viewModeStrings.push('Show Merged Records');
    viewModeStrings.push('Show Records Being Merged');
    viewModeStrings.push('Show Records Pending Approval');
    viewModeStrings.push('Show Approved Records');
    viewModeStrings.push('Show Published Records');
    viewModeStrings.push('Show All Records');
    return viewModeStrings;
  }

  public getBusinessTierSearchMode(viewModeString: string): string {
    let mode: string;
    switch (viewModeString) {
      case 'Show In Use Records':
        mode = 'IN_USE';
        break;
      case 'Show Incomplete Records':
        mode = 'INCOMPLETE';
        break;
      case 'Show Incomplete In Use Records':
        mode = 'INCOMPLETE_IN_USE';
        break;
      case 'Show Merged Records':
        mode = 'MERGED';
        break;
      case 'Show Records Being Merged':
        mode = 'MERGING';
        break;
      case 'Show Records Pending Approval':
        mode = 'PENDING_APPROVAL';
        break;
      case 'Show Approved Records':
        mode = 'APPROVED';
        break;
      case 'Show Published Records':
        mode = 'PUBLISHED';
        break;
      case 'Show All Records':
      default:
        mode = 'ALL';
        break;
    }
    return mode;
  }

  public getMatchOptionStrings(): Array<string> {
    const matchOptionStrings: Array<string> = [];
    matchOptionStrings.push('Contains');
    matchOptionStrings.push('Begins With');
    matchOptionStrings.push('Ends With');
    return matchOptionStrings;
  }

  public getBusinessTierMatchOption(matchOptionString: string): string {
    let option: string;
    switch (matchOptionString) {
      case 'Contains':
        option = 'CONTAINS';
        break;
      case 'Begins With':
        option = 'BEGINS_WITH';
        break;
      case 'Ends With':
        option = 'ENDS_WITH';
        break;
      default:
        option = 'CONTAINS';
        break;
    }
    return option;
  }

  public convertViewModeStringToType(viewModeString: string): ViewModeType {
    let retVal: ViewModeType = ViewModeType.ShowAll;
    switch (viewModeString) {
      case 'Show Incomplete Records':
        retVal = ViewModeType.ShowIncomplete;
        break;
      case 'Show Records Being Merged':
        retVal = ViewModeType.ShowMerging;
        break;
      case 'Show Records Pending Approval':
        retVal = ViewModeType.ShowPendingApproval;
        break;
      case 'Show Approved Records':
        retVal = ViewModeType.ShowApproved;
        break;
      case 'Show Published Records':
        retVal = ViewModeType.ShowPublished;
        break;
      case 'Show In Use Records':
        retVal = ViewModeType.ShowInUse;
        break;
      case 'Show Merged Records':
        retVal = ViewModeType.ShowMerged;
        break;
      case 'Show All Records':
        retVal = ViewModeType.ShowAll;
        break;
    }
    return retVal;
  }

  public convertViewModeTypeToString(viewModeType: ViewModeType): string {
    let retVal: string = '';
    switch (viewModeType) {
      case ViewModeType.ShowIncomplete:
        retVal = 'Show Incomplete Records';
        break;
      case ViewModeType.ShowMerging:
        retVal = 'Show Records Being Merged';
        break;
      case ViewModeType.ShowPendingApproval:
        retVal = 'Show Records Pending Approval';
        break;
      case ViewModeType.ShowApproved:
        retVal = 'Show Approved Records';
        break;
      case ViewModeType.ShowPublished:
        retVal = 'Show Published Records';
        break;
      case ViewModeType.ShowMerged:
        retVal = 'Show Merged Records';
        break;
      case ViewModeType.ShowInUse:
        retVal = 'Show In Use Records';
        break;
      case ViewModeType.ShowAll:
      default:
        retVal = 'Show All Records';
        break;
    }
    return retVal;
  }

  public convertMatchOptionTypeToString(matchOptionType: MatchOptionType): string {
    let retVal: string = '';
    switch (matchOptionType) {
      case MatchOptionType.BeginsWith:
        retVal = 'Begins With';
        break;
      case MatchOptionType.EndsWith:
        retVal = 'Ends With';
        break;
      case MatchOptionType.Contains:
        retVal = 'Contains';
        break;
    }
    return retVal;
  }

  public applyIndexToPackagingEntries() {
  }

  public removeIndexFromPackagingEntries() {

  }

  public removeIndexFromPackagingEntriesOnRecord(record: any) {

  }

  private clearIndexFromPackaging(packagingArray: Array<any>): void {

  }

  public getFileRefsByIds(fileIds: string[]): Observable<FileRef[]> {
    return of([]);
  }
}
