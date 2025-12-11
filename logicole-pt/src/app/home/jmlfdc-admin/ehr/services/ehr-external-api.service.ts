import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {EhrRequestResponse} from '../../../communications/ehr-messages/models/ehr-request-response.model';
import {Observable} from 'rxjs';
import {PurchaseOrderResponse} from '../../../communications/ehr-messages/models/purchase-order-response.model';

@Injectable()
export class EhrExternalApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.EHR_EXTERNAL_API, logger, http, authenticationService, loaderService);
  }

  public submitPO(po: string): Observable<PurchaseOrderResponse> {
    return this.post('placeOrder', po);
  }

}
