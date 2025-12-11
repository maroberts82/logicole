import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {finalize, map, mergeMap, takeUntil, tap} from 'rxjs/operators';
import {forkJoin, Observable, of, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Nomenclature, NomenclatureRef} from '@lc-asset-classification-models';
import {AssetRef} from '@lc-asset-management-models';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {Transition} from '@uirouter/core';
import {ItemRef} from '@lc-abi-models';
import {BaseMaintenancePlanComponent} from '../../component/base-maintenance-plan/base-maintenance-plan.component';
import {SearchInput} from '../../../../../models/search-input.model';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchResult} from '../../../../../models/search-result.model';
import {Asset} from '../../../../asset/asset-management/models/asset.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';
import {PermissionService} from '../../../../../services/permission.service';
import {MaintenancePlanService} from "../../services/maintenance-plan.service";

export class ItemOption extends ItemRef {
  public displayText: string;

  constructor(item: ItemRef) {
    super(item);

    this.displayText = item.enterpriseProductIdentifier;

    if (item.commonModel) {
      this.displayText += ` - ${item.commonModel}`;
    }

    this.displayText = this.displayText || 'Undefined'; // When both EPI and Common Model are undefined
  }
}

class MedicalEquipmentMaintenanceProcedureSummaryOption extends MedicalEquipmentMaintenanceProcedureSummary {
  public displayText: string;

  constructor(medicalEquipmentMaintenanceProcedureSummary: MedicalEquipmentMaintenanceProcedureSummary) {
    super(medicalEquipmentMaintenanceProcedureSummary);
    this.displayText = `${medicalEquipmentMaintenanceProcedureSummary.procedureTitle} - ${medicalEquipmentMaintenanceProcedureSummary.versionNumber}`;
  }
}

@Component({
  selector: 'lc-maintenance-plan-new',
  templateUrl: './maintenance-plan-new.component.html'
})
export class MaintenancePlanNewComponent extends BaseMaintenancePlanComponent<MaintenancePlan> implements OnInit, OnDestroy {

  public readonly ASSET_MAINTENANCE_PLAN_CREATE_SITE: string = ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE;

  public pageTitle: string = 'New Maintenance Plan';

  public maintenanceResponsibilities: string[] = [];
  public isMaintenanceResponsibilitiesLoading: boolean = false;

  @ViewChild('newMaintenancePlanForm')
  public newMaintenancePlanForm: NgForm;
  public isSaving: boolean = false;

  public selectedNomenclature: Nomenclature;
  public selectedItem: ItemOption;

  public isNomenclaturesLoading: boolean = false;
  public isItemsLoading: boolean = false;

  public resetAssets$: Subject<void> = new Subject<void>();
  public resetItems$: Subject<void> = new Subject<void>();
  public agencyMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[] = [];
  public localMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[] = [];
  private tempProcedureSummary: MedicalEquipmentMaintenanceProcedureSummaryOption;
  public hasSiteProcedurePermission: boolean = false;

  constructor(private maintenancePlanApiService: MaintenancePlanApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private maintenancePlanService: MaintenancePlanService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private transition: Transition) {
    super();
  }

  public ngOnInit(): void {
    this.hasSiteProcedurePermission = this.permissionService.checkElements(this.ASSET_MAINTENANCE_PLAN_CREATE_SITE);
    if (this.isStartingFromExistingMaintenancePlan()) {
      this.initializeFromExistingMaintenancePlan();
    } else if (this.isStartingFromMaintenanceProcedure()) {
      this.initializeFromMaintenanceProcedure();
    } else {
      this.initializeNewMaintenancePlan();
    }

    this.loadMaintenanceResponsibilities();
    this.loadLocalMaintenanceProcedures();
    this.loadAgencyMaintenanceProcedures();
  }

  private isStartingFromExistingMaintenancePlan(): boolean {
    return this.transition.params() &&
      this.transition.params().id &&
      !this.utilService.isStringNullOrEmpty(this.transition.params().id);
  }

  private initializeFromExistingMaintenancePlan(): void {
    this.maintenancePlanApiService.cloneMaintenancePlan(this.transition.params().id)
      .pipe(
        takeUntil(this.destroy$),
        mergeMap(maintenancePlan => {
          return forkJoin([of(maintenancePlan), this.maintenancePlanApiService.getNomenclatureById(maintenancePlan.nomenclatureRef.id)]);
        })
      ).subscribe(results => {
      this.maintenancePlan = results[0];
      this.selectedNomenclature = results[1];
      this.selectedItem = this.maintenancePlan.itemRef ? new ItemOption(this.maintenancePlan.itemRef) : null;

      if (this.maintenancePlan.localProcedureSummary) {
        this.maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummaryOption(this.maintenancePlan.localProcedureSummary);
      }

      this.updateItems();
      this.updateAssets();
    });
  }

