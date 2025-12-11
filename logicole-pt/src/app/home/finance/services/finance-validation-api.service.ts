import {Injectable} from '@angular/core';
import {FundingNode} from '../models/funding-node.model';
import {Observable} from 'rxjs';
import {LoggerService, AuthenticationService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {FinanceValidationResponse} from '../models/finance-validation-response.model';

@Injectable({
  providedIn: 'root'
})
export class FinanceValidationApiService extends ApiService {
  private serviceName: string = 'FinanceValidationApiService';
  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.FINANCE_VALIDATION_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public validateAllFundingNodeTargets(fundingNode: FundingNode): Observable<FinanceValidationResponse> {
    return this.post(`validateAllFundingNodeTargets`, fundingNode);
  }
}
