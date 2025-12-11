import {Injectable} from '@angular/core';
import {LoggerService} from '../../../services/logger/logger.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '../../../services/core/authentication.service';
import {ApiConstants} from '../../../constants/api.constants';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';

@Injectable({
  providedIn: 'root'
})
export class RealPropertyApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REALPROPERTY_API, logger, http, authenticationService, loaderService);
  }

  public getAllInstallations() {
    return this.get('getMyBuyerList');
  }

  public getInstallationById(id: string) {
    return this.get('getInstallationById?Id=' + id);
  }

  public getSitesByInstallationId(installId: string) {
    return this.get('getSitesForInstallation?installId=' + installId + '&filtered=' + false);
  }

  public getSiteBySiteId(siteId: string) {
    return this.get('getSiteBySiteId?siteId=' + siteId);
  }

  public getFacilitiesForSite(siteId: string) {
    return this.get('getFacilitiesForSite?siteId=' + siteId);
  }

  public getRealEstateTree() {
    return this.get('getRealEstateTree');
  }
}
