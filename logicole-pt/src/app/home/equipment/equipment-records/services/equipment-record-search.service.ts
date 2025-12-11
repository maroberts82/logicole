import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '../../../../constants/api.constants';
import {LoaderService} from '../../../../services/loader.service';

@Injectable()
export class EquipmentRecordSearchService extends ApiService {

  private serviceName: string = 'EquipmentRecordService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.EQUIPMENT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getEquipmentRecords(searchInput: string, filters: Array<any>, searchWithinResults: Array<string>): Observable<any> {
    const inputSearch = {
      'queryString': searchInput,
      'filters': filters,
      'searchWithinResults': searchWithinResults
    };
    const action: string = 'getDmlssEquipmentRecordESResults';
    return this.post(action, inputSearch, true);
  }

  public getEquipmentRecord(dodaac: string, meId: number): Observable<any> {
    return this.get(`getDmlssEquipmentRecord?dodaac=${dodaac}&meId=${meId}`);
  }

  public getEquipRecordDashboardStats(): Observable<any> {
    return this.get(`getDmlssEquipRecordDashboardStats`);
  }


}