  private isStartingFromMaintenanceProcedure(): boolean {
    return (this.transition.params() &&
      this.transition.params().procedureSummary &&
      this.transition.params().procedureSummary.id &&
      !this.utilService.isStringNullOrEmpty(this.transition.params().procedureSummary.id));
  }

  private initializeFromMaintenanceProcedure(): void {
    this.maintenancePlan = new MaintenancePlan();
    this.tempProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummaryOption(this.transition.params().procedureSummary);
    this.loadMaintenanceIntervals();
  }

  private initializeNewMaintenancePlan(): void {
    this.maintenancePlan = new MaintenancePlan();
    this.loadMaintenanceIntervals();
  }

  private loadMaintenanceIntervals() {
    this.maintenancePlanApiService.getMaintenanceIntervals().pipe(
      takeUntil(this.destroy$)
    ).subscribe((maintenanceIntervals) => {
      this.maintenancePlan.maintenanceIntervals = maintenanceIntervals;
    });
  }

  private loadAgencyMaintenanceProcedures(): void {
    this.maintenancePlanApiService.getAgencyMedicalEquipmentMaintenanceProcedureSummaries().pipe(
      takeUntil(this.destroy$),
      map(maintenanceProcedures => maintenanceProcedures.map(maintenanceProcedure => new MedicalEquipmentMaintenanceProcedureSummaryOption(maintenanceProcedure)))
    ).subscribe(maintenanceProcedureOptions => {
      this.agencyMaintenanceProcedures = maintenanceProcedureOptions;
      this.selectProcedureSummaryIfMatchesTempSummary(this.agencyMaintenanceProcedures);
    });
  }

