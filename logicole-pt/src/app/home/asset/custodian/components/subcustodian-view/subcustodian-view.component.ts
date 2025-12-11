import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {Custodian} from '../../models/custodian.model';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {CustodianService} from '../../services/custodian.service';
import {CustodianApiService} from '../../services/custodian-api.service';

@Component({
  selector: 'lc-subcustodian-view',
  templateUrl: './subcustodian-view.component.html'
})
export class SubcustodianViewComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isMultiSelectEnabled: boolean;
  public isAllSelected: boolean;
  public isLoadingSubcustodians: boolean = false;
  public subcustodians: Array<Custodian> = [];
  public displaySubcustodians: Array<Custodian> = [];

  @Output() public displaySubcustodianDetailsTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @ViewChild(LcDataWrapperComponent)
  private subcustodianDataWrapperComponent: LcDataWrapperComponent;

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show/Hide Multi-Select',
      placement: 'right',
      ariaLabel: 'Show or Hide Multi-Select'
    }
  };

  private viewSelectedHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  public subcustodianDataWrapperSettings: LcDataWrapperSettings = {
    id: 'subcustodianDataWrapper',
    title: 'Subcustodian Records',
    dataFields: [
      {label: 'Subcustodian Name', name: 'subcustodianName', sortable: true, filterable: true, exportable: true},
      {label: 'Subcustodian Phone', name: 'phoneNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Subcustodian Email', name: 'email', sortable: true, filterable: true, exportable: true}
    ],
    headerButtons: [],
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: {
      columns: [
        {fieldName: 'subcustodianName', header: 'Subcustodian Name'},
        {fieldName: 'phoneNumber', header: 'Subcustodian Phone'},
        {fieldName: 'email', header: 'Subcustodian Email'}
      ],
      generateHeaders: true,
      fileName: 'subcustodians',
      exportAsExcelCsv: false
    },
    showRefresh: true
  };

  constructor(private custodianApiService: CustodianApiService,
              public custodianService: CustodianService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.subscribeToSubcustodianUpdate();
    this.addMultiSelectActionButtons();
    this.loadSubcustodians();
  }

  private addMultiSelectActionButtons(){
    if (this.isMultiSelectEnabled) {
      this.addHeaderButton((this.viewSelectedHeaderButton));
      this.addHeaderButton(this.cancelMultiSelectHeaderButton);
      this.removeHeaderButton(this.multiSelectHeaderButton);
    } else {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.subcustodianDataWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.subcustodianDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'viewSelected') {
      this.onClickViewSelected();
    }
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.unSelectAll();
    this.removeActionHeaderButtons();
  }

  private onClickViewSelected() {
    this.custodianService.selectedSubcustodians = this.subcustodianDataWrapperComponent.workingDataList.filter((subcustodian: Custodian) => subcustodian['selected']);
    if (this.custodianService.selectedSubcustodians.length > 0) {
      this.onViewSubcustodians();
    } else {
      this.notificationService.errorMsg('At least one Subcustodian Record must be selected.');
    }
  }

  public onSelectAllSwitchClick(): void {
    this.subcustodians.forEach((subcustodian: Custodian) => subcustodian['selected'] = this.isAllSelected);
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.subcustodians.forEach((subcustodian: Custodian) => subcustodian['selected'] = false);
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  public subscribeToSubcustodianUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.custodianService.refreshSubcustodianList$,
      this.loadSubcustodians.bind(this));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadSubcustodians(): void {
    this.isLoadingSubcustodians = true;
    if (!this.utilService.isStringNullOrEmpty(this.custodianService.currentCustodianRecord.id)) {
      this.custodianApiService.getSubCustodiansByCustomerId(this.custodianService.currentCustodianRecord.customerRef.id).pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingSubcustodians = false)
      ).subscribe((subcustodians: Custodian[]) => {
        this.subcustodians = subcustodians;
        this.custodianService.selectedSubcustodians = [];

        this.subcustodians.forEach((subcustodian: Custodian) => {
          subcustodian.subcustodianName = subcustodian.lastName + ', ' + subcustodian.firstName;
        });

        if (this.subcustodianDataWrapperComponent && this.subcustodianDataWrapperComponent.populateDataList) {
          this.subcustodianDataWrapperComponent.populateDataList(this.subcustodians);
        }
      });
    }
  }

  public onViewSubcustodian(subcustodian: Custodian): void {
    this.custodianService.selectedSubcustodians = [];
    this.custodianService.currentSubcustodianRecord = this.utilService.deepCopy(subcustodian);
    this.displaySubcustodianDetailsTriggered.emit(true);
  }

  public onViewSubcustodians(): void {
    this.custodianService.currentSubcustodianPosition = 0;
    this.custodianService.currentSubcustodianRecord = this.utilService.deepCopy(this.custodianService.selectedSubcustodians[0]);
    this.displaySubcustodianDetailsTriggered.emit(true);
  }

  public onSelectedSubcustodianChange(selected: boolean, subcustodian: Custodian): void {
    if (selected) {
      this.custodianService.selectedSubcustodians.push(subcustodian);
    }
    if (!selected) {
      this.custodianService.selectedSubcustodians = this.custodianService.selectedSubcustodians.filter(selectedSubcustodian => selectedSubcustodian.id !== subcustodian.id);
      this.isAllSelected = false;
    }
  }
}
