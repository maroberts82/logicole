import {Component, OnChanges, SimpleChanges, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {
  ButtonTypeEnum,
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcMessageBox2Component
} from '@lc-common-components';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {MessageBoxConfiguration} from '@lc-app-models';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-procedure-maintenance-plans',
  templateUrl: './maintenance-plans.component.html'
})
export class MaintenancePlansComponent extends BaseMaintenanceProcedureComponent implements OnChanges {
  public isLoading: boolean = false;
  private isDataLoaded: boolean = false;

  private createNewMaintenancePlanDataWrapperButton: LcHeaderButton = {
    actionId: 'createMaintenancePlanFromProcedureButton',
    text: 'New',
    icon: 'fa-plus',
    isDisabled: false,
    tooltipSettings: {
      text: 'Click to create a new Maintenance Plan for this Maintenance Procedure',
      placement: 'right',
      ariaLabel: 'Create a new Maintenance Plan for this Maintenance Procedure'
    }
  };

  public confirmMessageBoxConfiguration: MessageBoxConfiguration = {
    showYesNoButtons: true
  };

  @ViewChild('confirmNewMaintenancePlanMessageBox')
  public confirmNewMaintenancePlanMessageBox: LcMessageBox2Component;

  @ViewChild('maintenancePlanDataWrapper')
  public maintenancePlanDataWrapper: LcDataWrapperComponent;
  public maintenancePlanDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenancePlanDataWrapper',
    title: 'Maintenance Plans',
    showRefresh: true,
    sortSettings: {
      defaultSortField: 'nomenclature',
      sortDirection: ''
    },
    dataFields: [
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, clickCallback: (plan) => this.viewPlan(plan.id)},
      {name: 'product', label: 'Product', filterable: true, sortable: true},
      {name: 'ecn', label: 'ECN', filterable: true, sortable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    isInnerObject: true
  };

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private loginService: LoginService) {
    super();
  }

  private static mapExtraFields(maintenancePlans: MaintenancePlan[]): MaintenancePlan[] {
    return maintenancePlans.map(maintenancePlan => {
      return {
        ...maintenancePlan,
        nomenclature: maintenancePlan.nomenclatureRef.nomenclatureText,
        product: maintenancePlan.itemRef?.commonModel || '',
        ecn: maintenancePlan.assetRef?.identifier || ''
      };
    });
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes) {
      this.addCreateNewPlanHeaderButton();
      if (changes.maintenanceProcedure && this.isDataLoaded) {
        this.onLoadMaintenancePlans();
      }
    }
  }

  private addCreateNewPlanHeaderButton(): void {
    if (!this.maintenanceProcedure.isDraft && this.maintenanceProcedure.isActive && this.isAllowedToCreateNewMaintenancePlan()) {
      const headerButtons = this.maintenancePlanDataWrapperSettings.headerButtons;
      headerButtons.push(this.createNewMaintenancePlanDataWrapperButton);
    }
  }

  private isAllowedToCreateNewMaintenancePlan(): boolean {
    const isMaintenanceProcedureAtUsersNode = this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId());
    return this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_FROM_PROCEDURE) && isMaintenanceProcedureAtUsersNode;
  }

  public onLoadMaintenancePlans(): void {
    this.isLoading = true;
    this.isDataLoaded = true;
    this.maintenanceProcedureApiService.getMaintenancePlansForMaintenanceProcedure(this.maintenanceProcedure.id).pipe(
      takeUntil(this.destroy$),
      map(maintenanceProcedures => MaintenancePlansComponent.mapExtraFields(maintenanceProcedures)),
      finalize(() => this.isLoading = false)
    ).subscribe(maintenancePlans => {
      this.maintenancePlanDataWrapper.populateDataList(maintenancePlans);
    });
  }

  public onCreateNewMaintenancePlanClicked(): void {
    this.confirmNewMaintenancePlanMessageBox.showDialog();
  }

  public onConfirmCreateNewMaintenancePlanClicked($event: ButtonTypeEnum): void {
    if ($event === ButtonTypeEnum.Yes) {
      const procedureSummary = {
        id: this.maintenanceProcedure.id,
        procedureIdentifier: this.maintenanceProcedure.procedureIdentifier,
        procedureTitle: this.maintenanceProcedure.procedureTitle,
        versionNumber: this.maintenanceProcedure.versionNumber
      };
      this.navigationService.navigateToStateWithDataAndOptions(
        RouteConstants.NEW_MAINTENANCE_PLAN,
        {procedureSummary: procedureSummary},
        {location: 'replace'});
    }
  }

  private viewPlan(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_PLAN_DETAILS, {id});
  }
}
