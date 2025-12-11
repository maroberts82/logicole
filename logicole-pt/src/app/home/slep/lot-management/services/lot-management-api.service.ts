import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepLot} from '../../models/slep-lot';
import {SlepSearchCriterion} from '../../models/slep-search-criterion';

@Injectable()
export class LotManagementApiService extends ApiService {

  public isSlepAccessGranted: boolean = false;
  public fdaLotStatusList: Array<any> = [];
  private serviceName: string = 'LotManagementApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getLotNumberList(includeAction: boolean, lotStatuses: Array<string>, lotStatusesMethod: string, origExpDate: Array<string>, origExpDateMethod: string): Observable<SlepLot[]> {
    const searchCriteria: SlepSearchCriterion[] = [];

    if (lotStatuses){
      searchCriteria.push({
        propName: 'status',
        propValues: lotStatuses,
        method: lotStatusesMethod
      });
    }

    if (origExpDate){
      searchCriteria.push({
        propName: 'origExpDate',
        propValues: origExpDate,
        method: origExpDateMethod,
        includeNull: true
      });
    }

    return this.post(`lotNumber/getLotNumberList?includeAction=` + includeAction, {'searchCriteria': searchCriteria});
  }

  public getLotNumberDetails(nsn: string, lotNumber: string): Observable<SlepLot> {
    return this.get(`lotNumber/getLotNumberDetails?nsn=` + encodeURIComponent(nsn) + `&lotNum=` + encodeURIComponent(lotNumber));
  }

  public addLotNumber(slepLot: SlepLot): Observable<Response> {
    return this.post(`lotNumber/addLotNumber`, slepLot);
  }

  public editLotNumber(slepLot: SlepLot): Observable<Response> {
    return this.post(`lotNumber/editLotNumber`, slepLot);
  }

  public updateLotNumbers(slepLots: SlepLot[]) {
    return this.post(`lotNumber/updateLotNumbers`, slepLots);
  }

  public approveRejectLotNumber(slepLot: SlepLot): Observable<Response> {
    return this.post(`lotNumber/approvalProcessLotNumber`, slepLot);
  }
}
