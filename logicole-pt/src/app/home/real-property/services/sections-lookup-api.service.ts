import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {ApiService} from '../../../services/api.service';
import {PaintType} from '../reference-data/sections-lookup/models/paint-type.model';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';
import {ConditionType} from '../reference-data/sections-lookup/models/condition-type.model';
import {ComponentSubtypeUnit} from '../reference-data/sections-lookup/models/component-subtype-unit.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {ComponentSubtypeUnitRef} from '../reference-data/sections-lookup/models/component-subtype-unit-ref.model';

@Injectable({
  providedIn: 'root'
})
export class SectionsLookupApiService extends ApiService {
  private serviceName: String = 'Sections Lookup API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SECTIONS_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public createNewPaintType(paintType: PaintType): Observable<PaintType> {
    return this.post('createNewPaintType', paintType);
  }

  public createComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit): Observable<ComponentSubtypeUnit> {
    return this.post('createComponentSubtypeUnit', componentSubtypeUnit);
  }

  public updatePaintType(paintType: PaintType): Observable<PaintType> {
    return this.post('updatePaintType', paintType);
  }

  public updateComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit): Observable<ComponentSubtypeUnit> {
    return this.post('updateComponentSubtypeUnit', componentSubtypeUnit);
  }

  public getAllPaintTypes(): Observable<PaintType[]> {
    return this.get('getAllPaintTypes');
  }

  public getAllComponentSubtypeUnits(): Observable<ComponentSubtypeUnit[]> {
    return this.get('getAllComponentSubtypeUnits');
  }

  public getAllComponentSubtypeUnitRefs(): Observable<ComponentSubtypeUnitRef[]> {
    return this.get('getAllComponentSubtypeUnitRefs');
  }

  public getAllSectionConditionTypes(): Observable<ConditionType[]> {
    return this.get('getAllSectionConditionTypes');
  }

  public deletePaintType(paintType: PaintType) {
    return this.get(`deletePaintType?id=${paintType.id}`);
  }

  public deleteComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit) {
    return this.get(`deleteComponentSubtypeUnit?id=${componentSubtypeUnit.id}`);
  }

  public createNewComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return this.post('createComponentSubtype', componentSubtype);
  }

  public updateComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return this.post('updateComponentSubtype', componentSubtype);
  }

  public getAllComponentSubtypes(): Observable<ComponentSubtype[]> {
    return this.get('getAllComponentSubtypes');
  }

  public getAllComponentSubtypesRefs(): Observable<ComponentSubtypeRef[]> {
    return this.get('getAllComponentSubtypesRefs');
  }

  public deleteComponentSubtype(componentSubtype: ComponentSubtype) {
    return this.get(`deleteComponentSubtype?id=${componentSubtype.id}`);
  }

  public createComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return this.post('createComponentSubtypeHierarchy', componentSubtypeHierarchy);
  }

  public updateComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return this.post('updateComponentSubtypeHierarchy', componentSubtypeHierarchy);
  }

  public getComponentSubtypeHierarchies(): Observable<ComponentSubtypeHierarchy[]> {
    return this.get('getComponentSubtypeHierarchies');
  }

  public deleteComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy) {
    return this.get(`deleteComponentSubtypeHierarchy?id=${componentSubtypeHierarchy.id}`);
  }

  public getAllSectionInspectionTypes(): Observable<string[]> {
    return this.get('getAllSectionInspectionTypes');
  }
}
