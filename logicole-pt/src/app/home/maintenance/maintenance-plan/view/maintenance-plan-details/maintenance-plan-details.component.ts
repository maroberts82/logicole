import {Component, OnInit, ViewChild} from '@angular/core';
import {Observable, of} from 'rxjs';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {Transition} from '@uirouter/angular';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {Nomenclature} from '@lc-asset-classification-models';
import {catchError, finalize, map, takeUntil, tap} from 'rxjs/operators';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {NotificationService, ProfileService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {BaseMaintenancePlanComponent} from '../../component/base-maintenance-plan/base-maintenance-plan.component';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {MaintenancePlanService} from '../../services/maintenance-plan.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ItemService} from '../../../../catalog/item-management/services/item.service';
import {ItemSummary} from '../../../../catalog/item-management/models/item-summary.model';
import {RouteMedicalEquipmentConstants} from '../../../../asset/medical-equipment/constants/route-medical-equipment.constants';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';

class MedicalEquipmentMaintenanceProcedureSummaryOption extends MedicalEquipmentMaintenanceProcedureSummary {
  public displayText: string;


  constructor(medicalEquipmentMaintenanceProcedureSummary: MedicalEquipmentMaintenanceProcedureSummary) {
    super(medicalEquipmentMaintenanceProcedureSummary);
    this.displayText = `${medicalEquipmentMaintenanceProcedureSummary.procedureTitle} - ${medicalEquipmentMaintenanceProcedureSummary.versionNumber}`;
  }


}

@Component({
  selector: 'lc-maintenance-plan-details',
  templateUrl: './maintenance-plan-details.component.html'
})
export class MaintenancePlanDetailsComponent extends BaseMaintenancePlanComponent<MaintenancePlan> implements OnInit {
  public readonly ASSET_MAINTENANCE_PLAN_EDIT: string = ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT;
  public readonly ASSET_MAINTENANCE_PLAN_CLONE: string = ElementConstants.ASSET_MAINTENANCE_PLAN_CLONE;
  public readonly ASSET_MAINTENANCE_PLAN_DELETE: string = ElementConstants.ASSET_MAINTENANCE_PLAN_DELETE;
  public readonly ASSET_MAINTENANCE_PLAN_CREATE_SITE: string = ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE;
  public readonly MAINTENANCE_PLAN_EDIT_PROCEDURE: string = ElementConstants.MAINTENANCE_PLAN_EDIT_PROCEDURE;

  public pageTitle: string = 'Maintenance Plan Details';
  public maintenancePlan$: Observable<MaintenancePlan>;
  public nomenclature$: Observable<Nomenclature>;
  public maintenanceResponsibilities: string[] = [];
  public isMaintenanceResponsibilitiesLoading: boolean = false;
  public localMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[] = [];
  public agencyMaintenanceProcedures: MedicalEquipmentMaintenanceProcedureSummary[] = [];
  @ViewChild('maintenancePlanForm')
  public maintenancePlanForm: NgForm;
  public editMaintenancePlan: MaintenancePlan;
  public isSaving: boolean = false;
  public isUserAtNodeOfPlan: boolean = false;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  constructor(private itemService: ItemService,
              private maintenancePlanApiService: MaintenancePlanApiService,
              private maintenancePlanService: MaintenancePlanService,
              private transition: Transition,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private profileService: ProfileService) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      const idParam = this.transition.params().id;
      this.loadMaintenancePlan(idParam);
    }
  }

  private loadMaintenancePlan(id: string): void {
    this.maintenancePlan$ = this.maintenancePlanApiService.findById(id)
      .pipe(
        takeUntil(this.destroy$),
        catchError(error => this.processLoadError(error)),
        tap(maintenancePlan => this.loadNomenclature(maintenancePlan)));
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_PLANS);
    return of(null);
  }

  private loadNomenclature(maintenancePlan: MaintenancePlan): void {
    const isAllowedAccessToEdit = this.permissionService.checkElements(this.ASSET_MAINTENANCE_PLAN_EDIT);
    this.isUserAtNodeOfPlan = this.profileService.selectedAccess.id === maintenancePlan.managedByNodeRef.id;
    const isUserWithinAgencyOfPlan = this.profileService.selectedProfile.currentNodeRef.ancestry.indexOf(maintenancePlan.managedByNodeRef.id) > 0;
    const isAgencyPlan = !this.isUserAtNodeOfPlan && isUserWithinAgencyOfPlan;

    const isAllowedToEdit = isAllowedAccessToEdit
      && (this.isUserAtNodeOfPlan
        || (isAgencyPlan && isUserWithinAgencyOfPlan))

    this.isReadOnly = !isAllowedToEdit;

    if (maintenancePlan.localProcedureSummary) {
      maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummaryOption(maintenancePlan.localProcedureSummary);
    }
    if (maintenancePlan.procedureSummary) {
      maintenancePlan.procedureSummary = new MedicalEquipmentMaintenanceProcedureSummaryOption(maintenancePlan.procedureSummary);
    }

    this.nomenclature$ = this.maintenancePlanApiService.getNomenclatureById(maintenancePlan.nomenclatureRef.id);
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onEditPlan(maintenancePlan: MaintenancePlan): void {
    this.editMaintenancePlan = this.utilService.deepCopy(maintenancePlan);
    this.populateDropdownLists();
    this.onEdit();
  }

  private populateDropdownLists(): void {
    this.loadMaintenanceResponsibilities();
    this.loadLocalMaintenanceProcedures();
    this.loadAgencyMaintenanceProcedures();
  }

  private loadMaintenanceResponsibilities(): void {
    this.isMaintenanceResponsibilitiesLoading = true;
    this.maintenancePlanApiService.getMaintenanceResponsibilities().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isMaintenanceResponsibilitiesLoading = false)
    ).subscribe(values => {
      this.maintenanceResponsibilities = values;
    });
  }

  private loadAgencyMaintenanceProcedures(): void {
    this.maintenancePlanApiService.getAgencyMedicalEquipmentMaintenanceProcedureSummaries().pipe(
      takeUntil(this.destroy$),
      map(agencyProcedures => agencyProcedures.map(agencyProcedure => new MedicalEquipmentMaintenanceProcedureSummaryOption(agencyProcedure)))
    ).subscribe(agencyProcedureOptions => this.agencyMaintenanceProcedures = agencyProcedureOptions);
  }

  private loadLocalMaintenanceProcedures(): void {
    this.maintenancePlanApiService.getMedicalEquipmentMaintenanceProcedureSummaries().pipe(
      takeUntil(this.destroy$),
      map(localProcedures => localProcedures.map(localProcedure => new MedicalEquipmentMaintenanceProcedureSummaryOption(localProcedure)))
    ).subscribe(localProcedureOptions => this.localMaintenanceProcedures = localProcedureOptions);
  }

  public onSavePlan(maintenancePlan: MaintenancePlan): void {
    if (this.maintenancePlanForm.valid) {
      this.updateMaintenancePlan(maintenancePlan);
    } else {
      this.showInvalidFormMessage();
    }
  }

  private updateMaintenancePlan(maintenancePlan: MaintenancePlan): void {
    this.isSaving = true;

    if (this.isUserAtNodeOfPlan) {
      this.updateMaintenancePlanDetail(maintenancePlan);
    } else {
      this.updateSiteProcedureForAgencyPlan(maintenancePlan);
    }
  }

  private updateMaintenancePlanDetail(maintenancePlan: MaintenancePlan): void {
    this.maintenancePlanApiService.updateMaintenancePlanDetail(maintenancePlan).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSaving = false)
    ).subscribe(maintenancePlan => this.onUpdateSuccess(maintenancePlan));
  }

  private onUpdateSuccess(maintenancePlan: MaintenancePlan): void {
    this.maintenancePlan$ = of(maintenancePlan);
    this.updateEdit(false);
    this.notificationService.successMsg('Maintenance Plan successfully saved');
  }

  private updateSiteProcedureForAgencyPlan(maintenancePlan: MaintenancePlan): void {
    this.maintenancePlanApiService.updateSiteProcedureForAgencyPlan(maintenancePlan).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSaving = false)
    ).subscribe(maintenancePlan => this.onUpdateSuccess(maintenancePlan));
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.maintenancePlanForm));
  }

  public onClone(maintenancePlan: MaintenancePlan): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.NEW_MAINTENANCE_PLAN, {id: maintenancePlan.id});
  }

  public confirmDeletePlan(maintenancePlan: MaintenancePlan): void {
    this.maintenancePlan = maintenancePlan;
    this.messageBox.showDialog();
  }

  public deletePlan(value): void {
    if (value === 'Yes') {
      this.maintenancePlanApiService.deletePlan(this.maintenancePlan.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.notificationService.successMsg('Maintenance Plan deleted successfully');
        this.maintenancePlanService.refreshMaintenancePlans$.next(true);
        this.navigationService.back();
      });
    }
  }

  public onNomenclatureClicked(nomenclatureId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {id: nomenclatureId});
  }

  public onProductClicked(itemId: string): void {
    this.itemService.selectedItemSummary = {id: itemId} as ItemSummary;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ITEM_DETAILS, {id: itemId});
  }

  public onEcnClicked(assetId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, {id: assetId});
  }

  public onLocalMaintenanceProcedureClicked(localMaintenanceProcedureId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id: localMaintenanceProcedureId});
  }

  public onAgencyMaintenanceProcedureClicked(agencyMaintenanceProcedureId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id: agencyMaintenanceProcedureId});
  }
}
