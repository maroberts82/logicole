import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '../../../../constants';

@Injectable()
export class AbiSearchAndReplaceManagementApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_STAGING_API, logger, http, authenticationService, loaderService);
  }

  public searchForWordInStagingRecords(searchType: string, searchString: string, matchEntireAttribute: boolean) {
    return this.get(`searchForWordInStagingRecords?searchType=${searchType}&searchString=${encodeURIComponent(searchString)}&matchEntireAttribute=${matchEntireAttribute}`);
  }

  public replaceWordInStagingRecords(searchType: string, oldString: string, newString: string, matchEntireAttribute: boolean) {
    const query = 'replaceWordInStagingRecords?' +
      'searchType=' + searchType +
      '&oldString=' + encodeURIComponent(oldString) +
      '&newString=' + encodeURIComponent(newString) +
      '&matchEntireAttribute=' + matchEntireAttribute;
    return this.get(query);
  }

  public getRecordsInIdList(searchType: string, idList: Array<string>) {
    return this.post(`getRecordsInIdList?searchType=${searchType}`, idList);
  }
}
