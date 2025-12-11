import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {AssetSummary} from '../../../asset/asset-management/models/asset-summary.model';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {SectionSummary} from '../../../real-property/section/models/section-summary.model';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {WorkOrder} from '../../models/work-order.model';
import {ActiveStatus} from '../../../../models/active-status.enum';

@Component({
  selector: 'lc-work-order-equipment-tab-content',
  templateUrl: './work-order-equipment-tab-content.component.html'
})

export class WorkOrderEquipmentTabContentComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public refreshNeeded: EventEmitter<void> = new EventEmitter<void>();

  public isDataLoaded: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private readonly EDIT_ASSETS_ACTION_ID = 'editAssets';
  private readonly CANCEL_EDIT_ASSETS_ACTION_ID = 'cancelEditAssets';
  private readonly SAVE_ASSETS_ACTION_ID = 'saveAssets';

  private readonly EDIT_SECTIONS_ACTION_ID = 'editSections';
  private readonly CANCEL_EDIT_SECTIONS_ACTION_ID = 'cancelEditSections';
  private readonly SAVE_SECTIONS_ACTION_ID = 'saveSections';

  private editAssetsHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_ASSETS_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Edit Equipment Selections',
      placement: 'right',
      ariaLabel: 'Edit Equipment Selections'
    }
  };
  private cancelAssetEditHeaderButton: LcHeaderButton = {
    actionId: this.CANCEL_EDIT_ASSETS_ACTION_ID,
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Equipment Edit',
      placement: 'right',
      ariaLabel: 'Cancel Equipment Edit'
    }
  };
  private saveAssetsHeaderButton: LcHeaderButton = {
    actionId: this.SAVE_ASSETS_ACTION_ID,
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Equipment Selections',
      placement: 'right',
      ariaLabel: 'Save Equipment Selections'
    }
  };

  @ViewChild('assetsDataWrapper')
  public assetsDataWrapper: LcDataWrapperComponent;
  public assetsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assetsDataWrapper',
    title: 'Real Property Equipment',
    isInnerObject: true,
    dataFields: [
      {name: 'sortBySelected', label: 'Selected', filterable: false, sortable: true},
      {name: 'identifier', label: 'Equipment Identifier', filterable: true, sortable: true},
      {name: 'facilityRef.name', label: 'Facility Name', filterable: true, sortable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', filterable: true, sortable: true},
      {name: 'facilitySystemRef.description', label: 'Facility System', filterable: true, sortable: true},
      {name: 'facilitySubsystemRef.description', label: 'Facility Subsystem', filterable: true, sortable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', filterable: true, sortable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', filterable: true, sortable: true},
      {name: 'roomNumber', label: 'Room Number', filterable: true, sortable: true},
      {name: 'otherLocation', label: 'Other Location', filterable: true, sortable: true},
      {name: 'assetGroupRef.assetGroupName', label: 'Equipment Group', filterable: true, sortable: true}
    ],
    sortSettings: {
      defaultSortField: 'identifier'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };
  private originalAssetSummaries: AssetSummary[];
  public displayAssetList: AssetSummary[] = [];
  public sortedFilteredDataUpdated: AssetSummary[] = [];
  public assetsBeingEdited: boolean;
  public areAllAssetsSelected: boolean;
  private allAvailableAssetSummaries: AssetSummary[];
  public assetsLoading: boolean;
  public hasEditAssetsPermission: boolean = false;
  public hasViewAssetsPermission: boolean = false;

  private editSectionsHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_SECTIONS_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
    isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'Edit Section Selections',
      placement: 'right',
      ariaLabel: 'Edit Section Selections'
    }
  };
  private cancelSectionEditHeaderButton: LcHeaderButton = {
    actionId: this.CANCEL_EDIT_SECTIONS_ACTION_ID,
    text: 'Cancel',
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Section Edit',
      placement: 'right',
      ariaLabel: 'Cancel Section Edit'
    }
  };
  private saveSectionsHeaderButton: LcHeaderButton = {
    actionId: this.SAVE_SECTIONS_ACTION_ID,
    text: 'Save',
    icon: 'fas fa-save',
    tooltipSettings: {
      text: 'Save Section Selections',
      placement: 'right',
      ariaLabel: 'Save Section Selections'
    }
  };

  @ViewChild('sectionsDataWrapper')
  public sectionsDataWrapper: LcDataWrapperComponent;
  public sectionsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsDataWrapper',
    title: 'Sections',
    isInnerObject: true,
    headerButtons: [],
    dataFields: [
      {label: 'Section Name', name: 'sectionName', filterable: true, sortable: true},
      {label: 'Install Year', name: 'installYear', filterable: true, sortable: true},
      {label: 'Facility Name', name: 'facilityRef.name', filterable: true, sortable: true},
      {label: 'Facility System', name: 'systemRef.description', filterable: true, sortable: true},
      {label: 'Facility Subsystem', name: 'subsystemRef.description', filterable: true, sortable: true},
      {label: 'Assembly Category', name: 'assemblyCategoryRef.description', filterable: true, sortable: true},
      {label: 'Component Subtype', name: 'componentSubtypeRef.description', filterable: true, sortable: true},
      {label: 'Record Status', name: 'isRecordActiveFormatted', filterable: true, sortable: true},
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: true
  };
  private originalSectionSummaries: SectionSummary[];
  public displaySectionList: SectionSummary[] = [];
  public sectionsBeingEdited: boolean;
  public areAllSectionsSelected: boolean;
  private allAvailableSectionSummaries: SectionSummary[];
  public sectionsLoading: boolean;
  public hasEditSectionsPermission: boolean;
  public hasViewSelectedSectionPermission: boolean;
  public hasEditRpePermission: boolean;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              public workOrderService: WorkOrdersService) {
  }

  public ngOnInit(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.refreshOtherLocation$,
      this.refreshWorkOrder.bind(this));
  }

  private refreshWorkOrder(): void {
    this.workOrderService.findById(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((workOrder) => {
        this.workOrder = workOrder;
      });
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && this.isDataLoaded) {
      if (changes.workOrder) {
        this.loadData();
      }
      if (changes.isEditDisabled) {
        this.editAssetsHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
        this.editSectionsHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }

    if (changes && changes.isEditDisabled) {
      if (changes.isEditDisabled.currentValue){
        this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
        this.lcDataWrapperHelperService.removeHeaderButton(this.sectionsDataWrapperSettings, this.editSectionsHeaderButton);
      } else {
        if (this.hasEditRpePermission) {
          this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
        }
        if (this.hasEditSectionsPermission) {
          this.lcDataWrapperHelperService.addHeaderButton(this.sectionsDataWrapperSettings, this.editSectionsHeaderButton);
        }
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.updatePermissions();
    this.populateAssetList();
    this.populateSections();
    this.loadAllAvailableAssetSummaries(this.workOrder.facilityRef.id);
    this.loadSections(this.workOrder.facilityRef.id);
  }

  private populateAssetList(): void {
    this.originalAssetSummaries = [];
    if (this.workOrder.assetRefs.length > 0) {
      this.assetsLoading = true;
      this.workOrderService.getAssetsByIds(this.workOrder.assetRefs)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.assetsLoading = false)
        )
        .subscribe(assets => {
          this.originalAssetSummaries = assets;
          this.assetsDataWrapper.populateDataList(this.originalAssetSummaries);
        });
    } else {
      if (this.assetsDataWrapper) {
        this.assetsDataWrapper.populateDataList(this.originalAssetSummaries);
      }
    }
  }

  public cancelEditAssets(): void {
    this.resetAssetButtons();
    this.assetsDataWrapper.populateDataList(this.originalAssetSummaries);
    this.assetsBeingEdited = false;
    this.areAllAssetsSelected = false;
    this.editTriggered.emit(false);
  }

  public editAssets(): void {
    let isAssetInList: boolean;
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.saveAssetsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.cancelAssetEditHeaderButton);
    this.workOrderService.editWorkOrder = this.utilService.deepCopy(this.workOrder);

    this.allAvailableAssetSummaries.forEach(asset => {
      isAssetInList = this.workOrderService.isAssetInList(asset, this.originalAssetSummaries);
      asset['selected'] = isAssetInList;
      asset.sortBySelected = !isAssetInList;
    });
    this.assetsDataWrapper.populateDataList(this.allAvailableAssetSummaries);
    this.assetsBeingEdited = true;
    this.editTriggered.emit(true);
  }

  public saveAssets(): void {

    this.defaultOtherLocationFromCurrentAssets();

    this.workOrderService.updateWorkOrderAssets().pipe(
      takeUntil(this.destroy$),
    ).subscribe(workOrder => {
      this.workOrder.isQualityControlRequired = workOrder.isQualityControlRequired;
      this.workOrder.isQualityAssuranceRequired = workOrder.isQualityAssuranceRequired;
      this.workOrder.qualityControlSelection = workOrder.qualityControlSelection;
      this.workOrder.qualityAssuranceSelection = workOrder.qualityAssuranceSelection;
      this.workOrder.assetRefs = workOrder.assetRefs;
      this.workOrder.spaceRefs = workOrder.spaceRefs;
      this.workOrder.equipmentInspectionList = workOrder.equipmentInspectionList;
      this.resetAssetButtons();
      this.refreshNeeded.emit();
      this.displayAssetList = [];
      this.sortedFilteredDataUpdated = [];
      this.populateAssetList();
      this.assetsBeingEdited = false;
      this.notificationService.successMsg('Work Order Equipment details saved successfully');
      this.workOrderService.processSpaceAddition$.next(true);
      this.editTriggered.emit(false);
    }, () => {
      this.assetsBeingEdited = true;
    });
  }

  private defaultOtherLocationFromCurrentAssets() {
    let changeMade = false;
    if (this.utilService.isNullOrEmpty(this.workOrderService.editWorkOrder.otherLocation)) {
      this.workOrderService.editWorkOrder.assetRefs.some(assetRef => {
        const assetSummary = this.allAvailableAssetSummaries.find(asset => asset.id === assetRef.id);
        if (!this.utilService.isNullOrEmpty(assetSummary.otherLocation)) {
          this.workOrderService.editWorkOrder.otherLocation = assetSummary.otherLocation;
          changeMade = true;
          return true;
        } else {
          return false;
        }
      });
    }
    if (changeMade) {
      this.workOrderService.updateSpaceDetails().pipe(
        takeUntil(this.destroy$),
      ).subscribe(workOrder => {
        this.workOrder.otherLocation = workOrder.otherLocation;
        this.refreshNeeded.emit();
      });
    }
  }

  public onViewAssetDetails(event, asset: AssetSummary): void {
    event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS,
      {id: asset.id});
  }

  public onViewSectionDetails(event, sectionSummary: SectionSummary): void {
    event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_SECTION_VIEW, {'id': sectionSummary.id});
  }

  private populateSections(): void {
    const sectionIds = this.workOrder.sectionRefs.map(sectionRef => sectionRef.id);
    this.originalSectionSummaries = [];
    if (sectionIds && sectionIds.length) {
      this.sectionsLoading = true;
      this.workOrderService.getSectionSummariesByIds(sectionIds).pipe(
        map(sectionSummaries => this.mapSectionSummaryExtraFields(sectionSummaries)),
        takeUntil(this.destroy$),
        finalize(() => this.sectionsLoading = false)
      ).subscribe(sectionSummaries => {
        this.originalSectionSummaries = sectionSummaries;
        this.sectionsDataWrapper.populateDataList(this.originalSectionSummaries);
      });
    } else {
      if (this.sectionsDataWrapper) {
        this.sectionsDataWrapper.populateDataList(this.originalSectionSummaries);
      }
    }
  }

  public onSelectAllAssetsSwitchClick(): void {
    this.sortedFilteredDataUpdated.forEach(asset => {
      asset['selected'] = this.areAllAssetsSelected;
      this.onAssetSelectedChange(asset.id, this.areAllAssetsSelected);
    });
  }

  public onAssetSelectedChange(assetId: string, selected: boolean): void {
    if (selected) {
      const assetSummary = this.allAvailableAssetSummaries.find(asset => asset.id === assetId);
      this.workOrderService.addAssetToEditWorkOrder(assetSummary);
    } else {
      this.workOrderService.removeAssetFromEditWorkOrder(assetId);
    }
  }

  public assetsHeaderButtonClicked(value: string): void {
    switch (value) {
      case this.EDIT_ASSETS_ACTION_ID:
        this.editAssets();
        break;
      case this.SAVE_ASSETS_ACTION_ID:
        this.saveAssets();
        break;
      case this.CANCEL_EDIT_ASSETS_ACTION_ID:
        this.cancelEditAssets();
        break;
      default:
        this.logger.error('unknown action id');
    }
  }

  public sectionsHeaderButtonClicked(value: string): void {
    switch (value) {
      case this.EDIT_SECTIONS_ACTION_ID:
        this.editSections();
        break;
      case this.SAVE_SECTIONS_ACTION_ID:
        this.saveSections();
        break;
      case this.CANCEL_EDIT_SECTIONS_ACTION_ID:
        this.cancelEditSections();
        break;
      default:
        this.logger.error('unknown action id');
    }
  }

  public onSelectAllSectionsSwitchClick(): void {
    this.displaySectionList.forEach(section => {
      section['selected'] = this.areAllSectionsSelected;
      this.onSectionSelectedChange(section.id, this.areAllSectionsSelected);
    });
  }

  public onSectionSelectedChange(sectionId: string, selected: boolean): void {
    if (selected) {
      const sectionSummary = this.allAvailableSectionSummaries.find(section => section.id === sectionId);
      this.workOrderService.addSectionToEditWorkOrder(sectionSummary);
    } else {
      this.workOrderService.removeSectionFromEditWorkOrder(sectionId);
    }
  }

  private editSections(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.sectionsDataWrapperSettings, this.editSectionsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.sectionsDataWrapperSettings, this.saveSectionsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.sectionsDataWrapperSettings, this.cancelSectionEditHeaderButton);
    this.workOrderService.editWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.allAvailableSectionSummaries.forEach(section => section['selected'] = this.workOrderService.isSectionInList(section, this.originalSectionSummaries));
    this.sectionsDataWrapper.populateDataList(this.allAvailableSectionSummaries);
    this.sectionsBeingEdited = true;
    this.editTriggered.emit(true);
  }

  private saveSections(): void {
    this.workOrderService.updateWorkOrderSections().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.sectionsBeingEdited = false)
    ).subscribe(workOrder => {
      this.workOrder.sectionRefs = workOrder.sectionRefs;
      this.workOrder.assetRefs = workOrder.assetRefs;
      this.resetSectionButtons();
      this.displaySectionList = [];
      this.populateSections();
      this.populateAssetList();
      this.notificationService.successMsg('Work order sections saved successfully');
      this.editTriggered.emit(false);
    });
  }

  private cancelEditSections(): void {
    this.resetSectionButtons();
    this.sectionsDataWrapper.populateDataList(this.originalSectionSummaries);
    this.sectionsBeingEdited = false;
    this.editTriggered.emit(false);
  }

  private resetSectionButtons(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.sectionsDataWrapperSettings, this.saveSectionsHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.sectionsDataWrapperSettings, this.cancelSectionEditHeaderButton);
    this.areAllSectionsSelected = false;
  }

  private resetAssetButtons(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.saveAssetsHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.cancelAssetEditHeaderButton);
    this.areAllAssetsSelected = false;
  }

  private loadAllAvailableAssetSummaries(facilityId: string): void {
    this.assetsLoading = true;
    this.allAvailableAssetSummaries = [];
    this.workOrderService.getAssetSummariesByFacilityId(facilityId, ActiveStatus.ACTIVE).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.assetsLoading = false)
    ).subscribe(assetSummaries => {
      this.allAvailableAssetSummaries = assetSummaries;
    });
  }

  private loadSections(facilityId: string): void {
    this.sectionsLoading = true;
    this.allAvailableSectionSummaries = [];
    this.workOrderService.getSectionSummariesByFacilityId(facilityId).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.sectionsLoading = false)
    ).subscribe(sectionSummaries => {
      this.allAvailableSectionSummaries = sectionSummaries;
    });
  }

  public trackByAssetId(index: number, assetSummary: AssetSummary): string {
    return assetSummary.id;
  }

  private mapSectionSummaryExtraFields(sectionSummaries: SectionSummary[]) {
    return sectionSummaries.map(sectionSummary => {
      return {
        ...sectionSummary,
        isRecordActiveFormatted: this.utilService.getActiveFormatted(sectionSummary.isRecordActive)
      };
    });
  }

  private updatePermissions(): void {
    this.hasViewSelectedSectionPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_VIEW);
    this.hasViewAssetsPermission = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT);
    this.hasEditAssetsPermission = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.hasEditSectionsPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SECTIONS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
    this.hasEditRpePermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_RPE_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;

    this.assetsDataWrapperSettings.headerButtons = [];
    this.sectionsDataWrapperSettings.headerButtons = [];

    if (this.hasEditRpePermission && !this.isEditDisabled) {
      this.editAssetsHeaderButton.isDisabled = this.isEditDisabled;
      this.assetsDataWrapperSettings.headerButtons.push(this.editAssetsHeaderButton);
    }
    if (this.hasEditSectionsPermission && !this.isEditDisabled) {
      this.editSectionsHeaderButton.isDisabled = this.isEditDisabled;
      this.sectionsDataWrapperSettings.headerButtons.push(this.editSectionsHeaderButton);
    }
  }
}
