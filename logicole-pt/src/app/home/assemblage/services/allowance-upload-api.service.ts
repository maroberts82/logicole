import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {AllowanceImport} from '../models/allowance-import.model';
import {ApiService} from '../../../services/api.service';
import {Assemblage} from '../models/assemblage.model';
import {AllowanceItemImport} from '../models/allowance-item-import.model';

@Injectable({
  providedIn: 'root'
})
export class AllowanceUploadApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSEMBLAGE_ALLOWANCE_IMPORT_API, logger, http, authenticationService, loaderService);
  }

  public getMaxFileSize(): Observable<number> {
    return this.get('getMaxFileSize');
  }

  public getAllowanceImports(): Observable<AllowanceImport[]> {
    return this.get(`getAllowanceImports`);
  }

  public getRelatedAllowanceItemImports(allowanceImportId: string): Observable<AllowanceItemImport[]> {
    return this.get(`getRelatedAllowanceItemImports?allowanceImportId=${allowanceImportId}`);
  }

  public deleteAllowanceImportById(allowanceImportId: string) {
    return this.post(`deleteAllowanceImportById?allowanceImportId=${allowanceImportId}`, allowanceImportId);
  }

  public deleteAllowanceItemImportById(allowanceItemImportId: string) {
    return this.post(`deleteAllowanceItemImportById?allowanceItemImportId=${allowanceItemImportId}`, allowanceItemImportId);
  }

  public processAllowanceImports(assemblages: Assemblage[], allowanceImport: AllowanceImport): Observable<AllowanceImport> {
    const assemblageInfo = {
      'assemblages': assemblages,
      'allowanceImport': allowanceImport,
    };
    return this.post('processAllowanceImports', assemblageInfo);
  }

  public updateAllowanceImport(allowanceImport: AllowanceImport): Observable<AllowanceImport>  {
    return this.post('updateAllowanceImport', allowanceImport);
  }

  public updateAllowanceItemImport(allowanceItemImport: AllowanceItemImport): Observable<AllowanceItemImport>  {
    return this.post('updateAllowanceItemImport', allowanceItemImport);
  }
}
