import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {BehaviorSubject, Observable} from 'rxjs';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {SlepNsn} from '../../models/slep-nsn';
import {SlepSearchCriterion} from '../../models/slep-search-criterion';
import {tap} from 'rxjs/operators';

@Injectable()
export class NsnManagementApiService extends ApiService {

  private serviceName: string = 'NsnManagementApiService';
  public displayData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SLEP_API, logger, http, authenticationService, loaderService);

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getNsnList(nsnList: Array<string>, nsnStatus: Array<string>): Observable<SlepNsn[]> {
    const searchCriteria: SlepSearchCriterion[] = [
      {
        propName: 'nsnStatus',
        propValues: nsnStatus,
        method: 'in'
      },
      {
        propName: 'nsn',
        propValues: nsnList,
        method: 'in'
      }
    ];


    const sortFields: Array<any> = [{
      propName: 'nomenclature'
    }];

    return this.post('catalog/getCatalogList', {'searchCriteria': searchCriteria, 'sortFields': sortFields});
  }


  public addNsn(nsn: SlepNsn): Observable<Response> {
    return this.post('catalog/addCatalog', nsn).pipe(
      tap(() => this.displayData$.next(true))
    );
  }

  public editNsn(nsn: SlepNsn): Observable<Response> {
    return this.post('catalog/editCatalog', nsn).pipe(
      tap(() => this.displayData$.next(true))
    );
  }
}
