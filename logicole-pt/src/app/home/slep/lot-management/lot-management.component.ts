import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {SlepApiService} from '../services/slep-api.service';
import {LotManagementApiService} from './services/lot-management-api.service';
import {LotManagementStateService} from './services/lot-management-state.service';
import {SlepLot} from '../models/slep-lot';
import {PermissionService} from '../../../services/permission.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../services/util.service';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';
import {RequirementSummary} from '../../real-property/requirements/models/requirement-summary.model';

@Component({
  selector: 'app-lot-management',
  templateUrl: './lot-management.component.html'
})
export class LotManagementComponent implements OnInit {

  public isSlepAccessGranted: boolean;
  public hasEditPermission: boolean;
  public hasApprovalPermission: boolean;
  public canShowAdvanced: boolean;
  public canShowBulkUpdate: boolean;
  public isLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public showOnlyPendingLots: boolean = false;
  public showOldLots: boolean = false;
  public isAllSelected: boolean = false;

  private maxLotsCanEdit: number = 100;

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private bulkUpdateHeaderButton: LcHeaderButton = {
    text: 'Bulk Update',
    actionId: 'bulkUpdate',
    icon: 'fas fa-edit'
  };

  private addLotButton: LcHeaderButton = {
    actionId: 'goToAddLot',
    text: 'Add New Lot',
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Click to add a new Lot',
      placement: 'right',
      ariaLabel: 'Add a new lot for approval.'
    }
  };

  @ViewChild('lotManagementDataWrapperComponent')
  public lotManagementDataWrapperComponent: LcDataWrapperComponent;
  public lotManagementDataWrapperSettings: LcDataWrapperSettings = {
    id: 'lotManagementDataWrapper',
    title: 'Lot Management',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDateFormatted', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'expDateFormatted', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'recentProjectId', label: 'Most Recent Project ID', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    },
     sortSettings: {
      sortFields: [
        {name: 'selected', label: 'Selected'},
        {name: 'lotNum', label: 'Lot Number'},
        {name: 'status', label: 'Lot Status'},
        {name: 'nsn', label: 'NSN'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'ndc', label: 'NDC'},
        {name: 'origExpDateFormatted', label: 'Original Expiration Date'},
        {name: 'expDateFormatted', label: 'Current Expiration Date'},
        {name: 'recentProjectId', label: 'Most Recent Project ID'}
      ], defaultSortField: 'lotNum',
    },
    exportSettings: {
      columns: [
        {
          header: 'Selected',
          fieldName: 'selected'
        },
        {
          header: 'Lot Status',
          fieldName: 'status'
        },
        {
          header: 'NSN',
          fieldName: 'nsn'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'Lot Number',
          fieldName: 'lotNum'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'NDC',
          fieldName: 'ndc'
        },
        {
          header: 'Original Expiration Date',
          fieldName: 'origExpDateFormatted'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDateFormatted'
        },
        {
          header: 'Most Recent Project ID',
          fieldName: 'recentProjectId'
        }
      ],
      fileName: 'slepLotManagement'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public lotManagementStateService: LotManagementStateService,
              private utilService: UtilService,
              private dmlesDatePipe: DmlesDatePipe,
              private slepApiService: SlepApiService,
              private permissionService: PermissionService,
              private lotManagementApiService: LotManagementApiService,
              private loggerService: LoggerService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService) {}

  private static getAgeThreshold(): string {
    const today = new Date();
    today.setFullYear(today.getFullYear() - 10);
    const mm = today.getMonth() + 1; // getMonth() is zero-based
    const dd = today.getDate();

    return [
      (mm > 9 ? '' : '0') + mm,
      (dd > 9 ? '' : '0') + dd,
      today.getFullYear()
    ].join('/');
  }

  public ngOnInit(): void {

    this.slepApiService.getUser().subscribe(user => {

      this.isSlepAccessGranted = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_GRANTED) || user['slepUserProfile'] != null;

      if (this.isSlepAccessGranted) {
        this.setPermissions();

        this.lotManagementDataWrapperSettings.headerButtons.push(this.addLotButton);

        if (this.canShowBulkUpdate) {
          this.canShowAdvanced = true;
          this.lotManagementDataWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
        }

        this.loadSlepLots();
        this.createLotStatusArray(this.slepApiService.lotStatusList);
      }
    });
  }

  public loadSlepLots(): void {

    this.isLoading = true;

    this.lotManagementStateService.allSlepLots = [];
    this.lotManagementStateService.displayedSlepLots = [];
    this.lotManagementStateService.selectedSlepLots = [];

    let lotStatuses: Array<string> = null;
    let lotStatusesMethod: string = 'in';
    let origExpDate: Array<string> = null;
    let origExpDateMethod: string = 'in';

    if (!this.showOldLots) {
      lotStatuses = this.slepApiService.oldStatuses;
      lotStatusesMethod = 'nin';
      origExpDate = [LotManagementComponent.getAgeThreshold()];
      origExpDateMethod = 'gt';
    }

    if (this.showOnlyPendingLots) {
      lotStatuses = this.slepApiService.pendingStatuses;
      lotStatusesMethod = 'in';
    }

    this.lotManagementApiService.getLotNumberList(true, lotStatuses, lotStatusesMethod, origExpDate, origExpDateMethod)
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => { this.processSlepLotsResponse(response); }
    );
  }

  public allDataUpdatedlSlepLot(data: any): void {
    this.lotManagementStateService.allSlepLots = data.length ? data : [];
  }

  public dataDisplayUpdatedSlepLot(data: any): void {
    this.lotManagementStateService.displayedSlepLots = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'bulkUpdate':
        this.goToBulkUpdateViewSelectFields();
        break;
      case 'goToAddLot':
        this.goToAddLot();
        break;
      default:
        this.loggerService.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.lotManagementStateService.allSlepLots.length; i++) {
      this.lotManagementStateService.allSlepLots[i].selected = selected;
    }

    this.lotManagementDataWrapperComponent.populateDataList(this.lotManagementStateService.allSlepLots);
  }

  public goToBulkUpdateViewSelectFields() {
    this.setSelectedSlepLots();
    if (this.lotManagementStateService.selectedSlepLots.length === 0) {
      this.notificationService.errorMsg('At least one lot must be selected to do a bulk update.');
      return;
    } else if (this.lotManagementStateService.selectedSlepLots.length > this.maxLotsCanEdit) {
      this.notificationService.errorMsg('Only ' + this.maxLotsCanEdit + ' lots can be bulk updated at a time.');
      return;
    } else {
      this.stateNavigationService.navigateTo(RouteConstants.SLEP_BULK_UPDATE_LOT);
    }
  }

  public goToAddLot(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_ADD_LOT);
  }

  public goToApproveDisapproveLot(slepLot: SlepLot): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_APPROVE_DISAPPROVE_LOT, {'slepLot': slepLot});
  }

  public goToEditLot(slepLot: SlepLot): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_EDIT_LOT, {'slepLot': slepLot});
  }

  public goToViewLot(slepLot: SlepLot): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_VIEW_LOT, {'slepLot': slepLot});
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public needsApproval(slepLot: SlepLot): boolean {
    if (this.hasApprovalPermission) {
      if (this.slepApiService.pendingStatuses.indexOf(slepLot.status) > -1) {
        return true;
      }
    }
    return false;
  }

  private setPermissions() {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_LOT_MANAGE);
    this.canShowBulkUpdate = this.permissionService.checkElements(ElementConstants.SLEP_MASS_UPDATE_LOTS);
    this.hasApprovalPermission = this.permissionService.checkElements(ElementConstants.SLEP_PROJECT_MANAGE) ||
      this.permissionService.checkElements(ElementConstants.SLEP_LOT_MANAGE) ||
      this.permissionService.checkElements(ElementConstants.SLEP_INVENTORY_MANAGE) ||
      this.permissionService.checkElements(ElementConstants.SLEP_NSN_MANAGE) ||
      this.permissionService.checkElements(ElementConstants.SLEP_SITE_MANAGE);
  }

  private processSlepLotsResponse(response) {
    const slepLots = response;
    for (let i = 0; i < slepLots.length; i++) {
      if (!this.utilService.isNullOrEmpty(slepLots[i].origExpDate)) {
        slepLots[i].origExpDateFormatted = this.dmlesDatePipe.transform(slepLots[i].origExpDate);
      }
      if (!this.utilService.isNullOrEmpty(slepLots[i].expDate)) {
        slepLots[i].expDateFormatted = this.dmlesDatePipe.transform(slepLots[i].expDate);
      }
      this.lotManagementStateService.allSlepLots[i] = new SlepLot(slepLots[i]);
    }
    if (this.lotManagementDataWrapperComponent) {
      this.lotManagementDataWrapperComponent.populateDataList(this.lotManagementStateService.allSlepLots);
    }
  }

  private createLotStatusArray(lotStatusList: Array<any>) {
    const lotStatusArr: Array<string> = [];

    for (let i = 0; i < lotStatusList.length; i++) {
      const lotStatus = lotStatusList[i];
      if (lotStatus.statusDescription === 'ELIGIBLE FOR TESTING'
        || lotStatus.statusDescription === 'FAILED TESTING - RETURN FOR CREDIT OR DESTROY'
        || lotStatus.statusDescription === 'FDA DOES NOT TEST'
        || lotStatus.statusDescription === 'NOT ENOUGH INV (LESS THAN $10K) TO TEST. BUDGET TO REPLACE'
        || lotStatus.statusDescription === 'READY FOR TEST - SAMPLE ASSIGNED TO DODAAC'
        || lotStatus.statusDescription === 'READY FOR TEST - SAMPLE RECEIVED'
        || lotStatus.statusDescription === 'READY FOR TEST - SAMPLE REQUESTED'
        || lotStatus.statusDescription === 'READY FOR TEST - SAMPLE SENT TO FDA'
        || lotStatus.statusDescription === 'RECALLED BY FDA - RETURN/DISPOSE OF ACCORDING TO LOCAL POLICY'
        || lotStatus.statusDescription === 'TESTED - EXTENDED'
        || lotStatus.statusDescription === 'TESTED - EXTENDED - FINAL. BUDGET TO REPLACE'
        || lotStatus.statusDescription === 'TESTED - NOT EXTENDED'
        || lotStatus.statusDescription === 'TESTING'
        || lotStatus.statusDescription === 'TOO OLD TO TEST'
        || lotStatus.statusDescription === 'TPS REPORTING ONLY - FDA DOES NOT TEST') {
        lotStatusArr.push(lotStatus.statusDescription);
      }
    }

    this.lotManagementStateService.lotStatusList = lotStatusArr;
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.addHeaderButton(this.bulkUpdateHeaderButton);
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.bulkUpdateHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.lotManagementDataWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.lotManagementDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private setSelectedSlepLots() {
    this.lotManagementStateService.selectedSlepLots = [];
    for (let i: number = 0; i < this.lotManagementStateService.allSlepLots.length; i++) {
      const slepLot: SlepLot = this.lotManagementStateService.allSlepLots[i];
      if (slepLot.selected) {
        this.lotManagementStateService.selectedSlepLots.push(slepLot);
      }
    }
  }
}
