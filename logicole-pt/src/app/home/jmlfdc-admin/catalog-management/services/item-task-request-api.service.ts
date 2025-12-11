import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {ItemTaskRequest} from '../models/item-task-request.model';
import {ServiceToken} from '../../../../services/service-token';

@Injectable({
  providedIn: 'root'
})
export class ItemTaskRequestApiService extends ApiService {

  private serviceName: string = 'ItemTaskRequestApiService';

  constructor(authenticationService: AuthenticationService, http: HttpClient,
              logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ITEM_TASK_REQUEST_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllItemTaskRequests(): Observable<Array<ItemTaskRequest>> {
    return this.get('/getAllItemTaskRequests');
  }

  public deleteTaskRequest(requestId: string): Observable<number> {
    return this.get('/deleteTaskRequest?id=' + requestId);
  }
}
