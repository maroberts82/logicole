import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiService} from '../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepLotStatus} from '../models/slep-lot-status';
import {SlepUser} from '../models/slep-user';
import {SlepSearchCriterion} from '../models/slep-search-criterion';
import {SlepCustomer} from '../models/slep-customer';

@Injectable()
export class SlepApiService extends ApiService {

  public serviceAgencyList: Array<string> = [];
  public lotStatusList: Array<any> = [];
  public fdaLotStatusList: Array<any> = [];
  private serviceName: string = 'SlepApiService';

  // TODO: Get from backend
  public pendingStatuses: Array<string> = [
    'NEW - PENDING FOR PRODUCT PHOTO',
    'NEW LOT NUMBER, PENDING APPROVAL',
    'REJECTED - ADDITIONAL PHOTO REQUIRED FOR VERIFICATION'
  ];

  public oldStatuses: Array<string> = [
    'FDA DOES NOT TEST',
    'TOO OLD TO TEST'
  ];

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getStaticSlepDataLists(): void {
    this.getServiceAgencyList().subscribe(result => {
      this.serviceAgencyList = [];
      for (let i = 0; i < result.length; i++){
        this.serviceAgencyList.push(result[i].customerId);
      }
    });

    this.getLotStatusList().subscribe(result => {
      this.lotStatusList = result;
    });

    this.getFdaLotStatusList().subscribe(result => {
      this.fdaLotStatusList = result;
    });
  }

  // TODO: This seems out of place
  public getUser(): Observable<SlepUser> {
    return this.get(`user/getUser`);
  }

  public getServiceAgencyList(isDod?: boolean): Observable<SlepCustomer[]> {
    const searchCriteria: SlepSearchCriterion[] = [];

    if (isDod !== undefined){
      searchCriteria.push({
        'propName': 'isDod',
        'propValues': [isDod],
        'method': 'equal',
      });
    }

    const sortFields: any = [{
      'propName': 'customerId'
    }];

    return this.post(`common/getCustomerList`, {'searchCriteria': searchCriteria, 'sortFields': sortFields});
  }

  // TODO: Is this the correct return type
  public getManufacturerList(): Observable<Array<string>> {
    return this.get(`common/getManufacturerList`);
  }

  public addManufacturer(manufacturerName: string): Observable<Response> {
    return this.post(`common/addManufacturer`, manufacturerName);
  }

  public getLotStatusList(): Observable<SlepLotStatus[]> {
    return this.get(`common/getLotNumberStatusList`);
  }

  public getFdaLotStatusList(): Observable<SlepLotStatus[]> {
    return this.get(`common/getLotNumberStatusList?isFdaStatus=true`);
  }

  // TODO: Is this the correct return type
  public getPackageUnitList(): Observable<Array<any>> {
    return this.get('common/getPackageUnitList');
  }

}
