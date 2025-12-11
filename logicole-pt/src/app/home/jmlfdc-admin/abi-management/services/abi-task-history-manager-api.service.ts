import {Injectable} from '@angular/core';
import {ApiConstants} from '../../../../constants';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';

@Injectable()
export class AbiTaskHistoryManagerApiService extends ApiService {
  private serviceName: string = 'ABiTaskHistoryManagerService';

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_TASK_HISTORY_MANAGER_API, logger, http, authenticationService, loaderService);
  }

  public getTaskHistoryByCategory(category: string) {
    this.logger.debug('%s - Calling getTaskHistoryByCategory REST method.', this.serviceName);
    return this.get(`getTaskHistoryByCategory?category=${category}`);
  }

  public getTaskHistoryByRequestId(requestId: string) {
    this.logger.debug('%s - Calling getTaskHistoryByRequestId REST method.', this.serviceName);
    return this.get(`getTaskHistoryByRequestId?requestId=${requestId}`);
  }

  public getTaskHistoryCategories() {
    this.logger.debug('%s - Calling getLoggingCategories REST method.', this.serviceName);
    return this.get('getLoggingCategories');
  }

  public getTaskHistoryByCategoryRecordCount(category: string) {
    this.logger.debug('%s - Calling getTaskHistoryByCategoryRecordCount REST method.', this.serviceName);
    return this.get(`getTaskHistoryByCategoryRecordCount?category=${category}`);
  }

  public getTaskHistoryByRequestIdRecordCount(requestId: string) {
    this.logger.debug('%s - Calling getTaskHistoryByRequestIdRecordCount REST method.', this.serviceName);
    return this.get(`getTaskHistoryByRequestIdRecordCount?requestId=${requestId}`);
  }

  public downloadTaskHistoryFile(requestId: string) {
    this.logger.debug('%s - Calling downloadTaskHistoryFile REST method.', this.serviceName);
    return this.getArrayBuffer(`downloadTaskHistoryFile?requestId=${requestId}`);
  }
}
