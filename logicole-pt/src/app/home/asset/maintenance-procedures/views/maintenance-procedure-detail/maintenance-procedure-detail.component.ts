import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {Attachment, MessageBoxConfiguration, Note} from '@lc-app-models';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {LcMessageBoxComponent, LcNotesComponent} from '@lc-common-components';
import {MaintenanceProcedure} from '../../models/maintenance-procedure.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ProcedureDetailHeaderComponent} from '../../components/procedure-detail-header/procedure-detail-header.component';
import {Transition} from '@uirouter/core';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {Tasks} from '../../models/tasks.model';
import {TasksComponent} from '../../components/tasks/tasks.component';
import {ResourcesComponent} from '../../components/resources/resources.component';
import {ToolsAndMaterialsComponent} from '../../components/tools-and-materials/tools-and-materials.component';

@Component({
  selector: 'lc-maintenance-procedures-detail',
  templateUrl: './maintenance-procedure-detail.component.html'
})
export class MaintenanceProcedureDetailComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly TASKS_TAB = 'tasks';
  public readonly SAFETY_PRECAUTIONS_TAB = 'safety-precautions';
  public readonly TOOLS_MATERIALS_TAB = 'tools-materials';
  public readonly RESOURCES_TAB = 'resources';
  public readonly REVIEW_TAB = 'review';
  public readonly ATTACHMENTS_TAB = 'attachments';
  public readonly NOTES_TAB = 'notes';
  public readonly IN_PROGRESS_INSPECTION_TAB = 'in-progress-inspection';
  public activeTab = this.TASKS_TAB;
  public cloneElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_CLONE;
  public createElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_CREATE;
  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public isNotesReadOnly: boolean = true;
  public isAttachmentsReadOnly: boolean = true;
  public isAuthoritativeData: boolean;
  public containsSchedules: boolean;
  public canClone: boolean;
  public canEdit: boolean;
  public headerTitle: string;
  public currentPage: number;
  public documentTypes: string[] = [];

  @ViewChild('detailHeaderComponent') public detailHeaderComponent: ProcedureDetailHeaderComponent;
  @ViewChild('notesComponent') public notesComponent: LcNotesComponent;
  @ViewChild('tasksComponent') public tasksComponent: TasksComponent;
  @ViewChild('resourcesComponent') public resourcesComponent: ResourcesComponent;
  @ViewChild('toolsAndMaterialsComponent') public toolsAndMaterialsComponent: ToolsAndMaterialsComponent;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public maxFileSize: number;

  constructor(public maintenanceProcedureService: MaintenanceProcedureService,
              public navService: StateNavigationService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private transition: Transition) {
    this.maintenanceProcedureService.getMaxPostSize().pipe(takeUntil(this.destroy$)).subscribe(value => this.maxFileSize = value);
  }

  public ngOnInit(): void {
    this.currentPage = this.maintenanceProcedureService.currentProcedurePosition;
    if (this.transition.params() && this.transition.params().id) {
      this.maintenanceProcedureService.populateSelectedMaintenanceProcedures([this.transition.params().id]).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.setupPage();
      });
    } else {
      this.setupPage();
    }
    this.maintenanceProcedureService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });
    this.subscribeToRefreshComponents();

  }

  private setupPage(): void {
    this.currentProcedureInAnySchedules();
    this.determinePermissions();
    this.load();
  }

  private load(): void {
    this.determineHeaderTitle();
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshComponents$,
      this.load.bind(this));
  }

  private determinePermissions(): void {
    this.logger.info('determinePermissions');
    this.isAuthoritativeData = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();

    if (this.permissionService.checkElements(this.cloneElement)) {
      this.canClone = true;
    }

    if (this.permissionService.checkElements(this.editElement) && !this.isAuthoritativeData && !this.maintenanceProcedureService.isSectionBeingEdited) {
      this.isNotesReadOnly = false;
    }

    if (this.permissionService.checkElements(this.editElement) && !this.isAuthoritativeData) {
      this.isAttachmentsReadOnly = false;
    }

    if (this.permissionService.checkElements(this.updateRpssElement) && this.isAuthoritativeData && !this.maintenanceProcedureService.isSectionBeingEdited) {
      this.isNotesReadOnly = false;
      this.isAttachmentsReadOnly = false;
    }

    if (this.isAuthoritativeData) {
      if (this.permissionService.checkElements(this.updateRpssElement)) {
        this.canEdit = true;
      }
    } else {
      if (this.permissionService.checkElements(this.editElement)) {
        this.canEdit = true;
      }
    }
  }

  private determineHeaderTitle(): void {
    if (!this.maintenanceProcedureService.currentMaintenanceProcedure.procedureIdentifier) {
      this.isAuthoritativeData = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();
      if (this.isAuthoritativeData) {
        this.headerTitle = 'New Real Property System Standard (RPSS) Maintenance Procedure';
      } else {
        this.headerTitle = 'New Maintenance Procedure';
      }
    } else {
      this.headerTitle = this.maintenanceProcedureService.currentMaintenanceProcedure.procedureIdentifier;
    }
  }

  public saveAttachment(attachment: Attachment): void {
    this.maintenanceProcedureService.saveAttachment(attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      const attachmentIndex = this.maintenanceProcedureService.currentMaintenanceProcedure.attachments.findIndex(a => a.fileRef.fileId === attachment.fileRef.fileId);
      this.maintenanceProcedureService.currentMaintenanceProcedure.attachments[attachmentIndex] = response;
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public addAttachment(attachment: Attachment): void {
    this.maintenanceProcedureService.saveAttachment(attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.maintenanceProcedureService.currentMaintenanceProcedure.attachments.push(response);
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public removeAttachment(attachmentId: string): void {
    this.maintenanceProcedureService.removeAttachment(attachmentId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.maintenanceProcedureService.currentMaintenanceProcedure.attachments = response;
      this.notificationService.successMsg('Attachment removed successfully');
    });
  }

  public saveNote(noteToSave: Note): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.maintenanceProcedureService.editProcedure.notes.push(noteToSave);
      this.notesComponent.updateNotes(this.maintenanceProcedureService.editProcedure.notes);
    } else {
      this.maintenanceProcedureService.saveNote(noteToSave).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        this.maintenanceProcedureService.currentMaintenanceProcedure.notes = response.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
    }
  }

  public removeNote(noteToRemove: Note): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      const index = this.maintenanceProcedureService.editProcedure.notes.indexOf(noteToRemove);
      this.maintenanceProcedureService.editProcedure.notes.splice(index, 1);
      this.notesComponent.updateNotes(this.maintenanceProcedureService.editProcedure.notes);
    } else {
      this.maintenanceProcedureService.removeNote(noteToRemove).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        this.maintenanceProcedureService.currentMaintenanceProcedure.notes = response.notes;
        this.notificationService.successMsg('Note removed successfully');
      });
    }
  }

  public confirmDeleteProcedure(): void {
    this.messageBox.showDialog();
  }

  public deleteProcedure(value): void {
    if (value === 'Yes') {
      this.maintenanceProcedureService.deleteProcedure().pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.notificationService.successMsg('Maintenance Procedure deleted successfully');
        this.navService.back();
      });
    }
  }

  public cloneProcedure(currentProcedure: MaintenanceProcedure) {
    currentProcedure.authoritativeSourceRef = null;
    this.maintenanceProcedureService.startClonedMaintenanceProcedure(currentProcedure.id).subscribe(() => this.determineHeaderTitle());
  }

  public saveNewProcedure(): void {
    if (this.tasksAreValid() && this.occupancyTypesAreValid() && this.resourcesAreValid()
      && this.toolsAndMaterialsAreValid() && this.isMaintenanceProcedureValid()) {
      this.maintenanceProcedureService.editProcedure.tasks = this.tasksComponent.tasksToEdit.map(task => task.description);

      if (this.maintenanceProcedureService.isCurrentProcedureAuthoritative()) {
        this.sendNewRpssProcedure();
      } else {
        this.sendNewProcedure();
      }
    }
  }

  private sendNewProcedure() {
    this.logger.info('sendNewProcedure');
    this.maintenanceProcedureService.saveNewProcedure().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.notificationService.successMsg('Maintenance Procedure saved successfully');
      this.determineHeaderTitle();
      this.determinePermissions();
    });
  }

  private sendNewRpssProcedure() {
    this.logger.info('sendNewRpssProcedure');
    this.maintenanceProcedureService.saveNewRpssProcedure().pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.notificationService.successMsg('RPSS Maintenance Procedure saved successfully');
      this.determineHeaderTitle();
      this.determinePermissions();
    });
  }

  public cancelNewProcedure(): void {
    this.maintenanceProcedureService.cancelNewProcedure();
    if (this.maintenanceProcedureService.selectedMaintenanceProcedures.length === 0) {
      this.navService.back();
    }
    this.determineHeaderTitle();
  }

  public selectedDetailChanged(index: number): void {
    this.maintenanceProcedureService.selectedDetailChanged(index);
  }

  private currentProcedureInAnySchedules() {
    this.containsSchedules = false;
    const currentProc = this.maintenanceProcedureService.currentMaintenanceProcedure;
    if (currentProc && typeof currentProc.scheduleCheck !== 'undefined') {
      if (currentProc.scheduleCheck.includedInAnySchedules) {
        this.containsSchedules = true;
      }
    }
  }

  public onBack(): void {
    this.maintenanceProcedureService.clearState();
    this.navService.back();
  }

  private isMaintenanceProcedureValid(): boolean {
    return this.detailHeaderComponent.isDetailHeaderValid();
  }

  private occupancyTypesAreValid(): boolean {
    return this.detailHeaderComponent.occupancyTypesAreValid();
  }

  private tasksAreValid(): boolean {
    return this.tasksComponent.tasksAreValid();
  }

  private toolsAndMaterialsAreValid(): boolean {
    return this.toolsAndMaterialsComponent.toolsAndMaterialsAreValid();
  }

  private resourcesAreValid(): boolean {
    return this.resourcesComponent.resourcesAreValid();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public hideNotes() {
    return this.maintenanceProcedureService.newMaintenanceProcedure;
  }
}
