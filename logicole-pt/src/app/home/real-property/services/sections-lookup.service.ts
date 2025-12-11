import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {SectionsLookupApiService} from './sections-lookup-api.service';
import {Observable} from 'rxjs';
import {PaintType} from '../reference-data/sections-lookup/models/paint-type.model';
import {ComponentSubtype} from '../reference-data/sections-lookup/models/component-subtype.model';
import {ComponentSubtypeHierarchy} from '../reference-data/sections-lookup/models/component-subtype-hierarchy.model';
import {MaintenanceProceduresApiService} from '../../asset/maintenance-procedures/services/maintenance-procedures-api.service';
import {FacilitySystemRef} from '../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../reference-data/sections-lookup/models/component-subtype-ref.model';
import {ConditionType} from '../reference-data/sections-lookup/models/condition-type.model';
import {ComponentSubtypeUnit} from '../reference-data/sections-lookup/models/component-subtype-unit.model';
import {ComponentSubtypeUnitRef} from '../reference-data/sections-lookup/models/component-subtype-unit-ref.model';

@Injectable({
  providedIn: 'root'
})
export class SectionsLookupService {
  private serviceName: string = 'Sections Lookup Service';
  public loadingFacilitySystems: boolean;
  public facilitySystems: FacilitySystemRef[] = [];
  public loadingFacilitySubsystems: boolean;
  public facilitySubsystems: FacilitySubsystemRef[] = [];
  public loadingAssemblyCategory: boolean;
  public assemblyCategories: AssemblyCategoryRef[] = [];
  public loadingComponentSubtype: boolean;
  public componentSubtypes: ComponentSubtype[] = [];

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private sectionsLookupApiService: SectionsLookupApiService,
              private maintenanceProceduresApiService: MaintenanceProceduresApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
    this.loadFacilitySubsystems();
    this.loadFacilitySystems();
    this.loadAssemblyCategories();
    this.loadComponentSubtypes();

  }

  public createNewPaintType(paintType: PaintType): Observable<PaintType> {
    return this.sectionsLookupApiService.createNewPaintType(paintType);
  }

  public createComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit): Observable<ComponentSubtypeUnit> {
    return this.sectionsLookupApiService.createComponentSubtypeUnit(componentSubtypeUnit);
  }

  public updatePaintType(paintType: PaintType): Observable<PaintType> {
    return this.sectionsLookupApiService.updatePaintType(paintType);
  }

  public updateComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit): Observable<ComponentSubtypeUnit> {
    return this.sectionsLookupApiService.updateComponentSubtypeUnit(componentSubtypeUnit);
  }

  public getAllPaintTypes(): Observable<PaintType[]> {
    return this.sectionsLookupApiService.getAllPaintTypes();
  }

  public getAllComponentSubtypeUnits(): Observable<ComponentSubtypeUnit[]> {
    return this.sectionsLookupApiService.getAllComponentSubtypeUnits();
  }

  public getAllSectionConditionTypes(): Observable<ConditionType[]> {
    return this.sectionsLookupApiService.getAllSectionConditionTypes();
  }

  public deletePaintType(paintType: PaintType) {
    return this.sectionsLookupApiService.deletePaintType(paintType);
  }

  public deleteComponentSubtypeUnit(componentSubtypeUnit: ComponentSubtypeUnit) {
    return this.sectionsLookupApiService.deleteComponentSubtypeUnit(componentSubtypeUnit);
  }

  public createNewComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return this.sectionsLookupApiService.createNewComponentSubtype(componentSubtype);
  }

  public updateComponentSubtype(componentSubtype: ComponentSubtype): Observable<ComponentSubtype> {
    return this.sectionsLookupApiService.updateComponentSubtype(componentSubtype);
  }

  public getAllComponentSubtypes(): Observable<ComponentSubtype[]> {
    return this.sectionsLookupApiService.getAllComponentSubtypes();
  }

  public deleteComponentSubtype(componentSubtype: ComponentSubtype) {
    return this.sectionsLookupApiService.deleteComponentSubtype(componentSubtype);
  }

  public createComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return this.sectionsLookupApiService.createComponentSubtypeHierarchy(componentSubtypeHierarchy);
  }

  public updateComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy): Observable<ComponentSubtypeHierarchy> {
    return this.sectionsLookupApiService.updateComponentSubtypeHierarchy(componentSubtypeHierarchy);
  }

  public getComponentSubtypeHierarchies(): Observable<ComponentSubtypeHierarchy[]> {
    return this.sectionsLookupApiService.getComponentSubtypeHierarchies();
  }

  public deleteComponentSubtypeHierarchy(componentSubtypeHierarchy: ComponentSubtypeHierarchy) {
    return this.sectionsLookupApiService.deleteComponentSubtypeHierarchy(componentSubtypeHierarchy);
  }

  public loadComponentSubtypes() {
    if (this.componentSubtypes.length === 0) {
      this.loadingComponentSubtype = true;
      this.sectionsLookupApiService.getAllComponentSubtypes().subscribe(subtypes => {
        this.componentSubtypes = subtypes;
        this.loadingComponentSubtype = false;
      });
    }
  }

  public loadFacilitySystems() {
    if (this.facilitySystems.length === 0) {
      this.loadingFacilitySystems = true;
      this.maintenanceProceduresApiService.getAllFacilitySystems().subscribe(refs => {
        this.facilitySystems = refs;
        this.loadingFacilitySystems = false;
      });
    }
  }

  public loadFacilitySubsystems() {
    if (this.facilitySubsystems.length === 0) {
      this.loadingFacilitySubsystems = true;
      this.maintenanceProceduresApiService.getAllFacilitySubsystems().subscribe(refs => {
        this.facilitySubsystems = refs;
        this.loadingFacilitySubsystems = false;
      });
    }
  }

  public loadAssemblyCategories() {
    if (this.assemblyCategories.length === 0) {
      this.loadingAssemblyCategory = true;
      this.maintenanceProceduresApiService.getAllAssemblyCategories().subscribe(refs => {
        this.assemblyCategories = refs;
        this.loadingAssemblyCategory = false;
      });
    }
  }

  public getAllSectionInspectionTypes(): Observable<string[]> {
    return this.sectionsLookupApiService.getAllSectionInspectionTypes();
  }
}
