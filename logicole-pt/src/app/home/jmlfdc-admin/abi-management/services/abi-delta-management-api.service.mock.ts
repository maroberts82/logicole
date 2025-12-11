import {of} from 'rxjs';

export class AbiDeltaManagementApiServiceMock {

  public goToPageIndex(pageIndex: number): void {

  }

  public setInitialRecord(record: any): void {
  }

  public resetSelectedRecord() {
  }

  public selectedRecordHasChanges(): boolean {
    return true;
  }

  public searchRecords(filterData) {
    return of();
  }

  public getRecordById(id: string) {
    return of();
  }

  public updateRecord(updatedRecord) {
    return of();
  }

  public autoMoveDeltaToStaging() {
    return of();
  }

  public getDeltaRequestStatusList() {
    return of();
  }

  public autoPurgeOldRequests() {
    return of();
  }

  public getPriorDeltaRequestCount(olderThanDays: number) {
    return of();
  }

  public getDeltaRequestStatus(deltaRequestId: string) {
    return of();
  }

  public getDeltaRecordCounts() {
    return of();
  }

  public deleteDeltaRequest(deltaRequestId: string) {
    return of();
  }

  public deletePriorDeltaRequests(olderThanDays: number) {
    return of();
  }

  public validateRecordForStaging(recordRequestingValidation: any) {
    return of();
  }

  public getDeltaUpdateInformation(deltaRecordId: string) {
    return of();
  }

  public updateStagingRecord(stagingRecordId: string, updatedRecord: any) {
    return of();
  }

  public insertStagingRecord(deltaRecord: any) {
    return of();
  }

  public discardDeltaRecord(deltaRecordId: string) {
    return of();
  }

  public applyIndexToPackagingEntries() {
  }

  public removeIndexFromPackagingEntries() {
  }

  public removeIndexFromPackagingEntriesOnRecord(record: any) {
  }

  public createOverriddenFieldsLookup(): void {
  }

}

