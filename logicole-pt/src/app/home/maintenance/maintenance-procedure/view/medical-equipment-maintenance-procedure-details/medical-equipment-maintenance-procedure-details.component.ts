import {Component, OnInit, ViewChild} from '@angular/core';
import {Observable, of, Subject} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {catchError, takeUntil, tap} from 'rxjs/operators';
import {BaseMaintenanceProcedureComponent} from '../../components/base-maintenance-procedure/base-maintenance-procedure.component';
import {LoginService, NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';


@Component({
  selector: 'lc-medical-equipment-maintenance-procedure-details',
  templateUrl: './medical-equipment-maintenance-procedure-details.component.html'
})

export class MedicalEquipmentMaintenanceProcedureDetailsComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public pageTitle: string = 'Maintenance Procedure Details';

  public maintenanceProcedure$: Observable<MaintenanceProcedure>;
  public isAllowedToDelete: boolean;
  public confirmMessageBoxConfiguration: MessageBoxConfiguration = {
    showYesNoButtons: true
  };
  @ViewChild('confirmDeleteMessageBox')
  public messageBox: LcMessageBox2Component;
  public activeTab: string = 'general';

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params() && this.transition.params().id) {
      this.loadMaintenanceProcedure(this.transition.params().id);
      this.activeTab = this.transition.params().selectedTab || 'general';
    } else {
      this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES);
    }
  }

  private loadMaintenanceProcedure(id: string): void {
    this.maintenanceProcedure$ = this.maintenanceProcedureApiService.findById(id).pipe(
      takeUntil(this.destroy$),
      catchError(error => this.processLoadError(error)),
      tap(maintenanceProcedure => this.determineIsAllowedToDelete(maintenanceProcedure))
    );
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_PROCEDURES);
    return of(null);
  }

  private determineIsAllowedToDelete(maintenanceProcedure: MaintenanceProcedure): void {
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_DELETE) && maintenanceProcedure.managedByNodeRef.id === this.loginService.getCurrentUserProfileNodeRefId();
  }

  public onBack(): void {
      this.navigationService.back();
  }

  public onDelete(id: string): void {
    this.maintenanceProcedureApiService.deleteById(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Maintenance Procedure has been deleted successfully.');
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES);
      });
  }

  public onConfirmDeleteButtonClicked($event: ButtonTypeEnum, id: string): void {
    if ($event === ButtonTypeEnum.Yes) {
      this.onDelete(id);
    }
  }
}
