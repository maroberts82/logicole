import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Observable} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {MiscellaneousSupply, SpecialCharacter} from '@lc-maintenance-procedure-models';
import {MessageBoxConfiguration} from '@lc-app-models';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {BaseReferenceDataComponent} from "../../base-reference-data/base-reference-data.component";

@Component({
  selector: 'lc-miscellaneous-supplies',
  templateUrl: './miscellaneous-supplies.component.html'
})
export class MiscellaneousSuppliesComponent extends BaseReferenceDataComponent<MiscellaneousSupply> implements OnInit, OnDestroy {

  @ViewChild('miscellaneousSuppliesDataWrapper', {static: true})
  public miscellaneousSuppliesDataWrapper: LcDataWrapperComponent;
  @ViewChild('newMiscellaneousSupplyForm', {static: false})
  public newMiscellaneousSupplyForm: NgForm;

  public displayedMiscellaneousSupplies: Array<MiscellaneousSupply> = [];
  public readonly dataReferenceTitle: string = 'Miscellaneous Supplies';
  public isAllowedToCreate: boolean;
  public newMiscellaneousSupply: MiscellaneousSupply;
  public editMiscellaneousSupply: MiscellaneousSupply;
  public isAllowedToEdit: boolean;
  public isAllowedToDelete: boolean;
  public specialCharacters$: Observable<SpecialCharacter[]>;

  public miscellaneousSuppliesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'miscellaneousSuppliesDataWrapper',
    title: 'Miscellaneous Supplies',
    dataFields: [
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'miscellaneousSupplies',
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
    this.isAllowedToCreate = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MISCELLANEOUS_SUPPLIES_CREATE);
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MISCELLANEOUS_SUPPLIES_EDIT);
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MISCELLANEOUS_SUPPLIES_DELETE);

    this.loadMiscellaneousSupplies();

    this.specialCharacters$ = this.maintenanceProcedureApiService.getSpecialCharacters();
  }

  private loadMiscellaneousSupplies(): void {
    this.maintenanceProcedureApiService.getMiscellaneousSupplies()
      .pipe(takeUntil(this.destroy$))
      .subscribe(equipmentAndTools => this.miscellaneousSuppliesDataWrapper.populateDataList(equipmentAndTools));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onDataDisplayUpdated(miscellaneousSupplies: MiscellaneousSupply[]): void {
    this.displayedMiscellaneousSupplies = miscellaneousSupplies || [];
  }

  public trackBy(index: number, miscellaneousSupplies: MiscellaneousSupply) {
    return miscellaneousSupplies.id;
  }

  public onNewMiscellaneousSupply(): void {
    this.newMiscellaneousSupply = new MiscellaneousSupply();
    this.onNew();
  }

  public onCancelNewMiscellaneousSupply(): void {
    this.newMiscellaneousSupply = null;
    this.onCancelNew();
  }

  public onSaveNewMiscellaneousSupply(): void {
    if (this.newMiscellaneousSupplyForm.valid) {
      this.createNewMiscellaneousSupplies();
      this.onSaveNew()
    } else {
      this.showInvalidFormMessage();
    }
  }

  private createNewMiscellaneousSupplies(): void {
    this.maintenanceProcedureApiService.addMiscellaneousSupply(this.newMiscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Miscellaneous Supply was successfully added');
        this.loadMiscellaneousSupplies();
        this.newMiscellaneousSupply = null;
      });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newMiscellaneousSupplyForm));
  }

  public onEditMiscellaneousSupply(miscellaneousSupplies: MiscellaneousSupply): void {
    this.editMiscellaneousSupply = this.utilService.deepCopy(miscellaneousSupplies);
    this.onEdit();
  }

  public onSaveEdit(): void {
    this.maintenanceProcedureApiService.updateMiscellaneousSupply(this.editMiscellaneousSupply)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Miscellaneous Supply was successfully updated');
        this.loadMiscellaneousSupplies();
        this.onEditSave();
        this.editMiscellaneousSupply = null;
      });
  }

  public onCancelEditMiscellaneousSupply(): void {
    this.editMiscellaneousSupply = null;
    this.onCancelEdit();
  }

  public onRemove(): void {
    this.onEdit();
  }

  public onConfirmRemove(miscellaneousSupplies: MiscellaneousSupply): void {
    this.maintenanceProcedureApiService.deleteMiscellaneousSupply(miscellaneousSupplies.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Miscellaneous Supplies was successfully deleted');
        this.loadMiscellaneousSupplies();
        this.onRemoveConfirm();
      });
  }

  public onCancelRemove(): void {
    this.onCancelEdit();
  }
}
