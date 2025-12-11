import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {SearchInput} from '../../../../models/search-input.model';
import {Observable} from 'rxjs';
import {Modality} from '../models/modality.model';
import {ModalityDTO} from '../models/modality-dto.model';
import {Nomenclature} from '../../classification/nomenclature/models/nomenclature.model';
import {Consultant} from '../../consultant/models/consultant.model';

@Injectable({
  providedIn: 'root'
})
export class ModalityApiService extends ApiService {

  private serviceName: String = 'Modality API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
    this.logger.debug('%s - Start', this.serviceName);
  }

  public aggregateSearchModality(searchInput: SearchInput): Observable<any> {
    return this.post('getModalitySearchResults', searchInput);
  }

  public createModality(modalityDTO: ModalityDTO): Observable<Modality> {
    return this.post('createModality', modalityDTO);
  }

  public saveModality(modalityDTO: ModalityDTO): Observable<Modality> {
    return this.post('saveModality', modalityDTO);
  }

  public getModalityById(id: string): Observable<Modality> {
    return this.get(`getModalityById?id=${id}`);
  }

  public getNomenclaturesByModality(modalityId: string): Observable<Nomenclature[]> {
    return this.get(`getNomenclaturesByModality?modalityId=${modalityId}`);
  }

  public getNomenclaturesWithoutModality(): Observable<Nomenclature[]> {
    return this.get('getNomenclaturesWithoutModality');
  }

  public getActiveConsultantsByModality(modalityId: string): Observable<Consultant[]> {
    return this.get(`getActiveConsultantsByModality?modalityId=${modalityId}`);
  }

  public getAllActiveConsultantsByOrg(): Observable<Consultant[]> {
    return this.get('getAllActiveConsultantsByOrg');
  }

  public setModalityIsActive(id: string, isActive: boolean): Observable<Modality> {
    return this.get(`setModalityIsActive?id=${id}&isActive=${isActive}`);
  }

  public getNomenclatureCountByModalityId(id: string): Observable<number> {
    return this.get(`getNomenclatureCountByModalityId?modalityId=${id}`);
  }
}
