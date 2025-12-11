import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {PaintType} from '../reference-data/sections-lookup/models/paint-type.model';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';

@Injectable()
export class SectionsLookupApiServiceMock {

  constructor() {
  }

  public updatePaintType(paintType: PaintType): Observable<PaintType> {
    return of(new PaintType());
  }

  public getAllPaintTypes(): Observable<Array<PaintType>> {
    return of([new PaintType()]);
  }

  public updateComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return of(new ComponentSubtype());
  }

  public getAllComponentSubtypes(): Observable<Array<ComponentSubtype>> {
    return of([new ComponentSubtype()]);
  }

  public updateComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return of(new ComponentSubtypeHierarchy);
  }

  public getComponentSubtypeHierarchies(): Observable<Array<ComponentSubtypeHierarchy>> {
    return of([new ComponentSubtypeHierarchy()]);
  }

  public getAllSectionConditionTypes(): Observable<string[]> {
    return of([]);
  }

  public getAllSectionInspectionTypes(): Observable<string[]> {
    return of([]);
  }

}
