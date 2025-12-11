import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {GenericPart} from '@lc-maintenance-procedure-models';
import {takeUntil} from 'rxjs/operators';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {BaseReferenceDataComponent} from "../../base-reference-data/base-reference-data.component";

@Component({
  selector: 'lc-generic-parts',
  templateUrl: './generic-parts.component.html'
})
export class GenericPartsComponent extends BaseReferenceDataComponent<GenericPart> implements OnInit, OnDestroy {

  @ViewChild('genericPartsDataWrapper', {static: true})
  public genericPartsDataWrapper: LcDataWrapperComponent;
  @ViewChild('newGenericPartForm', {static: false})
  public newGenericPartForm: NgForm;

  public displayedParts: Array<GenericPart> = [];
  public readonly dataReferenceTitle: string = 'Generic Part';
  public isAllowedToCreate: boolean;
  public newGenericPart: GenericPart;
  public editGenericPart: GenericPart;
  public isAllowedToEdit: boolean;
  public isAllowedToDelete: boolean;

  public genericPartsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'genericPartsDataWrapper',
    title: 'Generic Parts',
    dataFields: [
      {name: 'number', label: 'Part Number', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Part Description', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturer', label: 'Part Manufacturer', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Part Number', fieldName: 'number'},
        {header: 'Part Description', fieldName: 'description'},
        {header: 'Part Manufacturer', fieldName: 'manufacturer'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'genericParts',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
  };

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();

  }

  public ngOnInit(): void {
    this.isAllowedToCreate = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_GENERIC_PART_CREATE);
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_GENERIC_PART_EDIT);
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_GENERIC_PART_DELETE);

    this.loadGenericParts();
  }

  private loadGenericParts(): void {
    this.maintenanceProcedureApiService.getGenericParts()
      .pipe(takeUntil(this.destroy$))
      .subscribe(genericParts => this.genericPartsDataWrapper.populateDataList(genericParts));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onDataDisplayUpdated(parts: GenericPart[]): void {
    this.displayedParts = parts || [];
  }

  public trackParts(index: number, part: GenericPart) {
    return part.id;
  }

  public onNewGenericPart(): void {
    this.newGenericPart = new GenericPart();
    this.onNew();
  }

  public onCancelNewGenericPart(): void {
    this.newGenericPart = null;
    this.onCancelNew();
  }

  public onSaveNewGenericPart(): void {
    if (this.newGenericPartForm.valid) {
      this.createNewGenericPart();
      this.onSaveNew();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private createNewGenericPart(): void {
    this.maintenanceProcedureApiService.addGenericPart(this.newGenericPart)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Generic Part was successfully added');
        this.loadGenericParts();
        this.newGenericPart = null;
      });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newGenericPartForm));
  }

  public onEditGenericPart(genericPart: GenericPart): void {
    this.editGenericPart = this.utilService.deepCopy(genericPart);
    this.onEdit();
  }

  public onSaveEdit(): void {
    this.maintenanceProcedureApiService.updateGenericPart(this.editGenericPart)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Generic Part was successfully updated');
        this.loadGenericParts();
        this.onEditSave();
        this.editGenericPart = null;
      });
  }

  public onCancelRemove(): void {
    this.onCancelEdit();
  }

  public onRemove(): void {
    this.onEdit();
  }

  public onCancelEditGenericPart(): void {
    this.editGenericPart = null;
    this.onCancelEdit();
  }

  public onConfirmRemove(genericPart: GenericPart): void {
    this.maintenanceProcedureApiService.deleteGenericPart(genericPart.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Generic Part was successfully deleted');
        this.loadGenericParts();
        this.onRemoveConfirm();
      });
  }
}
