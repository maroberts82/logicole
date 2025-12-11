import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {Injectable} from '@angular/core';

@Injectable()
export class AbiStagingJoinManagementApiService extends ApiService {
  public joinStagingRecordsState: any = null;
  public showFinalizeMergedRecordButton: boolean;
  public showSaveMergedRecordButton: boolean;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_STAGING_JOIN_API, logger, http, authenticationService, loaderService);
  }

  public getMergePossibilitiesByMmc() {
    return this.get('getMergePossibilitiesByMmc');
  }

  public initiateJoinRecordProcess(initiateJsonSettings) {
    return this.post('initiateJoinRecordProcess', initiateJsonSettings);
  }

  public processJoinRecordCommand(joinRecordCommand) {
    return this.post('processJoinRecordCommand', joinRecordCommand, true);
  }

  public getJoinStagingRecordsState(masterRecordId: string) {
    return this.get(`getJoinStagingRecordsState?masterRecordId=${masterRecordId}`);
  }

  public undoMerge(masterRecordId: string) {
    return this.get(`undoMerge?masterRecordId=${masterRecordId}`);
  }

  public getMergedRecordList(filterData: string) {
    return this.get(`getMergedRecordList?filterData=${filterData}`);
  }

  public getRecordIdentifier(index: number): string {
    return 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.substring(index, index + 1);
  }

  public deleteMergeInitiatedRecord(masterRecordId: string) {
    return this.get(`deleteMergeInitiatedRecord?masterRecordId=${masterRecordId}`);
  }
}
