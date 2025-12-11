import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {AssetService} from '../../../asset-management/services/asset.service';
import {Asset} from '../../../asset-management/models/asset.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcMessageBoxComponent} from '@lc-common-components';
import {AssetGroup} from '../../../asset-management/models/asset-group.model';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Facility} from '../../../../real-property/models/facility.model';
import {FacilityRef} from '../../../../real-property/models/facility-ref.model';
import {NomenclatureRef} from '../../../classification/nomenclature/models/nomenclature-ref.model';
import {AssetGroupSearchResults} from '../../../asset-management/models/asset-group-search-results.model';
import {AssetGroupService} from '../../services/asset-group.service';
import {NgForm} from '@angular/forms';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NomenclatureDetail} from '../../../classification/nomenclature/models/nomenclature-detail.model';
import {SiteRef} from '../../../../real-property/models/site-ref.model';
import {Installation} from '../../../../real-property/models/installation.model';
import {AssetApiService} from '../../../asset-management/services/asset-api.service';
import {TextValue} from '../../../../../models/text-value.model';
import {SiteInstallation} from '../../../../real-property/models/site-installation.model';
import {FacilitySummary} from '../../../../real-property/models/facility-summary.model';
import {PermissionService} from '../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Transition} from '@uirouter/core';
import {AssetGroupRef} from '../../../asset-management/models/asset-group-ref.model';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {AssetLocationInformation} from '../../../asset-management/models/asset-location-information.model';

@Component({
  selector: 'lc-asset-groups-details',
  templateUrl: './asset-groups-details.component.html'
})

