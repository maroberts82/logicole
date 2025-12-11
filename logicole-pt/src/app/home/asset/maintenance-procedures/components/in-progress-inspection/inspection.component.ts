import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {MaintenanceProcedure} from '../../models/maintenance-procedure.model';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-in-progress-inspection',
  templateUrl: './inspection.component.html'
})
export class InspectionComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public procedure: MaintenanceProcedure = new MaintenanceProcedure();

  public editMode: boolean = false;
  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public canEdit: boolean;
  public ipiCandidate: boolean;
  public ipiNotes: string = '';

  private isProcAuthoritative: boolean;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private utilService: UtilService,
              public maintenanceProcedureService: MaintenanceProcedureService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.load();
  }

  private load(): void {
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

  public cancel() {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
  }

  public edit(): void {
    this.editMode = true;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.ipiCandidate = this.maintenanceProcedureService.currentMaintenanceProcedure.ipiCandidate;
    this.ipiNotes = this.maintenanceProcedureService.currentMaintenanceProcedure.ipiNotes;
  }

  public save(): void {
    this.maintenanceProcedureService.saveInspection(this.maintenanceProcedureService.currentMaintenanceProcedure.id, this.ipiCandidate ? 'true' : 'false', this.ipiNotes).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.editMode = false;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
      this.notificationService.successMsg('In Progress Inspection saved successfully');
    });
  }

  public isEditMode(): boolean {
    return this.editMode;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public get yesNo(): object[] {
    return [{value: true, text: 'Yes'}, {value: false, text: 'No'}];
  }

  public updateIpiCandidateYesNo(): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.maintenanceProcedureService.editProcedure.ipiCandidate = this.ipiCandidate;
    }
  }

  public updateIpiNotes(): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.maintenanceProcedureService.editProcedure.ipiNotes = this.ipiNotes;
    }
  }

}
