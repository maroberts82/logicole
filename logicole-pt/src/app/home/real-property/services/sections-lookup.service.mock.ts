import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {FacilitySystemRef} from '../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {PaintType} from '../reference-data/sections-lookup/models/paint-type.model';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';
import {ComponentSubtypeUnit} from '../reference-data/sections-lookup/models/component-subtype-unit.model';

@Injectable()
export class SectionsLookupServiceMock {
  private serviceName: string = 'Sections Lookup Service';
  public loadingFacilitySystems: boolean;
  public facilitySystems: FacilitySystemRef[] = [];
  public loadingFacilitySubsystems: boolean;
  public facilitySubsystems: FacilitySubsystemRef[] = [];
  public loadingAssemblyCategory: boolean;
  public assemblyCategories: AssemblyCategoryRef[] = [];
  public loadingComponentSubtype: boolean;
  public componentSubtypes: ComponentSubtypeRef[] = [];

  constructor() {
  }

  public createNewPaintType(paintType: PaintType): Observable<PaintType> {
    return of(new PaintType());
  }

  public updatePaintType(paintType: PaintType): Observable<PaintType> {
    return of(new PaintType());
  }

  public getAllPaintTypes(): Observable<PaintType[]> {
    return of([new PaintType()]);
  }

  public deletePaintType(paintType: PaintType) {
    return;
  }

  public createNewComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return of(new ComponentSubtype());
  }

  public updateComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return of(new ComponentSubtype());
  }

  public getAllComponentSubtypes(): Observable<ComponentSubtype[]> {
    return of([new ComponentSubtype()]);
  }

  public deleteComponentSubtype(componentSubtype: ComponentSubtype) {
    return;
  }

  public createComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return of(new ComponentSubtypeHierarchy());
  }

  public updateComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return of(new ComponentSubtypeHierarchy());
  }

  public getComponentSubtypeHierarchies(): Observable<ComponentSubtypeHierarchy[]> {
    return of([new ComponentSubtypeHierarchy()]);
  }

  public deleteComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy) {
    return;
  }

  public loadComponentSubtypes() {
  }

  public loadFacilitySystems() {
  }

  public loadFacilitySubsystems() {
  }

  public loadAssemblyCategories() {
  }

  public getAllSectionConditionTypes(): Observable<string[]> {
    return of([]);
  }

  public getAllSectionInspectionTypes(): Observable<string[]> {
    return of([]);
  }

  public getAllComponentSubtypeUnits(): Observable<ComponentSubtypeUnit[]> {
    return of([]);
  }
}
