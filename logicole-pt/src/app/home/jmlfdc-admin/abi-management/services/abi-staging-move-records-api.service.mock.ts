import {of} from 'rxjs';

export class AbiStagingMoveRecordsApiServiceMock {


  public getStagingRecordsMatchingSiteCatalogCount() {
    return of();
  }

  public getStagingRecordsMatchingSiteCatalogList(startIndex: number, numEntriesToReturn: number) {
    return of();
  }

  public getStagingRecordsMatchingSiteCatalogProductSeqIdCount() {
    return of();
  }

  public markStagingRecordsMatchingSiteCatalogProdSeqIdForProduction() {
    return of();
  }

  public moveStagingRecordsToProduction(idList: Array<string>) {
    return of();
  }

  public moveApprovedStagingRecordsToProduction() {
    return of();
  }
}
