import {Component, Input, OnChanges, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ToolMaterial} from '../../models/tool-material.model';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-tools-and-materials',
  templateUrl: './tools-and-materials.component.html'
})
export class ToolsAndMaterialsComponent implements OnChanges, OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public toolsAndMaterials: Array<ToolMaterial> = [];

  @ViewChild('toolsAndMaterialsForm') public toolsAndMaterialsForm: NgForm;

  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public canEdit: boolean;
  public editMode: boolean;
  private isProcAuthoritative: boolean;
  private originalToolsAndMaterials: Array<ToolMaterial>;

  constructor(private notificationService: NotificationService,
              public maintenanceProcedureService: MaintenanceProcedureService,
              public permissionService: PermissionService,
              private logger: LoggerService,
              private utilService: UtilService) {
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
      this.toolsAndMaterials = this.maintenanceProcedureService.currentMaintenanceProcedure.toolsAndMaterials;
    }
  }

  public onCancel(): void {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.toolsAndMaterials = this.originalToolsAndMaterials;
    this.originalToolsAndMaterials = null;
  }

  public delete(index: number): void {
    this.toolsAndMaterials.splice(index, 1);
    this.updateEditProcedure();
  }

  public onEdit(): void {
    this.editToolsAndMaterials();
  }

  public onNew(): void {
    if (!this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.editToolsAndMaterials();
    }

    const toolMaterial = new ToolMaterial();
    toolMaterial.isNew = true;
    toolMaterial.description = '';
    this.toolsAndMaterials.unshift(toolMaterial);
    this.updateEditProcedure();
  }

  private editToolsAndMaterials(): void {
    if (!this.editMode) {
      this.originalToolsAndMaterials = this.utilService.deepCopy(this.toolsAndMaterials);
      this.editMode = true;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    }
  }

  public onSave(): void {
    if (this.toolsAndMaterialsAreValid()) {
      this.removeMarkedForDeleteToolsAndMaterials();
      this.maintenanceProcedureService.saveToolsAndMaterials(this.toolsAndMaterials).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.editMode = false;
        this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
        this.notificationService.successMsg('Tools and Materials saved successfully');
      });
    }
  }

  public toolsAndMaterialsAreValid(): boolean {
    if (!this.toolsAndMaterialsForm.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.toolsAndMaterialsForm));
      return false;
    }
    return true;
  }

  private removeMarkedForDeleteToolsAndMaterials(): void {
    this.toolsAndMaterials = this.toolsAndMaterials.filter(toolsAndMaterials => !toolsAndMaterials.isMarkedForDelete);
  }

  public trackIndex(index: number, value: any): number {
    return index;
  }

  private updateEditProcedure(): void {
    this.maintenanceProcedureService.editProcedure.toolsAndMaterials = this.toolsAndMaterials;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRemoveToolsAndMaterial(index: number): void {
    this.toolsAndMaterials.splice(index, 1);
  }
}
