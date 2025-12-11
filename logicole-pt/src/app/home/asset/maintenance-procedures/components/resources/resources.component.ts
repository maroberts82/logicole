import {Component, Input, OnChanges, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Resource} from '../../models/resource.model';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-resources',
  templateUrl: './resources.component.html',
})
export class ResourcesComponent implements OnChanges, OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public resources: Array<Resource> = [];

  @ViewChild('resourcesForm')
  public resourcesForm: NgForm;

  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public editMode: boolean;
  public canEdit: boolean;
  public showDeleteActions: boolean = false;
  private originalResources: Array<Resource>;
  private isProcAuthoritative: boolean;

  constructor(private notificationService: NotificationService,
              public maintenanceProcedureService: MaintenanceProcedureService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              public utilService: UtilService) {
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

  public ngOnChanges(): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.resources = this.maintenanceProcedureService.editProcedure.resources;
    }
  }

  public onCancel(): void {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.resources = this.originalResources;
    this.originalResources = null;
  }

  public onEdit(): void {
    this.editResources();
  }

  public onEditRow(resource){
    this.editResources();
    resource.isMarkedForEdit = true;
  }

  public onNew(): void {
    if (!this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.editResources();
    }

    const newResource = {
      description: '',
      id: '',
      name: '',
      isMarkedForDelete: false,
      isMarkedForEdit: true,
    };

    this.resources.unshift(newResource);
  }

  private editResources(): void {
    if (!this.editMode) {
      this.originalResources = this.utilService.deepCopy(this.resources);
      this.editMode = true;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    }
  }


  private updateResource(data, successMsg): void{
    this.maintenanceProcedureService.saveResources(data).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.editMode = false;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
      this.notificationService.successMsg(successMsg);
    });
  }

  public onDeleteConfirmation() {
    this.resources = this.resources.filter( task => !task.isMarkedForDelete);
    this.showDeleteActions = false;
    if (!this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.updateResource(this.resources, 'Resource deleted successfully');
    }
  }

  public onSave(): void {
    if (this.resourcesAreValid()) {
      const updateResourceList = this.resources.filter(resource => !resource.isMarkedForDelete);
      this.resources = updateResourceList;
      this.updateResource(updateResourceList, 'Resource saved successfully');
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.resourcesForm));
    }
  }

  public resourcesAreValid(): boolean {
    if (!this.resourcesForm.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.resourcesForm));
      return false;
    }
    return true;
  }

  public trackIndex(index: number, value: any): number {
    return index;
  }

  public isEditMode(): boolean {
    return this.editMode || this.maintenanceProcedureService.newMaintenanceProcedure;
  }

  private updateEditProcedure(): void {
    this.maintenanceProcedureService.editProcedure.resources = this.resources;
  }

  public onDelete(task, isForDelete): void {
    this.showDeleteActions = isForDelete;
    task.isMarkedForDelete = isForDelete;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
