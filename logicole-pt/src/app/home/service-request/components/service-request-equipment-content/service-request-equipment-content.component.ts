import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {AssetSummary} from '../../../asset/asset-management/models/asset-summary.model';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {LoggerService} from '@lc-logger-service';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {ServiceRequest} from '../../../../models/service-request.model';
import {ServiceRequestService} from '../../services/service-request.service';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '../../../../services/core';

@Component({
  selector: 'lc-service-request-equipment-content',
  templateUrl: './service-request-equipment-content.component.html'
})
export class ServiceRequestEquipmentContentComponent implements OnInit, OnDestroy {

  @Input()
  public serviceRequest: ServiceRequest;
  @Input()
  public isActionButtonsAvailable: boolean;
  @Input()
  public isEditMode: boolean;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public equipmentSelected: EventEmitter<AssetSummary[]> = new EventEmitter<AssetSummary[]>();
  @Output()
  public updateLocation: EventEmitter<ServiceRequest> = new EventEmitter<ServiceRequest>();
  @Output()
  public updateAssets: EventEmitter<ServiceRequest> = new EventEmitter<ServiceRequest>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private readonly EDIT_ASSETS_ACTION_ID = 'editAssets';
  private readonly CANCEL_EDIT_ASSETS_ACTION_ID = 'cancelEditAssets';
  private readonly SAVE_ASSETS_ACTION_ID = 'saveAssets';

  private editAssetsHeaderButton: LcHeaderButton = {
    actionId: this.EDIT_ASSETS_ACTION_ID,
    text: 'Edit',
    icon: 'fas fa-pencil-alt',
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
      {name: 'identifier', label: 'Equipment Identifier', filterable: true, sortable: true},
      {name: 'facilitySystemRef.description', label: 'Facility System', filterable: true, sortable: true},
      {name: 'facilitySubsystemRef.description', label: 'Facility Subsystem', filterable: true, sortable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', filterable: true, sortable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', filterable: true, sortable: true},
      {name: 'roomNumber', label: 'Room Number', filterable: true, sortable: true},
      {name: 'otherLocation', label: 'Other Location', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isCollapsible: false
  };
  private originalAssetSummaries: AssetSummary[];
  public displayAssetList: AssetSummary[] = [];
  public sortedFilteredDataUpdated: AssetSummary[] = [];
  public assetsBeingEdited: boolean;
  public areAllAssetsSelected: boolean;
  private allAvailableAssetSummaries: AssetSummary[];
  public assetsLoading: boolean;

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              public serviceRequestService: ServiceRequestService) {
  }

