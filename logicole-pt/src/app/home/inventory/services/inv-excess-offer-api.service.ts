import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../services/loader.service';

@Injectable({
  providedIn: 'root'
})
export class InvExcessOfferApiService extends ApiService {
  // TODO we need only one product service - in app services or some common location
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService, loaderService: LoaderService) {
    super(ApiConstants.PRODUCT_API, logger, http, authenticationService, loaderService);
  }

  public getOfferById(id: string) {
    return this.get('getOfferById?id=' + id);
  }

  public getOfferByEnterpriseProductIdentifier(organizationIdentifier: string, enterpriseProductIdentifier: string): any {
    return this.get('getOfferByEnterpriseProductIdentifier?organizationIdentifier=' + organizationIdentifier + '&enterpriseProductIdentifier=' + enterpriseProductIdentifier);
  }
}