export class AssetGroupsDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private assetGroupCopy: AssetGroup = new AssetGroup();

  public editGroupElement: string = ElementConstants.ASSET_GROUPS_EDIT;
  public riskFactorOptions: Array<string> = [];
  public currentPage: number = 1;

  public assetRecordsAll: Array<Asset> = [];
  public assetRecordsDisplayed: Array<Asset> = [];
  public assetRecordsAllNoGroup: Array<Asset> = [];
  public assetRecordsDisplayedNoGroup: Array<Asset> = [];
  public facilities: Facility[];
  public facilityOptions: TextValue[];
  public installations: Installation[];
  public installationOptions: TextValue[];
  public siteRefOptions: Array<SiteRef> = [];

  public canUpdateGroups: boolean;
  public isAllSelected: boolean = false;
  public isAssetAdding: boolean = false;
  public isEditingAssetGroup: boolean = false;
  public isFacilityDisabled: boolean = true;
  public isLoadingRiskFactors: boolean = false;
  public isMultiSelectEnabled: boolean = false;
  public isMultiSelectNoGroupEnabled: boolean = false;
  public isSiteDisabled: boolean = true;
  public loadingAssetRecords: boolean = false;
  public loadingFacilities: boolean = false;
  public loadingInstallations: boolean = false;
  public loadingSites: boolean = false;

  private addAssetsHeaderButton: LcHeaderButton = {
    text: 'Add Equipment',
    actionId: 'addAssets',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add Equipment to the Group',
      placement: 'right',
      ariaLabel: 'Add Equipment to the Group'
    }
  };

  private addSelectedAssetsHeaderButton: LcHeaderButton = {
    text: 'Add Selected Equipment',
    actionId: 'addSelectedAssetsNoGroup',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add selected Equipment to the Group',
      placement: 'right',
      ariaLabel: 'Add selected Equipment to the Group'
    }
  };

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private cancelMultiSelectHeaderNoGroupButton: LcHeaderButton = {
    actionId: 'cancelMultiSelectNoGroup',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private multiSelectHeaderNoGroupButton: LcHeaderButton = {
    actionId: 'multiSelectNoGroup',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private removeAssetsHeaderButton: LcHeaderButton = {
    text: 'Remove Equipment',
    actionId: 'removeAssets',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Remove selected Equipment from the Group',
      placement: 'right',
      ariaLabel: 'Remove selected Equipment from the Group'
    }
  };

  private removeSelectedAssetsHeaderButton: LcHeaderButton = {
    text: 'Remove Selected Equipment',
    actionId: 'removeSelectedAssets',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Remove selected Equipment from the Group',
      placement: 'right',
      ariaLabel: 'Remove selected Equipment from the Group'
    }
  };

  @ViewChild('assetRecordsWrapper')
  public assetRecordsWrapperComponent: LcDataWrapperComponent;
  public assetRecordsWrapperSettings: LcDataWrapperSettings = {
    id: 'assetRecordsWrapper',
    title: 'Equipment Records',
    titleIcon: 'fas fa-box',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    headerButtons: [],
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {
        name: 'additionalInformation.riskFactor',
        label: 'Risk Factor',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {
        name: 'nomenclatureRef.nomenclatureText',
        label: 'Nomenclature',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'managedByNodeRef.name', label: 'Organization', sortable: true, filterable: true, exportable: true},
      {
        name: 'locationInformation.facilityRef.name',
        label: 'Facility Name',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'roomNameFormatted', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {
        name: 'locationInformation.otherLocation',
        label: 'Other Location',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'isActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Risk Factor', fieldName: 'additionalInformation.riskFactor'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Organization', fieldName: 'managedByNodeRef.name'},
        {header: 'Facility Name', fieldName: 'locationInformation.facilityRef.name'},
        {header: 'Room Name', fieldName: 'roomNameFormatted'},
        {header: 'Other Location', fieldName: 'locationInformation.otherLocation'},
        {header: 'Record Status', fieldName: 'isActiveFormatted'},
      ],
      fileName: 'EquipmentRecords',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('assetRecordsNoGroupWrapper')
  public assetRecordsNoGroupWrapperComponent: LcDataWrapperComponent;
  public assetRecordsNoGroupWrapperSettings: LcDataWrapperSettings = {
    id: 'assetRecordsNoGroupWrapper',
    title: 'Equipment Records with no Group',
    titleIcon: 'fas fa-box',
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    headerButtons: [],
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {
        name: 'additionalInformation.riskFactor',
        label: 'Risk Factor',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {
        name: 'nomenclatureRef.nomenclatureText',
        label: 'Nomenclature',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'managedByNodeRef.name', label: 'Organization', sortable: true, filterable: true, exportable: true},
      {
        name: 'locationInformation.facilityRef.name',
        label: 'Facility Name',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'roomNameFormatted', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {
        name: 'locationInformation.otherLocation',
        label: 'Other Location',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {name: 'isActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      defaultSortField: 'identifier',
      sortDirection: '+'
    },
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Risk Factor', fieldName: 'additionalInformation.riskFactor'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Organization', fieldName: 'managedByNodeRef.name'},
        {header: 'Facility Name', fieldName: 'locationInformation.facilityRef.name'},
        {header: 'Room Name', fieldName: 'roomNameFormatted'},
        {header: 'Other Location', fieldName: 'locationInformation.otherLocation'},
        {header: 'Record Status', fieldName: 'isActiveFormatted'},
      ],
      fileName: 'assetRecords',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('editAssetGroupForm') public editAssetGroupForm: NgForm;

  public deleteEquipmentGroupMessageBoxText: string = '';
  @ViewChild('deleteEquipmentGroupMessageBox')
  public deleteEquipmentGroupMessageBox: LcMessageBoxComponent;
  public deleteEquipmentGroupMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private transition: Transition,
              private utilService: UtilService,
              public assetApiService: AssetApiService,
              public assetGroupService: AssetGroupService,
              public assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) {
    this.assetGroupService.isEditingAnyComponent = false;
  }

  public ngOnInit() {
    if (this.transition.params()) {
      const assetGroupId = this.transition.params().id;
      if (assetGroupId) {
        this.loadAssetGroupDetails(assetGroupId);
      } else {
        this.onInitProcessing();
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public assetRecordDisplayDataUpdated(records: Array<Asset>): void {
    this.assetRecordsDisplayed = records.length ? records : [];
  }

  public assetRecordAllDataUpdated(records: Array<Asset>): void {
    this.assetRecordsAll = records.length ? records : [];
  }

  public assetRecordNoGroupDisplayDataUpdated(records: Array<Asset>): void {
    this.assetRecordsDisplayedNoGroup = records.length ? records : [];
  }

  public assetRecordNoGroupAllDataUpdated(records: Array<Asset>): void {
    this.assetRecordsAllNoGroup = records.length ? records : [];
  }

  public getAllActiveInstallations(): Observable<Array<Installation>> {
    return this.assetApiService.getAllActiveInstallations();
  }

  public getActiveFacilitiesBySiteUid(siteId: string): Observable<Array<FacilitySummary>> {
    return this.assetApiService.getActiveFacilitiesBySiteUid(siteId);
  }

  public getSiteRefsForInstallation(installationId: string): Observable<Array<SiteRef>> {
    return this.assetApiService.getSiteRefsForInstallation(installationId);
  }

  public isPaginationVisible(): boolean {
    return ((this.assetManagementBulkUpdateService.selectedEquipmentGroups && this.assetManagementBulkUpdateService.selectedEquipmentGroups.length > 1) &&
      !this.assetGroupService.isEditingAnyComponent);
  }

  public loadAllActiveInstallations(): void {
    this.loadingInstallations = true;
    this.getAllActiveInstallations().subscribe(installations => {
      if (installations) {
        this.installations = this.utilService.sortByName(installations, 'name');
        this.installationOptions = this.installations.map(installation => {
          return {
            text: installation.code + ' - ' + installation.name,
            value: installation.id
          };
        });
      }
      this.loadingInstallations = false;
    });
  }

  public loadAssetRecords() {
    this.loadingAssetRecords = true;

    this.assetService.getAssetsByAssetGroupId(this.assetGroupService.selectedAssetGroup.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingAssetRecords = false)
      )
      .subscribe(assets => {
        this.assetRecordsAll = assets;

        for (const asset of this.assetRecordsAll) {
          asset['isActiveFormatted'] = asset.isActive ? 'Active' : 'Inactive';
          asset['roomNameFormatted'] = this.getRoomName(asset.locationInformation);
        }

        if (this.assetRecordsWrapperComponent) {
          this.assetRecordsWrapperComponent.populateDataList(this.assetRecordsAll);
        }
      });
  }

  public loadAssetRecordsWithNoGroup() {
    this.loadingAssetRecords = true;

    this.assetService.getRpeAssetsWithNoAssetGroup(this.assetGroupService.selectedAssetGroup.nomenclatureRef.id,
      this.assetGroupService.selectedAssetGroup.facilityRef.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loadingAssetRecords = false)
      )
      .subscribe(assets => {
        this.assetRecordsAllNoGroup = assets;

        for (const asset of this.assetRecordsAllNoGroup) {
          asset['isActiveFormatted'] = asset.isActive ? 'Active' : 'Inactive';
          asset['roomNameFormatted'] = this.getRoomName(asset.locationInformation);
        }

        if (this.assetRecordsNoGroupWrapperComponent) {
          this.assetRecordsNoGroupWrapperComponent.populateDataList(this.assetRecordsAllNoGroup);
        }
      });
  }

  public loadFacilitiesForSiteUid(rpsuid: string) {
    this.loadingFacilities = true;
    this.getActiveFacilitiesBySiteUid(rpsuid).subscribe((facilities: FacilitySummary[]) => {
      if (facilities) {
        this.facilities = this.utilService.sortByName(facilities, 'facilityNumber');
        this.facilityOptions = this.facilities.map(facility => {
          return {
            text: facility.facilityNumber + ' - ' + facility.name,
            value: facility.id
          };
        });
      }
      this.loadingFacilities = false;
    });
  }

  public loadRiskFactors() {
    this.riskFactorOptions = [];
    this.isLoadingRiskFactors = true;
    this.assetService.getRiskFactors()
      .pipe(
        takeUntil(this.destroy$),
        tap(_ => this.isLoadingRiskFactors = false)
      ).subscribe(risks => {
      this.riskFactorOptions = risks.sort();
    });
  }

  public loadSiteRefsForInstallation(installationId: string): void {
    this.loadingSites = true;
    this.getSiteRefsForInstallation(installationId).pipe(takeUntil(this.destroy$)).subscribe(sites => {
      if (sites) {
        if (sites.length > 1) {
          this.siteRefOptions = sites.sort((name1, name2) => {
            const sortOutcome = name1.name.localeCompare(name2.name);

            // Combine uid + name, used for lc-dropdown name
            name1['uidName'] = `${name1.rpsuid} - ${name1.name}`;
            name2['uidName'] = `${name2.rpsuid} - ${name2.name}`;
            return sortOutcome;
          });
        } else {
          sites[0]['uidName'] = `${sites[0].rpsuid} - ${sites[0].name}`;
          this.siteRefOptions = [sites[0]];
        }
      }
      this.loadingSites = false;
    });
  }

  public onCancelEdit(): void {
    this.assetGroupService.isEditingAnyComponent = false;
    this.assetGroupService.selectedAssetGroup = this.utilService.deepCopy(this.assetGroupCopy);
    this.isEditingAssetGroup = false;
    this.isSiteDisabled = false;
    this.isFacilityDisabled = false;

    this.addHeaderButton(this.addAssetsHeaderButton);
    this.addHeaderButton(this.removeAssetsHeaderButton);
  }

  public onClickEquipment(selectedEquipment: Asset) {
    if (selectedEquipment != null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS, {'id': selectedEquipment.id}, true);
    }
  }

  public onEditAssetGroup(): void {
    this.loadRiskFactors();
    this.assetGroupCopy = this.utilService.deepCopy(this.assetGroupService.selectedAssetGroup);
    this.assetGroupService.isEditingAnyComponent = true;
    this.isEditingAssetGroup = true;
    this.isSiteDisabled = false;
    this.isFacilityDisabled = false;
    this.removeHeaderButton(this.addAssetsHeaderButton);
    this.removeHeaderButton(this.removeAssetsHeaderButton);
  }

  public onFacilityRefChange(facilityData: TextValue): void {
    if (facilityData) {
      this.assetGroupService.selectedAssetGroup.facilityRef = this.findFacilityRef(facilityData.value);

      if (this.assetGroupService.selectedAssetGroup.facilityRef.id && this.assetGroupService.selectedAssetGroup.nomenclatureRef.id) {
        this.loadAssetRecordsWithNoGroup();
      }
    } else {
      this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
    }
  }

  public onGoBack(): void {
    this.assetGroupService.assetGroupNew = false;
    this.navigationService.back();
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'addAssets') {
      this.onAddAssetsToGroup();
    } else if (actionId === 'removeAssets') {
      this.onRemoveAssetsFromAssetGroup();
    } else if (actionId === 'removeSelectedAssets') {
      this.onRemoveSelectedAssetsFromAssetGroup();
    }
  }

  public onHeaderButtonNoGroupClick(actionId: string): void {
    if (actionId === 'multiSelectNoGroup') {
      this.onMultiSelectNoGroup();
    } else if (actionId === 'cancelMultiSelectNoGroup') {
      this.onCancelMultiSelectNoGroup();
    } else if (actionId === 'addSelectedAssetsNoGroup') {
      this.onAddSelectedAssetsToGroup();
    }
  }

  public onInstallationRefChange(installationData: TextValue) {
    if (installationData) {
      this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
      this.assetGroupService.selectedAssetGroup.installationSiteRef = new SiteRef();
      this.assetGroupService.selectedAssetGroup.installationRef = this.findInstallationRef(installationData.value);
      this.loadSiteRefsForInstallation(installationData.value);
      this.isSiteDisabled = false;
      this.isFacilityDisabled = false;
    } else {
      this.assetGroupService.selectedAssetGroup.installationRef = new Installation();
      this.assetGroupService.selectedAssetGroup.installationSiteRef = new SiteRef();
      this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
      this.isSiteDisabled = true;
      this.isFacilityDisabled = true;
    }
  }

  public onNomenclatureRefChange(nomenclatureData: TextValue): void {
    if (nomenclatureData) {
      this.assetGroupService.selectedAssetGroup.nomenclatureRef = this.findNomenclatureRef(nomenclatureData.value);

      if (this.assetGroupService.selectedAssetGroup.facilityRef.id && this.assetGroupService.selectedAssetGroup.nomenclatureRef.id) {
        this.loadAssetRecordsWithNoGroup();
      }
    }
  }

  public onPageChanged(index: number): void {
    this.assetGroupService.currentGroupChanged(index);

    const selectedGroup = this.assetManagementBulkUpdateService.selectedEquipmentGroups[index];
    this.assetGroupService.getAssetGroupById(selectedGroup.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(group => {
        this.assetGroupService.selectedAssetGroup = group;
        this.onCancelMultiSelect();
        this.onCancelMultiSelectNoGroup();
        this.removeAllHeaderButtons();
        this.onInitProcessing();
      });
  }

  public onRemoveEquipmentGroup(value?: string): void {
    const assetIdList: Array<string> = this.getSelectedAssetIds();
    if (value.toLowerCase() === 'yes') {
      this.deleteEquipmentGroupMessageBox.hideDialog();

      this.assetGroupService.getAssetScheduleCountByGroupId(this.assetGroupService.selectedAssetGroup.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(scheduleCount => {

          if (scheduleCount > 0) {
            this.notificationService.errorMsg('This Group has at least one Schedule.  Groups with Schedules may not be deleted.');
          } else {
            this.assetGroupService.removeAssetsFromAssetGroup(assetIdList, this.assetGroupService.selectedAssetGroup.id)
              .pipe(takeUntil(this.destroy$))
              .subscribe(assetRecord => {
                this.isAssetAdding = false;
                this.assetGroupService.isEditingAnyComponent = false;
                this.assetGroupService.selectedAssetGroup = assetRecord;
                this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
                this.notificationService.successMsg('Equipment removed from group');

                this.assetGroupService.removeEquipmentGroup(this.assetGroupService.selectedAssetGroup.id)
                  .pipe(takeUntil(this.destroy$))
                  .subscribe(() => {
                    this.isAssetAdding = false;
                    this.assetGroupService.isEditingAnyComponent = false;
                    this.assetGroupService.selectedAssetGroup = null;
                    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
                    this.notificationService.successMsg('Group removed.');

                    if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.selectedEquipmentGroups)) {
                      this.navigationService.navigateToState(RouteConstants.EQUIPMENT_GROUPS);
                    } else {
                      this.assetManagementBulkUpdateService.selectedEquipmentGroups.splice(this.currentPage - 1, 1);
                      if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.selectedEquipmentGroups)) {
                        this.navigationService.navigateToState(RouteConstants.EQUIPMENT_GROUPS);
                      } else {
                        if (this.assetManagementBulkUpdateService.selectedEquipmentGroups.length < this.currentPage) {
                          this.currentPage--;
                        } else {
                          this.onPageChanged(this.currentPage - 1);
                        }

                        if (this.assetManagementBulkUpdateService.selectedEquipmentGroups.length === 1) {
                          this.onPageChanged(0);
                        }
                      }
                    }
                  });
              });
          }
        });
    } else {
      this.deleteEquipmentGroupMessageBox.hideDialog();
    }

  }

  public onSaveAssetGroup(): void {
    const assetIdList: Array<string> = this.getSelectedAssetIdsNoGroup();

    if (this.editAssetGroupForm && this.editAssetGroupForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editAssetGroupForm));
    } else if (this.assetGroupService.assetGroupNew && assetIdList.length < 2) {
      this.notificationService.infoMsg('Please select two or more Equipment records');
    } else {
      if (this.assetGroupService.assetGroupNew) {
        if (this.assetGroupService.selectedAssetGroup.qaInspectionMethod === '') {
          delete this.assetGroupService.selectedAssetGroup.qaInspectionMethod;
        }

        if (this.assetGroupService.selectedAssetGroup.qcInspectionMethod === '') {
          delete this.assetGroupService.selectedAssetGroup.qcInspectionMethod;
        }
      }

      this.assetGroupService.saveAssetGroup(this.assetGroupService.selectedAssetGroup)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetGroup => {
          this.assetGroupService.selectedAssetGroup = assetGroup;
          const assetGroupSummary: AssetGroupSearchResults = this.assetGroupService.assetGroupSearchResults.find(x => x.id === assetGroup.id);

          if (this.assetGroupService.assetGroupNew) {
            this.assetGroupService.addAssetsToAssetGroup(this.assetGroupService.selectedAssetGroup.id, assetIdList)
              .pipe(takeUntil(this.destroy$))
              .subscribe(_ => {
                this.loadAssetRecords();
              });

            this.isMultiSelectNoGroupEnabled = !this.isMultiSelectNoGroupEnabled;
          }

          if (assetGroupSummary) {
            assetGroupSummary.assetGroupName = this.assetGroupService.selectedAssetGroup.assetGroupName;
            assetGroupSummary.facilityRef = this.assetGroupService.selectedAssetGroup.facilityRef;
            assetGroupSummary.installationRef = this.assetGroupService.selectedAssetGroup.installationRef;
            assetGroupSummary.installationSiteRef = this.assetGroupService.selectedAssetGroup.installationSiteRef;
            assetGroupSummary.nomenclatureRef = this.assetGroupService.selectedAssetGroup.nomenclatureRef;
            assetGroupSummary.riskFactor = this.assetGroupService.selectedAssetGroup.riskFactor;
          }

          this.isEditingAssetGroup = false;
          this.assetGroupService.isEditingAnyComponent = false;
          if (this.assetGroupService.assetGroupNew) {
            this.notificationService.successMsg('New Equipment Group saved');
          } else {
            this.notificationService.successMsg('Equipment Group information saved');
          }

          this.assetGroupService.assetGroupNew = false;
          this.addHeaderButton(this.addAssetsHeaderButton);
          this.addHeaderButton(this.removeAssetsHeaderButton);
        });
    }
  }

  public onSelectAllNoGroupSwitchClick(): void {
    this.assetRecordsAllNoGroup.forEach(asset => asset['selected'] = this.isAllSelected);
  }

  public onSelectAllSwitchClick(): void {
    this.assetRecordsAll.forEach(asset => asset['selected'] = this.isAllSelected);
  }

  public onSiteRefChange(siteData: SiteRef) {
    if (siteData) {
      this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
      this.loadFacilitiesForSiteUid(siteData.rpsuid);
      this.isFacilityDisabled = false;
    } else {
      this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
      this.isFacilityDisabled = true;
    }
  }

  public trackAssetRecords(index: number, assetRecord: Asset) {
    return assetRecord.id;
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateGroups) {
      this.assetRecordsWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  private addHeaderButtonNoGroup(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateGroups) {
      this.assetRecordsNoGroupWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  private findFacilityRef(id: string): FacilityRef {
    const facilityRef: FacilityRef = new FacilityRef();
    if (id) {
      const facility: Facility = this.assetService.facilities.find(x => x.id === id);
      facilityRef.id = facility.id;
      facilityRef.facilityNumber = facility.facilityNumber;
      facilityRef.name = facility.name;
    }
    return facilityRef;
  }

  private findInstallationRef(installationId: string): SiteInstallation {
    const installationRef: SiteInstallation = new SiteInstallation();
    if (installationId) {
      const installation = this.installations.find(x => x.id === installationId);
      installationRef.id = installation.id;
      installationRef.name = installation.name;
      installationRef.code = installation.code;
    }
    return installationRef;
  }

  private findNomenclatureRef(id: string): NomenclatureRef {
    const nomenclatureRef: NomenclatureRef = new NomenclatureRef();

    if (id) {
      const nomenclature: NomenclatureDetail = this.assetService.nomenclature.find(x => x.id === id);
      nomenclatureRef.id = id;
      nomenclatureRef.nomenclatureCode = nomenclature.nomenclatureCode;
      nomenclatureRef.nomenclatureText = nomenclature.nomenclatureText;
    }
    return nomenclatureRef;
  }

  private getSelectedAssetIds(): string[] {
    return this.assetRecordsAll.filter(asset => asset['selected']).map(asset => asset.id);
  }

  private getSelectedAssetIdsNoGroup(): string[] {
    return this.assetRecordsAllNoGroup.filter(asset => asset['selected']).map(asset => asset.id);
  }

  private initializeAssetGroup(): void {
    if (this.assetGroupService.selectedAssetGroup) {
      if (!this.assetGroupService.selectedAssetGroup.facilityRef) {
        this.assetGroupService.selectedAssetGroup.facilityRef = new FacilityRef();
      }
      if (!this.assetGroupService.selectedAssetGroup.installationSiteRef) {
        this.assetGroupService.selectedAssetGroup.installationSiteRef = new SiteRef();
      }
      if (!this.assetGroupService.selectedAssetGroup.nomenclatureRef) {
        this.assetGroupService.selectedAssetGroup.nomenclatureRef = new NomenclatureRef();
      }
    } else {
      this.assetGroupService.selectedAssetGroup = new AssetGroup();
    }
  }

  private loadAssetGroupDetails(assetGroupId: string): void {
    this.assetGroupService.getAssetGroupById(assetGroupId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(assetGroup => {
        this.assetGroupService.selectedAssetGroup = assetGroup;
        this.onInitProcessing();
      });
  }

  private onAddAssetsToGroup() {
    this.isMultiSelectNoGroupEnabled = true;
    this.isAllSelected = false;
    this.isAssetAdding = true;
    this.loadAssetRecordsWithNoGroup();
    this.removeHeaderButton(this.addAssetsHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButtonNoGroup(this.addSelectedAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.cancelMultiSelectHeaderNoGroupButton);
    this.addHeaderButtonNoGroup(this.addSelectedAssetsHeaderButton);
    this.addHeaderButtonNoGroup(this.cancelMultiSelectHeaderNoGroupButton);
  }

  private onAddSelectedAssetsToGroup() {
    const assetIdList: Array<string> = this.getSelectedAssetIdsNoGroup();

    if (assetIdList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Equipment records');
    } else {
      this.assetGroupService.addAssetsToAssetGroup(this.assetGroupService.selectedAssetGroup.id, assetIdList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetRecord => {
          this.assetGroupService.selectedAssetGroup = assetRecord;
          this.isAssetAdding = false;
          this.isMultiSelectNoGroupEnabled = false;
          this.loadAssetRecords();
          this.notificationService.successMsg('Equipment added to group');
          this.removeHeaderButton(this.removeAssetsHeaderButton);
          this.addHeaderButton(this.addAssetsHeaderButton);
          this.addHeaderButton(this.removeAssetsHeaderButton);
        });
    }
  }

  private onCancelMultiSelect(): void {
    this.isAssetAdding = false;
    this.isMultiSelectEnabled = false;
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.addAssetsHeaderButton);
    this.removeHeaderButton(this.removeAssetsHeaderButton);
    this.removeHeaderButton(this.removeSelectedAssetsHeaderButton);
    this.addHeaderButton(this.addAssetsHeaderButton);
    this.addHeaderButton(this.removeAssetsHeaderButton);
    this.unSelectAll();
  }

  private onCancelMultiSelectNoGroup(): void {
    this.isAssetAdding = false;
    this.isMultiSelectNoGroupEnabled = false;
    this.removeHeaderButtonNoGroup(this.cancelMultiSelectHeaderNoGroupButton);
    this.removeHeaderButtonNoGroup(this.addSelectedAssetsHeaderButton);
    this.removeHeaderButton(this.removeAssetsHeaderButton);
    this.addHeaderButton(this.addAssetsHeaderButton);
    this.addHeaderButton(this.removeAssetsHeaderButton);
    this.unSelectAll();
    this.loadAssetRecords();
  }

  private onInitProcessing() {
    if (this.permissionService.checkElements(ElementConstants.ASSET_GROUPS_ADD_EQUIPMENT_RECORDS) ||
      this.permissionService.checkElements(ElementConstants.ASSET_GROUPS_REMOVE_EQUIPMENT_RECORDS)) {
      this.canUpdateGroups = true;
    }

    this.initializeAssetGroup();
    if (this.assetGroupService.assetGroupNew) {
      this.loadAllActiveInstallations();
      this.assetGroupService.selectedAssetGroup.assetType = this.assetGroupService.REAL_PROPERTY_EQUIPMENT; // Use RPE for now...
      this.assetService.loadFacilities();
      this.assetService.loadNomenclatures(this.assetGroupService.selectedAssetGroup.assetType);
      this.loadRiskFactors();
      this.assetService.loadQaQcInspectionMethods();
      this.isMultiSelectNoGroupEnabled = !this.isMultiSelectNoGroupEnabled;
    } else {
      this.loadAllActiveInstallations();
      this.loadSiteRefsForInstallation(this.assetGroupService.selectedAssetGroup.installationRef.id);
      this.loadFacilitiesForSiteUid(this.assetGroupService.selectedAssetGroup.installationSiteRef.rpsuid);

      this.initializeHeaderButtons();
      this.loadAssetRecords();
      this.assetService.loadFacilities();
      this.assetService.loadNomenclatures(this.assetGroupService.selectedAssetGroup.assetType);
      this.assetService.loadRiskFactors();
      this.assetService.loadQaQcInspectionMethods();

      this.isFacilityDisabled = false;
      this.isSiteDisabled = false;

      // Combine uid + name, used for lc-dropdown name
      const siteRef = this.assetGroupService.selectedAssetGroup.installationSiteRef;
      if (siteRef) {
        siteRef['uidName'] = `${siteRef.rpsuid} - ${siteRef.name}`;
      }
    }
  }

  private initializeHeaderButtons() {
    this.removeAllHeaderButtons();
    this.addHeaderButton(this.addAssetsHeaderButton);
    this.addHeaderButton(this.removeAssetsHeaderButton);
  }

  private removeAllHeaderButtons() {
    this.removeHeaderButton(this.addAssetsHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButton(this.removeAssetsHeaderButton);
    this.removeHeaderButton(this.removeSelectedAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.addAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.addSelectedAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.cancelMultiSelectHeaderNoGroupButton);
    this.removeHeaderButtonNoGroup(this.multiSelectHeaderNoGroupButton);
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.addAssetsHeaderButton);
    this.addHeaderButton(this.removeAssetsHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
  }

  private onMultiSelectNoGroup(): void {
    this.addHeaderButtonNoGroup(this.cancelMultiSelectHeaderNoGroupButton);
    this.addHeaderButtonNoGroup(this.addSelectedAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.addAssetsHeaderButton);
    this.removeHeaderButtonNoGroup(this.multiSelectHeaderNoGroupButton);
  }

  private onRemoveAssetsFromAssetGroup() {
    this.isMultiSelectEnabled = true;
    this.isAllSelected = false;
    this.removeHeaderButton(this.addAssetsHeaderButton);
    this.removeHeaderButton(this.removeAssetsHeaderButton);
    this.addHeaderButton(this.removeSelectedAssetsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private onRemoveSelectedAssetsFromAssetGroup() {
    const assetIdList: Array<string> = this.getSelectedAssetIds();
    let assetCount: number = 0;

    if (assetIdList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Equipment records');
    } else if (assetIdList.length === this.assetRecordsAll.length) {
      this.showDeleteEquipmentGroupMessageBox();
    } else {
      this.assetGroupService.removeAssetsFromAssetGroup(assetIdList, this.assetGroupService.selectedAssetGroup.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetRecord => {
          this.isAssetAdding = false;
          this.assetGroupService.selectedAssetGroup = assetRecord;
          this.isMultiSelectEnabled = false;
          this.assetService.selectedAsset.assetGroupRef = new AssetGroupRef();
          this.notificationService.successMsg('Equipment removed from group');

          this.assetService.getAssetsByAssetGroupId(this.assetGroupService.selectedAssetGroup.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(assets => {
              this.assetRecordsAll = assets;
              assetCount = assets.length;

              for (const asset of this.assetRecordsAll) {
                asset['isActiveFormatted'] = asset.isActive ? 'Active' : 'Inactive';
                asset['roomNameFormatted'] = this.getRoomName(asset.locationInformation);
              }

              this.assetRecordsWrapperComponent.populateDataList(this.assetRecordsAll);

              this.loadingAssetRecords = false;
            }, _ => {
              assetCount = 0;
              this.loadingAssetRecords = false;
            });

          this.removeHeaderButton(this.removeSelectedAssetsHeaderButton);
          this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
          this.addHeaderButton(this.addAssetsHeaderButton);
          this.addHeaderButton(this.removeAssetsHeaderButton);
        });
    }
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateGroups) {
      const headerButtons = this.assetRecordsWrapperSettings.headerButtons;
      const index: number = headerButtons.indexOf(lcHeaderButton);
      if (index !== -1) {
        headerButtons.splice(index, 1);
      }
    }
  }

  private removeHeaderButtonNoGroup(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateGroups) {
      const headerButtons = this.assetRecordsNoGroupWrapperSettings.headerButtons;
      const index: number = headerButtons.indexOf(lcHeaderButton);
      if (index !== -1) {
        headerButtons.splice(index, 1);
      }
    }
  }

  private showDeleteEquipmentGroupMessageBox(): void {
    this.deleteEquipmentGroupMessageBoxText = 'Removal of all Equipment records from the group will result in the removal of the group. Continue?';

    this.deleteEquipmentGroupMessageBox.showDialog();
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }

  private getRoomName(locationInformation: AssetLocationInformation): string {
    let roomName: string = '';
    if (locationInformation && locationInformation.spaceRef) {
      if (!this.utilService.isStringNullOrEmpty(locationInformation.spaceRef.identifier)
        && !this.utilService.isStringNullOrEmpty(locationInformation.spaceRef.localName)) {
        roomName = locationInformation.spaceRef.identifier + ' - ' + locationInformation.spaceRef.localName;
      }
    }
    return roomName;
  }
}
