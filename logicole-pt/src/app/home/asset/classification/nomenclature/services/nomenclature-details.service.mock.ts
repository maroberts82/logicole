import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {FacilitySystem} from '../models/facility-system.model';
import {FacilitySubsystem} from '../models/facility-subsystem.model';
import {AssemblyCategory} from '../models/assembly-category.model';
import {NomenclatureDetail} from '../models/nomenclature-detail.model';
import {NomenclatureClassNameRef} from '../models/nomenclature-class-name-ref.model';
import {ModalityRef} from '../../../modality/models/modality-ref.model';

@Injectable()
export class NomenclatureDetailsServiceMock {

  constructor() {
  }

  public getRealPropertyEquipmentNomenclatures(): Observable<any> {
    return of([]);
  }

  public getMedicalEquipmentNomenclatures(): Observable<any> {
    return of([]);
  }

  public getAccountableCodes(): Observable<any> {
    return of([]);
  }

  public getModalityRefs(): Observable<Array<ModalityRef>> {
    return of([new ModalityRef()]);
  }

  public getRiskLevels(): Observable<any> {
    return of([new Object()]);
  }

  public getSpecialties(): Observable<any> {
    return of([new Object()]);
  }

  public getProductItemsByDeviceCode(): Observable<Array<any>> {
    return of([]);
  }

  public saveNomenclatureRecord(nomenclatureSearch): Observable<any> {
    return of(new Object());
  }

  public save() {
    return true;
  }

  public getAllActiveFacilitySystems(): Observable<Array<FacilitySystem>> {
    return of([]);
  }

  public getFacilitySubsystemForFacilitySystem(facilitySystemCode: string): Observable<Array<FacilitySubsystem>> {
    return of([]);
  }

  public getAssemblyCategoriesForFacilitySubsystem(facilitySubsystemCode: string): Observable<Array<AssemblyCategory>> {
    return of([]);
  }

  public getNomenclaturesByCode(code: string): Observable<Array<NomenclatureDetail>> {
    return of([]);
  }

  public getNomenclatureClassNames(): Observable<NomenclatureClassNameRef[]> {
    return of([]);
  }

}
