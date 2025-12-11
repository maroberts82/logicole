import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Asset} from '../../../asset-management/models/asset.model';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-subcustodian-assigned-equipment',
  templateUrl: './subcustodian-assigned-equipment.component.html',
  styleUrls: []
})
export class SubcustodianAssignedEquipmentComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assignedEquipment: Asset[] = [];
  public assignableEquipment: Asset[] = [];
  public assignableEquipmentCopy: Asset[] = [];
  public loadingAssignedEquipment: boolean = false;
  public loadingAssignableEquipment: boolean = false;
  public editingAssignedEquipment: boolean = false;
  public canEdit: boolean = false;
  public isAllSelected: boolean = false;

  @ViewChild('assignedEquipmentWrapper') public assignedEquipmentWrapper: LcDataWrapperComponent;
  public assignedEquipmentWrapperSettings: LcDataWrapperSettings = {
    id: 'assignedEquipmentWrapper',
    title: 'Assigned Equipment',
    titleIcon: 'fas fa-boxes',
    dataFields: [
      {label: 'ECN', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Nomenclature', name: 'nomenclatureRef.nomenclatureText', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        { header: 'ECN', fieldName: 'identifier' },
        { header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText' }
      ],
      generateHeaders: true,
      fileName: 'assignedEquipment',
      exportAsExcelCsv: true,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true,
    headerButtons: []
  };

  @ViewChild('assignableEquipmentWrapper') public assignableEquipmentWrapper: LcDataWrapperComponent;
  public assignableEquipmentWrapperSettings: LcDataWrapperSettings = {
    id: 'assignableEquipmentWrapper',
    title: 'Assignable Equipment',
    titleIcon: 'fas fa-boxes',
    dataFields: [
      {label: 'ECN', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Nomenclature', name: 'nomenclatureRef.nomenclatureText', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        { header: 'ECN', fieldName: 'identifier' },
        { header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText' }
      ],
      generateHeaders: true,
      fileName: 'assignableEquipment',
      exportAsExcelCsv: true,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    isInnerObject: true,
    headerButtons: []
  };

  private assignEquipmentButton: LcHeaderButton = {
    text: 'Assign / Unassign Equipment',
    actionId: 'assignEquipment',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Assign / Unassign Equipment to Sub Custodian',
      placement: 'right',
      ariaLabel: 'Assign / Unassign Equipment to Sub Custodian'
    }
  };

  private saveAssignEquipmentButton: LcHeaderButton = {
    text: 'Save',
    actionId: 'saveAssignEquipment',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Save assigned equipment',
      placement: 'right',
      ariaLabel: 'Save assigned equipment'
    }
  };

  private cancelAssignEquipmentEditButton: LcHeaderButton = {
    actionId: 'cancelAssignEquipmentEdit',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  constructor(private utilService: UtilService,
              public custodianService: CustodianService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
    if (!this.utilService.isStringNullOrEmpty(this.custodianService.currentSubcustodianRecord.id)) {
      this.loadAssignedEquipment();
    }
    this.canEdit = this.permissionService.checkElements(this.custodianService.editCustodianElement);
    if (this.canEdit) {
      this.assignedEquipmentWrapperSettings.headerButtons.push(this.assignEquipmentButton);
      this.assignableEquipmentWrapperSettings.headerButtons.push(this.saveAssignEquipmentButton, this.cancelAssignEquipmentEditButton);
    }
    this.subscribeToUpdate();
  }

  public subscribeToUpdate(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.custodianService.refreshAssignedEquipmentList$,
      this.loadAssignedEquipment.bind(this));
  }

  public loadAssignedEquipment(): void {
    this.loadingAssignedEquipment = true;
    this.assignedEquipment = [];
    this.custodianService.getAssignedEquipmentForSubcustodian(this.custodianService.currentSubcustodianRecord.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.loadingAssignedEquipment = false))
      .subscribe(equipment => {
        this.setAssignedEquipment(equipment);
      });
  }

  private setAssignedEquipment(equipment: Asset[]) {
    this.assignedEquipment = equipment.map(record => {
      record.selected = true;
      return record;
    });
    this.assignedEquipmentWrapper.populateDataList(this.assignedEquipment);
  }

  public loadAssignableEquipment(): void {
    this.loadingAssignableEquipment = true;
    this.assignableEquipment = [];
    this.custodianService.getAssignableEquipment()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.loadingAssignableEquipment = false))
      .subscribe(equipment => {
        this.assignableEquipment = equipment;
        this.assignableEquipment = this.assignableEquipment.concat(this.utilService.deepCopy(this.assignedEquipment));
        this.assignableEquipmentCopy = this.assignableEquipment;
        this.assignableEquipmentWrapper.populateDataList(this.assignableEquipment);
      });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public dataDisplayUpdated(data: Asset[]): void {
    if (this.editingAssignedEquipment) {
      this.assignableEquipment = data.length ? data : [];
    } else {
      this.assignedEquipment = data.length ? data : [];
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'assignEquipment') {
      this.editAssignEquipment();
    } else if (actionId === 'saveAssignEquipment') {
      this.saveAssignedEquipment();
    } else if (actionId === 'cancelAssignEquipmentEdit') {
      this.cancelAssignEquipmentEdit();
    }
  }

  public editAssignEquipment(): void {
    this.editingAssignedEquipment = true;
    this.custodianService.editingAnyComponent = true;
    this.isAllSelected = false;
    this.loadAssignableEquipment();
  }

  public cancelAssignEquipmentEdit(): void {
    this.editingAssignedEquipment = false;
    this.custodianService.editingAnyComponent = false;
  }

  public saveAssignedEquipment(): void {
    const equipmentIds: string[] = this.assignableEquipmentCopy.filter(equipment => equipment.selected).map(equipment => {
      return equipment.id;
    });
    this.custodianService.saveAssignedEquipmentForSubcustodian(equipmentIds, this.custodianService.currentSubcustodianRecord.id)
      .pipe(takeUntil(this.destroy$),
        finalize(() => {
          this.custodianService.editingAnyComponent = false;
          this.editingAssignedEquipment = false;
        }))
      .subscribe(equipment => {
        this.setAssignedEquipment(equipment);
        this.notificationService.successMsg('Assigned Equipment saved');
      });
  }

  public selectAll(): void {
    this.assignableEquipment.forEach(equipment => equipment.selected = this.isAllSelected);
  }

  public trackAssetRecords(index: number, assetRecord: Asset) {
    return assetRecord.id;
  }

}