  private loadLocalMaintenanceProcedures(): void {
    if (this.hasSiteProcedurePermission) {
      this.maintenancePlanApiService.getMedicalEquipmentMaintenanceProcedureSummaries().pipe(
        takeUntil(this.destroy$),
        map(localProcedures => localProcedures.map(localProcedure => new MedicalEquipmentMaintenanceProcedureSummaryOption(localProcedure)))
      ).subscribe(localProcedureOptions => {
        this.localMaintenanceProcedures = localProcedureOptions;
        this.selectLocalProcedureSummaryIfMatchesTempSummary(this.localMaintenanceProcedures);
      });
    }
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.newMaintenancePlanForm.valid) {
      this.createMaintenancePlan();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private createMaintenancePlan(): void {
    this.isSaving = true;
    this.maintenancePlanApiService.createMaintenancePlan(this.maintenancePlan).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSaving = false)
    ).subscribe(maintenancePlan => {
      const id = maintenancePlan.id;
      this.maintenancePlanService.refreshMaintenancePlans$.next(true);
      this.notificationService.successMsg('Maintenance Plan created successfully');

      if (this.isStartingFromMaintenanceProcedure()) {
        this.navigationService.navigateToStateWithDataAndOptions(
          RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS,
          {
            id: maintenancePlan.localProcedureSummary?.id || maintenancePlan.procedureSummary.id,
            selectedTab: 'maintenancePlansTab'
          }, {location: 'replace'});
      } else {
        this.navigationService.navigateToStateWithDataAndOptions(
          RouteConstants.MAINTENANCE_PLAN_DETAILS, {id}, {location: 'replace'});
      }
    });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newMaintenancePlanForm));
  }

  public searchForNomenclatures(): (searchInput: SearchInput) => Observable<SearchResult<Nomenclature>> {
    return (searchInput: SearchInput) => {
      return this.maintenancePlanApiService.getNomenclatures(searchInput).pipe(takeUntil(this.destroy$));
    };
  }

  public searchForItems(): (searchInput: SearchInput) => Observable<SearchResult<ItemRef>> {
    return (searchInput: SearchInput) => {
      searchInput.searchCriteria = this.getItemSearchCriteria();

      return this.maintenancePlanApiService.getItemRefs(searchInput)
        .pipe(takeUntil(this.destroy$),
          tap(searchResults => {
            const itemOptions = [];
            searchResults.results.forEach(item => itemOptions.push(new ItemOption(item)));
            searchResults.results = itemOptions;
          })
        );
    };
  }

  private getItemSearchCriteria() {
    if (this.selectedNomenclature && this.selectedNomenclature.nomenclatureCode) {
      return [this.createCriteriaValueIn('deviceCode', this.selectedNomenclature.nomenclatureCode)];
    } else {
      return [this.createCriteriaValueExists('deviceCode')];
    }
  }

  private updateItems(): void {
    this.resetItems$.next();
  }

  public searchForAssets(): (searchInput: SearchInput) => Observable<SearchResult<Asset>> {
    return (searchInput: SearchInput) => {
      searchInput.searchCriteria = [];

      if (this.selectedNomenclature) {
        searchInput.searchCriteria.push(this.createCriteriaValueIn('nomenclatureId', this.selectedNomenclature.id));
      }

      if (this.selectedItem) {
        searchInput.searchCriteria.push(this.createCriteriaValueIn('itemId', this.selectedItem.id));
      }

      return this.maintenancePlanApiService.getMedicalEquipmentAssets(searchInput).pipe(takeUntil(this.destroy$));
    };
  }

  private createCriteriaValueIn(name: string, value: string): SearchCriterion {
    return this.createCriteriaValueMethod(name, [value], 'in');
  }

  private createCriteriaValueExists(name: string): SearchCriterion {
    return this.createCriteriaValueMethod(name, [], 'exists');
  }

  private createCriteriaValueMethod(name: string, value: string[], method: string): SearchCriterion {
    const searchCriteria: SearchCriterion = new SearchCriterion();
    searchCriteria.propName = name;
    searchCriteria.propValues = value;
    searchCriteria.method = method;
    return searchCriteria;
  }

  private updateAssets(): void {
    this.resetAssets$.next();
  }

  private loadMaintenanceResponsibilities(): void {
    this.isMaintenanceResponsibilitiesLoading = true;
    this.maintenancePlanApiService.getMaintenanceResponsibilities()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isMaintenanceResponsibilitiesLoading = false))
      .subscribe(values => {
        this.maintenanceResponsibilities = values;
      });
  }

  public onNomenclatureSelected(nomenclature: Nomenclature): void {
    this.maintenancePlan.itemRef = null;
    this.selectedItem = null;
    this.maintenancePlan.assetRef = null;
    this.selectNomenclature(nomenclature);
    this.updateItems();
    this.updateAssets();
  }

  private selectNomenclature(nomenclature: Nomenclature): void {
    if (nomenclature) {
      this.selectedNomenclature = nomenclature;
      this.maintenancePlan.nomenclatureRef = new NomenclatureRef(nomenclature);
    }
  }

  public onItemSelected(itemRef: ItemRef): void {
    this.maintenancePlan.itemRef = itemRef;
    this.maintenancePlan.assetRef = null;

    if (itemRef) {
      this.setSelectedNomenclatureToItemDevice(itemRef);
    }

    this.updateAssets();
  }

  private setSelectedNomenclatureToItemDevice(itemRef: ItemRef): void {
    this.maintenancePlanApiService.getNomenclatureByCode(itemRef.deviceCode)
      .pipe(takeUntil(this.destroy$))
      .subscribe(nomenclature => this.selectNomenclature(nomenclature));
  }

  public onAssetSelected(assetRef: AssetRef): void {
    if (assetRef) {
      this.setSelectedNomenclatureByRef(assetRef.nomenclatureRef);
      this.maintenancePlan.nomenclatureRef = assetRef.nomenclatureRef;
      this.loadItemRefForAsset(assetRef.id);
    } else {
      this.updateItems();
    }
  }

  private setSelectedNomenclatureByRef(nomenclatureRef: NomenclatureRef): void {
    this.maintenancePlanApiService.getNomenclatureById(nomenclatureRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(nomenclature => {
        this.selectedNomenclature = nomenclature;
        this.updateItems();
      });
  }

  private loadItemRefForAsset(assetId: string): void {
    this.maintenancePlanApiService.getItemRefForAsset(assetId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(itemRef => {
        this.maintenancePlan.itemRef = itemRef;
        this.selectedItem = itemRef ? new ItemOption(itemRef) : null;
      });
  }

  public onNomenclatureLoadingChange(loading: boolean): void {
    this.isNomenclaturesLoading = loading;
  }

  public onItemsLoadingChange(loading: boolean): void {
    this.isItemsLoading = loading;
  }

  private selectProcedureSummaryIfMatchesTempSummary(agencyMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[]) {
    if (this.tempProcedureSummary) {
      const found = agencyMaintenanceProcedures.findIndex(procedure => procedure.id === this.tempProcedureSummary.id) > -1;
      if (found) {
        this.maintenancePlan.procedureSummary = this.tempProcedureSummary;
      }
    }
  }

  private selectLocalProcedureSummaryIfMatchesTempSummary(localMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[]) {
    if (this.tempProcedureSummary) {
      const found = localMaintenanceProcedures.findIndex(procedure => procedure.id === this.tempProcedureSummary.id) > -1;
      if (found) {
        this.maintenancePlan.localProcedureSummary = this.tempProcedureSummary;
      }
    }
  }
}
