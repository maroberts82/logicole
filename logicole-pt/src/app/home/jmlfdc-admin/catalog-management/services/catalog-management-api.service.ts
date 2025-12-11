import { Injectable } from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CatalogManagementApiService extends ApiService {

  private serviceName: string = 'CatalogLoadService';

  constructor(authenticationService: AuthenticationService, http: HttpClient,
              logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.CATALOG_DATALOAD_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public loadCatalogItems(dodaac: string): Observable<any>{
    return this.get('buildItemFromSiteCatalog?dodaac=' + dodaac);
  }

  public buildItemFromEnterpriseItemIdentifier(enterpriseItemIdentifier: string): Observable<any>{
    return this.get('buildItemFromEnterpriseItemIdentifier?enterpriseItemIdentifier=' + enterpriseItemIdentifier);
  }

  public buildItemFromEquipmentRecords(dodaac: string): Observable<any>{
    return this.get('buildItemFromEquipmentRecords?dodaac=' + dodaac);
  }

  public publishItemRefs(){
    return this.get('publishItemRefs');
  }

  public loadItemBusiness(){
    return this.get('loadBusinesses');
  }
  public loadSiteBusinesses(){
    return this.get('loadSiteBusinesses');
  }

  public populateBusinessRefs() {
    return this.get('populateBusinessRefs');
  }
}
