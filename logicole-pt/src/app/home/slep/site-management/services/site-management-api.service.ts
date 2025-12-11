import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepSite} from '../../models/slep-site';
import {SlepSearchCriterion} from '../../models/slep-search-criterion';

@Injectable()
export class SiteManagementApiService extends ApiService {

  private serviceName: string = 'SiteManagementApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getInventoryServiceAgencyList(): Observable<Array<string>> {
    return this.get('dodaac/getServiceAgencyList?isLogicoleInventory=true');
  }

  public getDoDAACList(serviceAgencies: Array<string>, dodaacIds: Array<string>, isActive: Array<boolean>, isLogicoleInventory?: boolean): Observable<SlepSite[]> {
    const searchCriteria: SlepSearchCriterion[] = [
      {
        'propName': 'customerId',
        'propValues': serviceAgencies,
        'method': 'in'
      },
      {
        'propName': 'dodaacId',
        'propValues': dodaacIds,
        'method': 'in'
      },
      {
        'propName': 'isActive',
        'propValues': isActive,
        'method': 'in',
      }
    ];

    if (isLogicoleInventory !== undefined) {
      searchCriteria.push({
        'propName': 'isLogicoleInventory',
        'propValues': [isLogicoleInventory],
        'method': 'equal',
      });
    }

    const sortFields: Array<any> = [{
      'propName': 'dodaacId'
    }];

    return this.post('dodaac/getDodaacList', {'searchCriteria': searchCriteria, 'sortFields': sortFields});
  }

  public addSite(site: SlepSite): Observable<Response> {
    return this.post('dodaac/addDodaac', site);
  }

  public editSite(site: SlepSite): Observable<Response> {
    return this.post('dodaac/editDodaac', site);
  }
}
