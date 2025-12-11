import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Consultant} from '../models/consultant.model';
import {UserProfile} from '@lc-app-models';
import {ModalityRef} from '../../modality/models/modality-ref.model';

@Injectable({
  providedIn: 'root'
})
export class ConsultantApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
  }

  public aggregateSearchConsultant(searchInput: SearchInput): Observable<SearchResult<Consultant>> {
    return this.post('getConsultantSearchResults', searchInput);
  }

  public getConsultantById(id: string): Observable<Consultant> {
    return this.get(`getConsultantById?id=${id}`);
  }

  public getPotentialConsultantUserProfiles(): Observable<UserProfile[]> {
    return this.get(`getPotentialConsultantUserProfiles`);
  }

  public getModalityRefs(): Observable<ModalityRef[]> {
    return this.get('getModalityRefsByAgency');
  }

  public createConsultant(consultant: Consultant): Observable<Consultant> {
    return this.post('createConsultant', consultant);
  }

  public saveConsultant(consultant: Consultant): Observable<Consultant> {
    return this.post('saveConsultant', consultant);
  }

  public setConsultantIsActive(id: string, isActive: boolean): Observable<Consultant> {
    return this.get(`setConsultantIsActive?id=${id}&isActive=${isActive}`);
  }
}
