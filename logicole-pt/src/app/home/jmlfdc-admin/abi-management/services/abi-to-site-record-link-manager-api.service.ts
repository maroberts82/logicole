import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '../../../../constants';
import {AuthenticationService, LoggerService} from '../../../../services/core';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {Observable} from 'rxjs';
import {AbiToSiteRecordLinkResult} from '../models/abi-to-site-record-link-result.model';

@Injectable()
export class AbiToSiteRecordLinkManagerApiService extends ApiService {

  private serviceName: String = 'ABiToSiteRecordLinkManagerService';

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ABI_TO_SITE_RECORD_LINK_MANAGER_API, logger, http, authenticationService, loaderService);
  }

  public getByNdc(ndc: string) {
    this.logger.debug('%s - Calling getByNdc REST method.', this.serviceName);
    return this.get(`getByNdc?ndc=${ndc}`);
  }

  public getByManufacturerNameAndCatalogNumber(manufacturer: string, manufacturerCatalogNumber: string) {
    this.logger.debug('%s - Calling getByManufacturerNameAndCatalogNumber REST method.', this.serviceName);
    return this.get(`getByManufacturerNameAndCatalogNumber?manufacturer=${manufacturer}&manufacturerCatalogNumber=${manufacturerCatalogNumber}`);
  }

  public getByManufacturerCatalogNumber(manufacturerCatalogNumber: string) {
    this.logger.debug('%s - Calling getByManufacturerCatalogNumber REST method.', this.serviceName);
    return this.get(`getByManufacturerCatalogNumber?manufacturerCatalogNumber=${manufacturerCatalogNumber}`);
  }

  public getByEnterpriseProductIdentifier(enterpriseProductIdentifier: string) {
    this.logger.debug('%s - Calling getByEnterpriseProductIdentifier REST method.', this.serviceName);
    return this.get(`getByEnterpriseProductIdentifier?enterpriseProductIdentifier=${enterpriseProductIdentifier}`);
  }

  public getByMmcProductIdentifier(mmcProductIdentifier: string) {
    this.logger.debug('%s - Calling getByMmcProductIdentifier REST method.', this.serviceName);
    return this.get(`getByMmcProductIdentifier?mmcProductIdentifier=${mmcProductIdentifier}`);
  }
  public getByEnterpriseItemIdentifier(enterpriseItemIdentifier: string) {
    this.logger.debug('%s - Calling getByEnterpriseItemIdentifier REST method.', this.serviceName);
    return this.get(`getByEnterpriseItemIdentifier?enterpriseItemIdentifier=${enterpriseItemIdentifier}`);
  }

  public updateEnterpriseProductIdentifiersByIds(enterpriseProductIdentifier: string, idList: Array<string>) {
    this.logger.debug('%s - Calling updateEnterpriseProductIdentifiersByIds REST method.', this.serviceName);
    return this.post(`updateEnterpriseProductIdentifiersByIds?enterpriseProductIdentifier=${enterpriseProductIdentifier}`, idList);
  }

  public removeEnterpriseProductIdentifiersByIds(idList: Array<string>): Observable<AbiToSiteRecordLinkResult> {
    this.logger.debug('%s - Calling removeEnterpriseProductIdentifiersByIds REST method.', this.serviceName);
    return this.post('removeEnterpriseProductIdentifiersByIds', idList);
  }

  public doesEnterpriseProductIdentifierExist(enterpriseProductIdentifier: string) {
    this.logger.debug('%s - Calling doesEnterpriseProductIdentifierExist REST method.', this.serviceName);
    return this.post(`doesEnterpriseProductIdentifierExist?enterpriseProductIdentifier=${enterpriseProductIdentifier}`, {});
  }

}
