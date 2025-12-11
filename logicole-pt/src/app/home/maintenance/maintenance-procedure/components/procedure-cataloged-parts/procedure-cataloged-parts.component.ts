import {Component, OnInit, ViewChild} from '@angular/core';
import {CatalogedPart, MaintenanceProcedureCatalogedPart} from '@lc-maintenance-procedure-models';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {map, takeUntil} from 'rxjs/operators';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';

class CatalogedPartOption extends CatalogedPart {
  public displayText: string;

  constructor(catalogedPart: CatalogedPart) {
    super(catalogedPart);
    this.displayText = `${catalogedPart.manufacturerCatalogNumber} - ${catalogedPart.description}`;
  }
}

@Component({
  selector: 'lc-procedure-cataloged-parts',
  templateUrl: './procedure-cataloged-parts.component.html'
})
export class ProcedureCatalogedPartsComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  @ViewChild('catalogedPartsDataWrapper', {static: true})
  public catalogedPartsDataWrapper: LcDataWrapperComponent;
  public catalogedPartsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogedPartsDataWrapper',
    title: 'Cataloged Parts',
    sortSettings: {
      defaultSortField: 'number',
      sortDirection: ''
    },
    dataFields: [
      {name: 'catalogedPart.manufacturerCatalogNumber', label: 'Number ', filterable: true, sortable: true},
      {name: 'catalogedPart.description', label: 'Description', filterable: true, sortable: true},
      {name: 'catalogedPart.manufacturer', label: 'Manufacturer', filterable: true, sortable: true},
      {name: 'quantity', label: 'Quantity', filterable: true, sortable: true},
      {name: 'maintenanceIntervalType', label: 'Maintenance Interval Type', filterable: true, sortable: true},
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true,
    isCollapsible: true
  };

  private newCatalogedPartHeaderButton: LcHeaderButton = {
    actionId: 'newCatalogedPart', text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    callback: () => this.onNew(),
    tooltipSettings: {
      text: 'New',
      ariaLabel: 'New Cataloged Part',
      placement: 'top'
    }
  };


  @ViewChild('catalogedPartsForm')
  public catalogedPartsForm: NgForm;

  public displayCatalogedParts = [];
  public newCatalogedPart: MaintenanceProcedureCatalogedPart;
  public catalogedPartDropdownOptions: CatalogedPartOption[] = [];
  public maintenanceIntervalTypeDropdownOptions: string[] = [];
  public catalogedPartsInEdit: Map<string, MaintenanceProcedureCatalogedPart> = new Map<string, MaintenanceProcedureCatalogedPart>();
  public isAllowedToEdit: boolean = false;
  public showDeleteActions: boolean = false;

  constructor(private loginService: LoginService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              public utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_CATALOGED_PARTS_EDIT) && this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId());
    this.updateDataWrapperButtons();
    this.loadMaintenanceIntervalTypeDropdownOptions();
    this.loadCatalogedPartDropdownOptions();
    this.loadMaintenanceProcedureCatalogedParts();
  }

  protected editDisabledHasChanged(): void {
    this.updateDataWrapperButtons();
  }

  private loadMaintenanceIntervalTypeDropdownOptions(): void {
    this.maintenanceProcedureApiService.getMaintenanceIntervalTypes().pipe(
      takeUntil(this.destroy$),
    ).subscribe(maintenanceIntervalTypes => this.maintenanceIntervalTypeDropdownOptions = maintenanceIntervalTypes);
  }

  public updateDataWrapperButtons(): void {
    this.catalogedPartsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.newCatalogedPartHeaderButton.isDisabled = this.isEditDisabled || !this.utilService.isNullOrEmpty(this.newCatalogedPart);
      this.catalogedPartsDataWrapperSettings.headerButtons.push(this.newCatalogedPartHeaderButton);
    }
  }

  public loadMaintenanceProcedureCatalogedParts(): void {
    this.displayCatalogedParts = ProcedureCatalogedPartsComponent.mapExtraFields(this.maintenanceProcedure.catalogedParts);
    if (this.catalogedPartsDataWrapper && this.catalogedPartsDataWrapper.populateDataList) {
      this.catalogedPartsDataWrapper.populateDataList(this.displayCatalogedParts);
    }
  }

  private loadCatalogedPartDropdownOptions(): void {
    this.maintenanceProcedureApiService.getCatalogedParts().pipe(
      takeUntil(this.destroy$),
      map(catalogedParts => catalogedParts.map(catalogedPart => new CatalogedPartOption(catalogedPart)))
    ).subscribe(catalogedPartOptions => this.catalogedPartDropdownOptions = catalogedPartOptions);
  }

  private static mapExtraFields(maintenanceProcedureCatalogedParts: MaintenanceProcedureCatalogedPart[]): any {
    return maintenanceProcedureCatalogedParts.map(maintenanceProcedureCatalogedPart => {
      return {
        ...maintenanceProcedureCatalogedPart,
        number: maintenanceProcedureCatalogedPart.catalogedPart.manufacturerCatalogNumber,
        description: maintenanceProcedureCatalogedPart.catalogedPart.description,
        manufacturer: maintenanceProcedureCatalogedPart.catalogedPart.manufacturer,
        isMarkedForDelete: false,
        isMarkedForEdit: false
      };
    });
  }

  public onNew(): void {
    this.newCatalogedPart = new MaintenanceProcedureCatalogedPart();
    this.onEdit();
  }

  public onSave(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): void {
    if (this.catalogedPartsForm.valid) {
      if (maintenanceProcedureCatalogedPart.catalogedPartId) {
        this.updateMaintenanceProcedureCatalogedPart(maintenanceProcedureCatalogedPart);
      } else {
        this.addMaintenanceProcedureCatalogedPart(maintenanceProcedureCatalogedPart);
      }
    } else {
      this.showInvalidFormMessage();
    }
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.catalogedPartsForm));
  }

  private updateMaintenanceProcedureCatalogedPart(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart) {
    this.maintenanceProcedureApiService.updateMaintenanceProcedureCatalogedPart(this.maintenanceProcedure.id, maintenanceProcedureCatalogedPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.showDeleteActions = false;
      this.onSuccessRefresh(maintenanceProcedure);
      this.notificationService.successMsg('Cataloged Part updated successfully');
      this.catalogedPartsInEdit.delete(maintenanceProcedureCatalogedPart.catalogedPartId);
      this.loadMaintenanceProcedureCatalogedParts();
    });
  }

  private addMaintenanceProcedureCatalogedPart(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart) {
    this.maintenanceProcedureApiService.addMaintenanceProcedureCatalogedPart(this.maintenanceProcedure.id, maintenanceProcedureCatalogedPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.onSuccessRefresh(maintenanceProcedure);
      this.notificationService.successMsg('Cataloged Part added successfully');
      this.newCatalogedPart = null;
      this.loadMaintenanceProcedureCatalogedParts();
    });
  }

  public onCancelNew(): void {
    this.newCatalogedPart = null;
    this.onCancelEdit();
  }

  public trackIndex(index: number, value: MaintenanceProcedureCatalogedPart): string {
    return value.catalogedPartId;
  }

  public onCancelUpdate(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): void {
    this.showDeleteActions = false;
    const index = this.displayCatalogedParts.findIndex(displayCatalogedPart => maintenanceProcedureCatalogedPart.catalogedPartId === displayCatalogedPart.catalogedPartId);
    this.displayCatalogedParts[index] = this.catalogedPartsInEdit.get(maintenanceProcedureCatalogedPart.catalogedPartId);
    this.catalogedPartsInEdit.delete(maintenanceProcedureCatalogedPart.catalogedPartId);
    this.onCancelEdit();
  }

  public onEditRow(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart) {
    this.showDeleteActions = true;
    this.catalogedPartsInEdit.set(maintenanceProcedureCatalogedPart.catalogedPartId, this.utilService.deepCopy(maintenanceProcedureCatalogedPart));
    maintenanceProcedureCatalogedPart.catalogedPart['displayText'] = `${maintenanceProcedureCatalogedPart.catalogedPart.manufacturerCatalogNumber} - ${maintenanceProcedureCatalogedPart.catalogedPart.description}`;
    this.onEdit();
  }

  public onRemove(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): void {
    maintenanceProcedureCatalogedPart.isMarkedForDelete = true;
    this.showDeleteActions = true;
    this.onEdit();
  }

  public onCancelRemove(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): void {
    maintenanceProcedureCatalogedPart.isMarkedForDelete = false;
    this.showDeleteActions = false;
    this.onCancelEdit();
  }

  public onConfirmRemove(maintenanceProcedureCatalogedPart: MaintenanceProcedureCatalogedPart): void {
    const procedureCatalogedParts = this.displayCatalogedParts.filter(catalogedPart => !catalogedPart.isMarkedForDelete);
    this.showDeleteActions = false;
    this.displayCatalogedParts = procedureCatalogedParts;
    this.maintenanceProcedureApiService.deleteMaintenanceProcedureCatalogedPart(this.maintenanceProcedure.id, maintenanceProcedureCatalogedPart).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.showDeleteActions = false;
      this.onSuccessRefresh(maintenanceProcedure);
      this.loadMaintenanceProcedureCatalogedParts();
      this.notificationService.successMsg('Cataloged Part removed successfully');
    });
  }
}
