import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';

@Injectable()
export class AbiStagingMoveRecordsApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_STAGING_MOVE_RECORDS_API, logger, http, authenticationService, loaderService);
  }

  public getStagingRecordsMatchingSiteCatalogCount() {
    return this.get('getStagingRecordsMatchingSiteCatalogCount');
  }

  public getStagingRecordsMatchingSiteCatalogList(startIndex: number, numEntriesToReturn: number) {
    return this.get(`getStagingRecordsMatchingSiteCatalogList?startIndex=${startIndex}&numEntriesToReturn=${numEntriesToReturn}`);
  }

  public getStagingRecordsMatchingSiteCatalogProductSeqIdCount() {
    return this.get('getStagingRecordsMatchingSiteCatalogProductSeqIdCount');
  }

  public markStagingRecordsMatchingSiteCatalogProdSeqIdForProduction() {
    return this.get('markStagingRecordsMatchingSiteCatalogProdSeqIdForProduction');
  }

  public moveStagingRecordsToProduction(idList: Array<string>) {
    return this.post('moveStagingRecordsToProduction', idList);
  }

  public moveApprovedStagingRecordsToProduction() {
    return this.get('moveApprovedStagingRecordsToProduction');
  }
}
