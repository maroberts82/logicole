import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ManufacturerRequest} from '../models/manufacturer-request.model';
import {NomenclatureRequest} from '../models/nomenclature-request.model';
import {Accountability} from '../models/accountability.model';
import {RiskLevel} from '../models/risk-level.model';
import {Specialty} from '../../classification/nomenclature/models/specialty.model';

@Injectable()
export class ClassificationRequestApiServiceMock {

  constructor() {
  }

  public getManufacturerRequestById(id: string): Observable<Array<ManufacturerRequest>> {
    return of([]);
  }

  public getNomenclatureRequestById(id: string): Observable<Array<ManufacturerRequest>> {
    return of([]);
  }

  public getAllOutstandingManufacturerRequests(): Observable<Array<ManufacturerRequest>> {
    return of([]);
  }

  public getAllHistoricalManufacturerRequests(): Observable<Array<ManufacturerRequest>> {
    return of([]);
  }

  public getAllOutstandingNomenclatureRequests(): Observable<Array<NomenclatureRequest>> {
    return of([]);
  }

  public getAllHistoricalNomenclatureRequests(): Observable<Array<NomenclatureRequest>> {
    return of([]);
  }

  public updateManufacturerRequest(manufacturerRequest: ManufacturerRequest): Observable<ManufacturerRequest> {
    return of(new ManufacturerRequest());
  }

  public updateNomenclatureRequest(nomenclatureRequest: NomenclatureRequest): Observable<NomenclatureRequest> {
    return of(new NomenclatureRequest());
  }

  public acceptManufacturerRequest(id: string): Observable<ManufacturerRequest> {
    return of(new ManufacturerRequest());
  }

  public acceptNomenclatureRequest(id: string): Observable<NomenclatureRequest> {
    return of(new NomenclatureRequest());
  }

  public cancelNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return of(new NomenclatureRequest());
  }

  public rejectManufacturerRequest(id: string, reason: string): Observable<ManufacturerRequest> {
    return of(new ManufacturerRequest());
  }

  public rejectNomenclatureRequest(id: string, reason: string): Observable<NomenclatureRequest> {
    return of(new NomenclatureRequest());
  }

  public getAccountableCodes(): Observable<Array<Accountability>> {
    return of([]);
  }

  public getRiskLevels(): Observable<Array<RiskLevel>> {
    return  of([]);
  }

  public getSpecialties(): Observable<Array<Specialty>> {
    return of([]);
  }

  public reworkManufacturerRequest(id: string, reworkReason: string): Observable<ManufacturerRequest> {
    return of(new ManufacturerRequest());
  }

  public reworkNomenclatureRequest(id: string, reworkReason: string): Observable<NomenclatureRequest> {
    return of(new NomenclatureRequest());
  }
}
