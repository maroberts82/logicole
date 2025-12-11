import {of} from 'rxjs';


export class AbiStagingJoinManagementApiServiceMock {
  public joinStagingRecordsState: any = null;
  public showFinalizeMergedRecordButton: boolean;
  public showSaveMergedRecordButton: boolean;


  public getMergePossibilitiesByMmc() {
    return of();
  }

  public initiateJoinRecordProcess(initiateJsonSettings) {
    return of();
  }

  public processJoinRecordCommand(joinRecordCommand) {
    return of();
  }

  public getJoinStagingRecordsState(masterRecordId: string) {
    return of();
  }

  public undoMerge(masterRecordId: string) {
    return of();
  }

  public getMergedRecordList(filterData: string) {
    return of();
  }

  public getRecordIdentifier(index: number): string {
    return 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.substring(index, index + 1);
  }

  public deleteMergeInitiatedRecord(masterRecordId: string) {
    return of();
  }
}
