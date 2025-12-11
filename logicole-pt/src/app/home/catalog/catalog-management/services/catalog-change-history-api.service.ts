import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {ChangeHistory} from '../../models/update/change-history.model';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogChangeHistoryApiService extends ApiService{

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.CATALOG_CHANGE_HISTORY_API, logger, http, authenticationService, loaderService);
  }

  public getAllHistoryRecords(changedRecordId: string): Observable<Array<ChangeHistory>> {
    return this.get( 'getAllHistoryRecords?changedRecordId=' + changedRecordId);
  }
}
