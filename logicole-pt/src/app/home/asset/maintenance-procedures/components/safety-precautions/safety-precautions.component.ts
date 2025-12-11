import {Component, Input, OnChanges, OnDestroy, OnInit} from '@angular/core';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedure} from '../../models/maintenance-procedure.model';

@Component({
  selector: 'lc-safety-precautions',
  templateUrl: './safety-precautions.component.html'
})
export class SafetyPrecautionsComponent implements OnInit, OnDestroy, OnChanges {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public procedure: MaintenanceProcedure;
  public originalSafetyPrecautions: string;
  public editMode: boolean = false;
  public canEdit: boolean;

  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;

  private isProcAuthoritative: boolean;

  constructor(public maintenanceProcedureService: MaintenanceProcedureService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private utilService: UtilService,
              public notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.load();
  }

  public ngOnChanges(): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.procedure = this.maintenanceProcedureService.editProcedure;
    }
  }

  private load(): void {
    if (!this.procedure.safetyPrecautions) {
      this.procedure.safetyPrecautions = null;
    }
    this.isProcAuthoritative = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();
    if (this.isProcAuthoritative) {
      if (this.permissionService.checkElements(this.updateRpssElement)) {
        this.canEdit = true;
      }
    } else {
      if (this.permissionService.checkElements(this.editElement)) {
        this.canEdit = true;
      }
    }
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshComponents$,
      this.load.bind(this));
  }

  public startEditSafety(): void {
    this.editMode = true;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.originalSafetyPrecautions = this.procedure.safetyPrecautions;
  }

  public cancelEditSafety(): void {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.procedure.safetyPrecautions = this.originalSafetyPrecautions;
    this.originalSafetyPrecautions = null;
  }

  public saveEditSafety(): void {
    this.maintenanceProcedureService.editProcedure.safetyPrecautions = this.procedure.safetyPrecautions;
    this.maintenanceProcedureService.saveSafety().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.editMode = false;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
      this.maintenanceProcedureService.editProcedure.safetyPrecautions = null;
      this.notificationService.successMsg('Safety Precautions saved successfully');
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
