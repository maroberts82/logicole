import {Injectable} from '@angular/core';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {ManufacturerRequest} from '../models/manufacturer-request.model';
import {Observable} from 'rxjs';
import {NomenclatureRequest} from '../models/nomenclature-request.model';
import {Accountability} from '../models/accountability.model';
import {RiskLevel} from '../models/risk-level.model';
import {ClassificationRequestDashboardInfo} from '../../../dashboard/models/classification-request-dashboard-info';
import {Specialty} from '../../classification/nomenclature/models/specialty.model';
import {Note} from '@lc-app-models';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';

@Injectable()
export class ClassificationRequestApiService extends ApiService {

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ASSET_CLASSIFICATION_API, logger, http, authenticationService, loaderService);
  }

  public getManufacturerRequestById(id: string): Observable<ManufacturerRequest> {
    return this.get(`getManufacturerRequestById?id=${id}`);
  }

  public getNomenclatureRequestById(id: string): Observable<NomenclatureRequest> {
    return this.get(`getNomenclatureRequestById?id=${id}`);
  }

  public removeManufacturerRequestNote(id: string, noteToBeDeleted: Note): Observable<ManufacturerRequest> {
    return this.post(`removeManufacturerRequestNote?id=${id}`, noteToBeDeleted);
  }

  public removeNomenclatureRequestNote(id: string, noteToBeDeleted: Note): Observable<NomenclatureRequest> {
    return this.post(`removeNomenclatureRequestNote?id=${id}`, noteToBeDeleted);
  }

  public saveManufacturerRequestNote(id: string, note: Note): Observable<ManufacturerRequest> {
    return this.post(`saveManufacturerRequestNote?id=${id}`, note);
  }

  public saveNomenclatureRequestNote(id: string, note: Note): Observable<NomenclatureRequest> {
    return this.post(`saveNomenclatureRequestNote?id=${id}`, note);
  }

  public getAllHistoricalManufacturerRequests(activeFilter: string): Observable<Array<ManufacturerRequest>> {
    return this.get(`getAllHistoricalManufacturerRequests?activeFilter=${activeFilter}`);
  }

  public getAllHistoricalNomenclatureRequests(activeFilter: string): Observable<Array<NomenclatureRequest>> {
    return this.get(`getAllHistoricalNomenclatureRequests?activeFilter=${activeFilter}`);
  }

  public getAllOutstandingManufacturerRequests(activeFilter: string, type: string): Observable<Array<ManufacturerRequest>> {
    return this.get(`getAllOutstandingManufacturerRequests?activeFilter=${activeFilter}&type=${type}`);
  }

  public getAllOutstandingNomenclatureRequests(activeFilter: string, type: string): Observable<Array<NomenclatureRequest>> {
    return this.get(`getAllOutstandingNomenclatureRequests?activeFilter=${activeFilter}&type=${type}`);
  }

  public updateManufacturerRequest(manufacturerRequest: ManufacturerRequest): Observable<ManufacturerRequest> {
    return this.post('updateManufacturerRequest', manufacturerRequest);
  }

  public updateNomenclatureRequest(nomenclatureRequest: NomenclatureRequest): Observable<NomenclatureRequest> {
    return this.post('updateNomenclatureRequest', nomenclatureRequest);
  }

  public acceptManufacturerRequest(id: string): Observable<ManufacturerRequest> {
    return this.get(`acceptManufacturerRequest?id=${id}`);
  }

  public acceptNomenclatureRequest(id: string): Observable<NomenclatureRequest> {
    return this.get(`acceptNomenclatureRequest?id=${id}`);
  }

  public rejectManufacturerRequest(id: string, reason: string): Observable<ManufacturerRequest> {
    return this.get(`rejectManufacturerRequest?id=${id}&reason=${reason}`);
  }

  public rejectNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return this.get(`rejectNomenclatureRequest?id=${id}&reason=${reason}`);
  }

  public getAccountableCodes(): Observable<Array<Accountability>> {
    return this.get('getAllAccountabilityRecords');
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return this.get('getAllRiskLevelRecords');
  }

  public getSpecialties(): Observable<Array<Specialty>> {
    return this.get('getAllSpecialtyRecords');
  }

  public getClassificationRequestDashboardStats(): Observable<ClassificationRequestDashboardInfo> {
    return this.get('getClassificationRequestDashboardStats');
  }

  public cancelManufacturerRequest(id: string, reason: string): Observable<ManufacturerRequest> {
    return this.get(`cancelManufacturerRequest?id=${id}&reason=${reason}`);
  }

  public cancelNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return this.get(`cancelNomenclatureRequest?id=${id}&reason=${reason}`);
  }

  public submitManufacturerRequestForReview(manufacturerRequest: ManufacturerRequest): Observable<ManufacturerRequest> {
    return this.post(`submitManufacturerRequestForReview`, manufacturerRequest);
  }

  public submitNomenclatureRequestForReview(nomenclatureRequest: NomenclatureRequest): Observable<NomenclatureRequest> {
    return this.post('submitNomenclatureRequestForReview', nomenclatureRequest);
  }

  public saveNomenclatureRequestComment(id: string, serviceOrgId: string, comment: string): Observable<NomenclatureRequest> {
    return this.get(`saveNomenclatureRequestComment?id=${id}&serviceOrgId=${serviceOrgId}&comment=${comment}`);
  }

  public deleteNomenclatureRequestComment(id: string, serviceOrgId: string, commentId: string): Observable<NomenclatureRequest> {
    return this.get(`deleteNomenclatureRequestComment?id=${id}&serviceOrgId=${serviceOrgId}&commentId=${commentId}`);
  }

  public saveManufacturerRequestComment(id: string, serviceOrgId: string, comment: string): Observable<ManufacturerRequest> {
    return this.get(`saveManufacturerRequestComment?id=${id}&serviceOrgId=${serviceOrgId}&comment=${comment}`);
  }

  public deleteManufacturerRequestComment(id: string, serviceOrgId: string, commentId: string): Observable<ManufacturerRequest> {
    return this.get(`deleteManufacturerRequestComment?id=${id}&serviceOrgId=${serviceOrgId}&commentId=${commentId}`);
  }

  public reworkManufacturerRequest(id: string, reworkReason: string): Observable<ManufacturerRequest> {
    return this.get(`reworkManufacturerRequest?id=${id}&reason=${reworkReason}`);
  }

  public reworkNomenclatureRequest(id: string, reworkReason: string): Observable<NomenclatureRequest> {
    return this.get(`reworkNomenclatureRequest?id=${id}&reason=${reworkReason}`);
  }

  public getAllManufacturerRefs(): Observable<ManufacturerRef[]> {
    return this.get(`getAllManufacturerRefs`);
  }
}
