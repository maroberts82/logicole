import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '../../../../constants';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';

@Injectable()
export class AbiFileManagerApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_FILE_MANAGER_API, logger, http, authenticationService, loaderService);
  }

  public getUploadUrl(uploadType: string): string {
    return `abi/filemanager/uploadABiFile?abiUploadType=${uploadType}`;
  }

  public deleteUploadHistory(): any {
    return this.get('deleteUploadHistory');
  }
}