  public ngOnInit(): void {
    if (this.isEditMode) {
      this.assetsBeingEdited = true;
      this.loadAvailableAssets();
    } else {
      if (this.isActionButtonsAvailable) {
        this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
      }
      this.populateAssetList();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateAssetList(): void {
    this.originalAssetSummaries = [];
    if (this.serviceRequest.assetRefs.length > 0) {
      this.assetsLoading = true;
      this.serviceRequestService.getAssetsByIds(this.serviceRequest.assetRefs).pipe(
        takeUntil(this.destroy$),
        finalize(() => this.assetsLoading = false)
      ).subscribe(assets => {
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
    this.serviceRequest.otherLocation = this.serviceRequest.otherLocationPreEdit;
    this.editTriggered.emit(false);
  }

  public editAssets(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.saveAssetsHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.cancelAssetEditHeaderButton);
    this.loadAllAvailableAssetSummaries(this.serviceRequest.facilityRef.id).subscribe(assetSummaries => {
      this.allAvailableAssetSummaries.forEach(asset => asset['selected'] = this.isAssetInList(asset, this.originalAssetSummaries));
      this.assetsDataWrapper.populateDataList(assetSummaries);
    });
    this.assetsBeingEdited = true;
    this.serviceRequest.otherLocationPreEdit = this.serviceRequest.otherLocation || '';
    this.editTriggered.emit(true);
  }

  public saveAssets(): void {
    this.updateLocation.emit(this.serviceRequest);
    this.updateAssets.emit(this.serviceRequest);
    this.resetAssetButtons();
    this.populateAssetList();
    this.assetsBeingEdited = false;
    this.areAllAssetsSelected = false;
    this.editTriggered.emit(false);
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
      this.addAssetToServiceRequest(assetSummary);
      this.addLocationToServiceRequest(assetSummary);
    } else {
      this.removeAssetFromServiceRequest(assetId);
      this.removeLocationFromServiceRequest(assetId);
    }
    this.serviceRequestService.getAssetsByIds(this.serviceRequest.assetRefs)
      .pipe(
        takeUntil(this.destroy$)
      )
      .subscribe( summaries => {
        this.equipmentSelected.emit(summaries);
        }
      );
  }

  public assetsHeaderButtonClicked(value: string): void {
    switch (value) {
      case this.EDIT_ASSETS_ACTION_ID:
        if (this.isEditDisabled) {
          this.notificationService.warningMsg('Cannot edit while another area is being edited');
          return;
        }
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

  private resetAssetButtons(): void {
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.saveAssetsHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.assetsDataWrapperSettings, this.cancelAssetEditHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.assetsDataWrapperSettings, this.editAssetsHeaderButton);
    this.areAllAssetsSelected = false;
  }

  private loadAllAvailableAssetSummaries(facilityId: string): Observable<AssetSummary[]> {
    this.assetsLoading = true;
    this.allAvailableAssetSummaries = [];
    return this.serviceRequestService.getAssetSummariesByFacilityId(facilityId).pipe(
      takeUntil(this.destroy$),
      tap(assets => this.allAvailableAssetSummaries = assets),
      finalize(() => this.assetsLoading = false)
    );
  }

  public loadAvailableAssets(): void {
    if (this.serviceRequest.facilityRef) {
      this.loadAllAvailableAssetSummaries(this.serviceRequest.facilityRef.id).subscribe(assetSummaries => {
        this.assetsDataWrapper.populateDataList(assetSummaries);
      });
    }
  }

  public trackByAssetId(index: number, assetSummary: AssetSummary): string {
    return assetSummary.id;
  }

  public addAssetToServiceRequest(assetSummary: AssetSummary): void {
    if (!this.isAssetInList(assetSummary, this.serviceRequest.assetRefs)) {
      this.serviceRequest.assetRefs.push(assetSummary.assetRef);
    }
  }

  public addLocationToServiceRequest(assetSummary: AssetSummary): void {
    if (!this.utilService.isNullOrEmpty(assetSummary.otherLocation)) {
      if (!this.utilService.isNullOrEmpty(this.serviceRequest.otherLocation)) {
        this.serviceRequest.otherLocation += ', ' + assetSummary.otherLocation;
      } else {
        this.serviceRequest.otherLocation = assetSummary.otherLocation;
      }
    }
  }

  public removeAssetFromServiceRequest(assetId: string): void {
    const assetRefIndex = this.serviceRequest.assetRefs.findIndex(assetRef => assetRef.id === assetId);
    if (assetRefIndex > -1) {
      this.serviceRequest.assetRefs.splice(assetRefIndex, 1);
    }
  }

  public removeLocationFromServiceRequest(assetId: string): void {
    const assetSummary = this.allAvailableAssetSummaries.find(asset => asset.id === assetId);

    if (!this.utilService.isNullOrEmpty(assetSummary.otherLocation)) {
      const splits = this.serviceRequest.otherLocation.split(', ');
      const index = splits.findIndex(str => str.trim() === assetSummary.otherLocation);

      if (index > -1) {
        splits.splice(index, 1);
        this.serviceRequest.otherLocation = splits.join(', ');
      }
    }
  }

  public isAssetInList(assetSummaryToFind: AssetSummary, assetSummaries: AssetSummary[] | AssetRef[]): boolean {
    return (assetSummaries || []).findIndex(assetSummary => assetSummary.id === assetSummaryToFind.id) > -1;
  }
}
