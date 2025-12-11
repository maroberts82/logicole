import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../services/asset.service';
import {Facility} from '../../../../real-property/models/facility.model';
import {Room} from '../../../../real-property/space/models/space.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '@lc-services/*';
import {Asset} from '../../models/asset.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetApiService} from '../../services/asset-api.service';
import {UtilService} from '../../../../../services/util.service';
import {AssetSearchResult} from '../../models/asset-search-result.model';
import {LcMessageBoxComponent} from '@lc-common-components';
import {AssetManagementBulkUpdateService} from '../../services/asset-management-bulk-update.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Transition} from '@uirouter/core';
import {MaintenanceScheduleComponent} from '../../../maintenance-schedule/components/maintenance-schedule/maintenance-schedule.component';
import {AssetAttachmentsComponent} from '../../components/asset-attachments/asset-attachments.component';
import {StandardsComplianceComponent} from '../../components/main/standards-compliance/standards-compliance.component';
import {InstallationSiteService} from '../../../../real-property/services/installation-site.service';
import {InstallationSiteApiService} from '../../../../real-property/services/installation-site-api.service';
import {FacilityService} from '../../../../real-property/services/facility.service';
import {SpaceService} from '../../../../real-property/services/space.service';
import {MainComponent} from '../../components/main/main.component';

@Component({
  selector: 'lc-asset-details',
  templateUrl: './asset-details.component.html',
  styleUrls: ['asset-details.component.scss']
})
export class AssetDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('maintenanceScheduleComponent') private maintenanceScheduleComponent: MaintenanceScheduleComponent;
  @ViewChild('assetAttachmentsComponent') private assetAttachmentsComponent: AssetAttachmentsComponent;
  @ViewChild('standardsComplianceComponent') private standardsComplianceComponent: StandardsComplianceComponent;
  @ViewChild('equipmentMainComponent') private equipmentMainComponent: MainComponent;

  public assetCopy: Asset;
  public selectedFacility: Facility = new Facility();
  public selectedRoom: Room = new Room();
  public equipmentRecordIdList: Array<string> = [];
  public notDeletedEquipmentList: Array<string> = [];

  public isIdentifierEditing: boolean = false;
  public canEditIsActive: boolean = false;
  public canAddNewSchedule: boolean = false;
  public collapsed: boolean = false;
  public currentPage: number = 1;

  public createRpeElement: string = ElementConstants.ASSET_MANAGEMENT_CREATE_RPE;
  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  public createRequirementMessageBoxText: string = '';
  @ViewChild('createRequirementMessageBox')
  public createRequirementMessageBox: LcMessageBoxComponent;
  public createRequirementMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: true,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  public setIsActiveMessageBoxText: string = '';
  public setIsActiveMessageBoxTitle: string = '';
  @ViewChild('setIsActiveMessageBox')
  public setIsActiveMessageBox: LcMessageBoxComponent;
  public setIsActiveMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  @ViewChild('confirmDeleteMessageBox')
  public confirmDeleteMessageBox: LcMessageBoxComponent;
  public confirmDeleteMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: true,
    allowEscapeToClose: true
  };

  @ViewChild('removeFromGroupMessageBox')
  public removeFromGroupMessageBox: LcMessageBoxComponent;
  public removeFromGroupMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: true,
    allowEscapeToClose: true
  };

  constructor(public assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public facilityService: FacilityService,
              public spaceService: SpaceService,
              public utilService: UtilService,
              private assetRecordApiService: AssetApiService,
              private installationSiteApiService: InstallationSiteApiService,
              private installationSiteService: InstallationSiteService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              private transition: Transition) {
    this.assetService.editingAnyComponent = false;
  }

  public ngOnInit() {
    let assetId;

    if (this.transition.params()) {
      assetId = this.transition.params().id;
      if (assetId) {
        this.loadAssetRecordDetails(assetId);
      }
    }

    this.assetService.loadAssetTags();
    this.checkPermission();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public confirmSetIsActive(value): void {
    if (value === 'Yes') {
      if (this.assetService.selectedAsset.isActive) {
        this.setAssetActive();
      } else {
        this.setAssetInactive();
      }
    } else {
      this.assetService.selectedAsset.isActive = !this.assetService.selectedAsset.isActive;
      this.setIsActiveMessageBox.hideDialog();
    }
  }

  public createRequirement(value?: any): void {
    if (value !== 'No') {
      this.assetService.createRequirementFromAsset(this.assetService.selectedAsset.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(requirement => {
          if (requirement) {
            this.notificationService.successMsg('Requirement #' + requirement.requirementNumber + ' created');
            this.createRequirementMessageBox.hideDialog();
            this.assetService.refreshConditionHistory$.next(true);
            // TODO: Go to requirements
          }
        });
    } else {
      this.createRequirementMessageBox.hideDialog();
    }
  }

  public createRequirementClicked() {
    this.assetService.getActiveRequirementCountByAsset(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(count => {
        this.showRequirementConfirmationMessageBox(count);
      });
  }

  public isPaginationVisible(): boolean {
    return this.assetManagementBulkUpdateService.selectedAssets.length > 1 && !this.assetService.editingAnyComponent;
  }

  public onCancelEquipmentIdentifier() {
    this.isIdentifierEditing = false;
    this.assetService.editingAnyComponent = false;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public onCloneEquipment(): void {
    this.assetService.cloningEquipment = true;
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORD_NEW);
  }

  public onEditEquipmentIdentifier() {
    this.isIdentifierEditing = true;
    this.assetService.editingAnyComponent = true;
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
  }

  public onGoBack(): void {
    this.assetService.selectedAsset = new Asset();
    this.navigationService.back();
  }

  public onGoToFacilityDetails(): void {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.REAL_PROPERTY_FACILITY_VIEW,
      {searchFacilityId: this.assetService.selectedAsset.locationInformation.facilityRef.id},
      true);
  }

  public onGoToInstallationDetails(): void {
    this.installationSiteService.getInstallationById(this.assetService.selectedAsset.locationInformation.installationRef.id).pipe(takeUntil(this.destroy$))
      .subscribe(installation => {
        this.installationSiteService.currentInstallation = installation;
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
      });
  }

  public onGoToInstallationSiteDetails(): void {
    this.installationSiteApiService.getSiteById(this.assetService.selectedAsset.locationInformation.installationSiteRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(site => {
        this.installationSiteService.currentSite = site;
        this.facilityService.defaultSelectedSiteOnFacilityManagementView = site;
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
      });
  }

  public onGoToRoomDetails(): void {
    const roomIds: string[] = [];
    roomIds.push(this.assetService.selectedAsset.locationInformation.spaceRef.id);
    this.assetService.getRoomSummariesByIds(roomIds).pipe(takeUntil(this.destroy$))
      .subscribe(roomSummaries => {
        const roomSummary = roomSummaries[0];
        this.spaceService.displaySingleRoom(roomSummary);
      });
  }

  public onPageChanged(index: number): void {
    this.assetService.currentAssetChanged(index);

    const selectedAsset = this.assetManagementBulkUpdateService.selectedAssets[index];
    this.assetService.getAssetRecordById(selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(asset => {
        this.assetService.selectedAsset = asset;
        this.refreshAssetDetails();
      });
  }

  public onRemoveEquipment(value: string) {
    if (value === 'Yes') {
      this.equipmentRecordIdList = new Array<string>();
      this.notDeletedEquipmentList = new Array<string>();
      let msg: string = '';

      this.equipmentRecordIdList.push(this.assetService.selectedAsset.id);

      this.assetService.removeEquipment(this.equipmentRecordIdList).pipe(takeUntil(this.destroy$)).subscribe(list => {
        this.confirmDeleteMessageBox.hideDialog();
        if (list) {
          list.forEach(item => {
            if (!item.isDeleted) {
              this.notDeletedEquipmentList.push(item.identifier);
            }
          });
        }
        if (this.notDeletedEquipmentList.length > 0) {
          msg = this.notDeletedEquipmentList.toString() + ' cannot be deleted as it is referenced elsewhere in the application. Please set this record to inactive';
          this.notificationService.infoMsg(msg, 'Remove Results');
        } else {
          this.notificationService.successMsg('Equipment ' + this.assetService.selectedAsset.identifier + ' has been deleted');
          if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.selectedAssets)) {
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_RECORDS);
          } else {
            this.assetManagementBulkUpdateService.selectedAssets.splice(this.currentPage - 1, 1);
            if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.selectedAssets)) {
              this.navigationService.navigateToState(RouteConstants.EQUIPMENT_RECORDS);
            } else {
              if (this.assetManagementBulkUpdateService.selectedAssets.length < this.currentPage) {
                this.currentPage --;
              } else {
                this.onPageChanged(this.currentPage - 1);
              }

              if (this.assetManagementBulkUpdateService.selectedAssets.length === 1) {
                this.onPageChanged(0);
              }
            }
          }
        }
      });
    } else {
      this.confirmDeleteMessageBox.hideDialog();
    }
  }

  public onSaveEquipmentIdentifier() {
    this.assetService.saveEquipmentIdentifier(this.assetService.selectedAsset.id, this.assetService.selectedAsset.identifier).pipe(takeUntil(this.destroy$)).subscribe((asset) => {
      this.assetService.selectedAsset = asset;
      this.isIdentifierEditing = false;
      this.assetService.editingAnyComponent = false;

      const assetSummary: AssetSearchResult = this.assetService.allAssetSearchResults.find(x => x.id === asset.id);

      if (assetSummary) {
        assetSummary.identifier = this.assetService.selectedAsset.identifier;
        assetSummary.assetType = this.assetService.selectedAsset.assetType;
        assetSummary.nomenclatureRef = this.assetService.selectedAsset.nomenclatureRef;
        assetSummary.managedByNodeRef = this.assetService.selectedAsset.managedByNodeRef;
        assetSummary.locationInformation.facilityRef = this.assetService.selectedAsset.locationInformation.facilityRef;
        assetSummary.locationInformation.spaceRef = this.assetService.selectedAsset.locationInformation.spaceRef;
        assetSummary.isActive = this.assetService.selectedAsset.isActive;
      }

      this.notificationService.successMsg('Identifier saved.');
    });
  }

  public openConfirmDeleteMessageBox(): void {
    this.confirmDeleteMessageBox.showDialog();
  }

  public refreshAssetDetails(): void {
    this.assetService.refreshRelatedRequirements$.next(true);
    this.assetService.refreshRelatedPMSchedules$.next(true);
    this.assetService.refreshRelatedSections$.next(true);
    this.assetService.refreshWarrantyStats$.next(true);
    this.assetService.refreshConditionHistory$.next(true);
    this.refreshWorkOrders();
    this.refreshSchedules();
    this.assetService.refreshRelatedProjects$.next(true);
    this.assetService.refreshSubComponents$.next(true);
    this.assetAttachmentsComponent.ngOnInit();
    this.assetService.refreshCustomFields$.next(true);
    this.assetService.refreshEquipmentSpaces$.next(true);
    this.standardsComplianceComponent.onRefreshStandards();
    this.assetService.refreshReferenceDocuments$.next(true);
    this.assetService.refreshAcquisitionInformation$.next(true);
  }

  public refreshSchedules(): void {
    this.maintenanceScheduleComponent.asset = this.assetService.selectedAsset;
    this.maintenanceScheduleComponent.loadData();
  }

  public refreshWorkOrders(): void {
    this.assetService.refreshWorkOrders$.next(true);
  }

  public scrollToTop(): void {
    window.scrollTo(0, 0);
  }

  public setAssetActive(): void {
    this.assetService.setAssetActive(this.assetService.selectedAsset.id).pipe(takeUntil(this.destroy$)).subscribe(asset => {
      this.assetService.selectedAsset.isActive = asset.isActive;
      if (this.isIdentifierEditing) {
        this.assetCopy.isActive = asset.isActive;
      }
      const assetSearchResult = this.assetService.allAssetSearchResults.find(assetSummary => assetSummary.id === asset.id);
      if (assetSearchResult) {
        assetSearchResult.isActive = asset.isActive;
      }
      this.notificationService.successMsg('Record ' + asset.identifier + ' has been set to Active');
      this.setIsActiveMessageBox.hideDialog();
    }, () => {
      this.assetService.selectedAsset.isActive = false;
      this.setIsActiveMessageBox.hideDialog();
    });
  }

  public showInactiveMessageBox(isActive: boolean) {
    if (this.canEditIsActive) {
      if (!isActive) {
        this.assetService.getActiveScheduleCountByAssetId(this.assetService.selectedAsset.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(counts => {
              if (counts && counts > 0) {
                this.setIsActiveMessageBoxTitle = 'Confirmation';
                this.setIsActiveMessageBoxText = 'This record: ' + this.assetService.selectedAsset.identifier +
                  ' is scheduled for maintenance under ' + counts + ' Schedule(s). ' +
                  'If it is set to inactive the associated Schedule(s) will be deleted. ' +
                  'Are you sure you want to set this record to inactive?';
                this.setIsActiveMessageBox.showDialog();
              } else {
                this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
                this.setIsActiveMessageBoxText = 'Selected record will be set to inactive. Select Yes to continue.';
                this.setIsActiveMessageBox.showDialog();
              }
            }
          );
      } else {
        this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
        this.setIsActiveMessageBoxText = 'Selected record will be set to active. Select Yes to continue.';
        this.setIsActiveMessageBox.showDialog();
      }
    }
  }

  public showRequirementConfirmationMessageBox(count: number): void {
    if (count && count > 0) {
      const requirementText = (count > 1) ? 'requirements' : 'requirement';
      this.createRequirementMessageBoxText = count + ' open ' + requirementText +
        ' exists for this record. Do you want to create a Sustainment / Condition Requirement?';
    } else {
      this.createRequirementMessageBoxText = 'Do you want to create a Sustainment / Condition Requirement for this record?';
    }
    this.createRequirementMessageBox.showDialog();
  }

  private checkPermission() {
    this.canEditIsActive = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_STATUS_UPDATE);
    this.canAddNewSchedule = this.permissionService.checkElements(ElementConstants.ASSET_NEW_SCHEDULE_BUTTON);
  }

  private loadAssetRecordDetails(assetId: string): void {
    this.assetService.getAssetRecordById(assetId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(asset => {
        this.assetService.selectedAsset = asset;
        this.assetService.isAcquisitionTabActive = false;
      });
  }

  private setAssetInactive(): void {
    this.assetService.setAssetInactive(this.assetService.selectedAsset.id).pipe(takeUntil(this.destroy$)).subscribe(asset => {
      this.assetService.selectedAsset.isActive = asset.isActive;
      if (this.isIdentifierEditing) {
        this.assetCopy.isActive = asset.isActive;
      }
      const assetSearchResult = this.assetService.allAssetSearchResults.find(assetSummary => assetSummary.id === asset.id);
      if (assetSearchResult) {
        assetSearchResult.isActive = asset.isActive;
      }
      this.notificationService.successMsg('Record ' + asset.identifier + ' has been set to Inactive');
      this.setIsActiveMessageBox.hideDialog();
      this.refreshSchedules();
    }, () => {
      this.assetService.selectedAsset.isActive = true;
      this.setIsActiveMessageBox.hideDialog();
    });
  }

  public showRemoveFromGroupMessageBox(): void {
    this.removeFromGroupMessageBox.showDialog();
  }

  public confirmRemoveFromGroup(value: string): void {
    if (value === 'Yes') {
      this.assetService.saveLocationInformation(this.assetService.selectedAsset.id, this.assetService.selectedAsset.locationInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe(asset => {
          this.assetService.selectedAsset = asset;
          this.notificationService.successMsg('Location information saved');
          this.equipmentMainComponent.equipmentLocation.isLocationEditing = false;
          this.assetService.editingAnyComponent = false;
          this.removeFromGroupMessageBox.hideDialog();
        });
    } else {
      this.removeFromGroupMessageBox.hideDialog();
    }
  }
}
