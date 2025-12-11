import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {switchMap, takeUntil} from 'rxjs/operators';
import {RequirementsService} from '../../../services/requirements.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {Requirement} from '../../models/requirement.model';
import {PermissionService} from '../../../../../services/permission.service';
import {AssetRef} from '../../../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../../../asset/asset-management/models/asset-summary.model';
import {ButtonTypeEnum, LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';

@Component({
  selector: 'lc-requirement-equipment',
  templateUrl: './requirement-equipment.component.html'
})
export class RequirementEquipmentComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public requirement: Requirement;
  @Input() public newRequirement: boolean = false;
  @Input() public assetsCollapsed: boolean = false;
  @Input() public isEditable: boolean = true;
  @Input() public hasInterimFacilityNumber: boolean = true;
  @Output() public saveRequirementEquipmentClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public equipmentChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public editingAssets: boolean = false;
  public loadingAssets: boolean = false;
  public isAllSelected: boolean = false;
  public hasEditAssetsPermission = false;
  public canViewSelectedAssets = false;
  public assets: AssetSummary[] = [];
  public assetsList: AssetSummary[] = [];
  public currentAvailableAssets: AssetSummary[] = [];
  public allAvailableAssets: AssetSummary[] = [];
  public selectedAssets: AssetSummary[] = [];

  @ViewChild('availableAssetsTableWrapper')
  public availableAssetsTableWrapperComponent: LcDataWrapperComponent;
  public availableAssetsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableAssetsTableWrapper',
    title: 'All Equipment',
    dataFields: [
      {name: 'identifier', label: 'Equipment Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilitySystemRef.description', label: 'Facility System', sortable: true, filterable: true, exportable: true},
      {name: 'facilitySubsystemRef.description', label: 'Facility Subsystem', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'isAssetActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public availableAssetsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private requirementUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    }
    this.canViewAssetDetails();
    this.hasEditAssetsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ASSET_UPDATE);
    this.populateAssetList();
    if (this.requirement.assetRefList) {
      this.evaluateDataState(new Requirement(), this.requirement);
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      this.evaluateDataState(changes.requirement.previousValue, changes.requirement.currentValue);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public evaluateDataState(previous: Requirement, current: Requirement) {
    if (current.assetRefList && !this.utilService.compareObjectArraysById(previous.assetRefList, current.assetRefList)) {
      this.requirementUpdated$.next(true);
    }
  }

  public setEditing(value: boolean) {
    this.editingAssets = value;
    this.requirementsService.editingAnyComponent = value;
  }

  public canViewAssetDetails() {
    this.canViewSelectedAssets = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT);
  }

  public cancelEditAssets(): void {
    this.setEditing(false);
  }

  public editAssets() {
    this.setEditing(true);
    this.selectedAssets = [];
    this.loadAssets();
  }

  public populateAssetList() {
    this.requirementUpdated$
      .pipe(
        switchMap(() => {
          return this.requirementsService.getAssetsByIds(this.requirement.assetRefList);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(assets => {
        this.assetsList = [];
        assets.forEach(value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier);
        this.utilService.sortByName(assets, 'identifier').forEach(asset => {
          asset.id = asset.assetRef.id;
          asset.isAssetActiveFormatted = this.utilService.getActiveFormatted(asset.isActive);
          this.assetsList.push(new AssetSummary(<AssetSummary>asset));
        });
      });
  }

  public loadAssets(): void {
    this.allAvailableAssets = [];

    this.loadingAssets = true;
    this.requirementsService.getRpeAssetsByRequirementId(this.requirement.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(assets => {
          assets.forEach(value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier);
          this.allAvailableAssets = this.utilService.sortByName(assets, 'identifier');
          this.setSelectedAssets();
          this.allAvailableAssets.forEach(availableAsset => {
            availableAsset.id = availableAsset.assetRef.id;
            availableAsset.isAssetActiveFormatted = this.utilService.getActiveFormatted(availableAsset.isActive);
            // If the value has already been selected we want it to be checked.
            availableAsset.selected = this.selectedAssets.filter(selection => selection.id === availableAsset.id).length > 0;
          });
          if (!this.utilService.isNullOrEmpty(this.availableAssetsTableWrapperComponent)) {
            this.availableAssetsTableWrapperComponent.populateDataList(this.allAvailableAssets);
          }
          this.loadingAssets = false;
          this.isAllSelected = false;
        },
        (error) => {
          this.loadingAssets = false;
        });
  }

  public setSelectedAssets(): void {
    if (this.utilService.isArrayNullOrEmpty(this.assetsList)) {
      return;
    }
    this.assetsList.forEach(asset => {
      const index: number = this.selectedAssets.findIndex(x => x.id === asset.id);
      if (index === -1) {
        this.selectedAssets.push(new AssetSummary(asset));
      }
    });
  }

  public onConfirmSaveAssets(): void {
    if (this.requirementsService.requirementHasAssociatedWorkOrder(this.requirement)) {
      this.saveRequirementEquipmentClicked.emit();
    } else {
      this.saveAssets(ButtonTypeEnum.OK);
    }
  }

  public saveAssets(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.OK === buttonType) {
      const listToSend: AssetRef[] = [];
      if (this.selectedAssets.length > 0) {
        for (let i = 0; i < this.selectedAssets.length; i++) {
          const ref: AssetRef = new AssetRef();
          ref.id = this.selectedAssets[i].id;
          ref.identifier = this.selectedAssets[i].identifier;
          ref.nomenclatureRef = this.selectedAssets[i].nomenclatureRef;
          ref.facilityRef = this.selectedAssets[i].facilityRef;
          listToSend.push(ref);
        }
      }
      this.requirementsService.saveRequirementAssets(this.requirement, listToSend)
        .pipe(takeUntil(this.destroy$))
        .subscribe(requirement => {
          this.equipmentChanges.next(requirement);
          this.availableAssetsTableWrapperComponent.populateDataList([]);
          this.cancelEditAssets();
        });
      this.selectedAssets.forEach(value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier);
      this.assetsList = this.utilService.sortByName(this.selectedAssets, 'identifier');
    } else {
      this.availableAssetsTableWrapperComponent.populateDataList([]);
      this.cancelEditAssets();
    }
  }

  public trackById(index, asset: AssetSummary): string {
    return asset.id;
  }

  public availableAssetsAllDataUpdated(data: any): void {
    this.allAvailableAssets = data.length ? data : [];
  }

  public availableAssetsDataUpdated(data: any): void {
    this.currentAvailableAssets = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, asset: AssetSummary): void {
    // Put the assset in the list to display at the top
    if (selected) {
      this.selectedAssets.push(asset);
    } else {
      // Uncheck the room in the table when dismissed from the top
      const selection = this.allAvailableAssets.filter(selection => selection.id === asset.id);
      if (selection.length > 0) {
        selection[0].selected = false;
      }
      const index: number = this.selectedAssets.findIndex(x => x.id === asset.id);
      if (index !== -1) {
        this.selectedAssets.splice(index, 1);
      }
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    if (!selected) {
      this.selectedAssets = [];
    }
    for (let i = 0; i < this.allAvailableAssets.length; i++) {
      this.allAvailableAssets[i].selected = selected;
      // This checks to make sure it hasn't already been added
      if (selected) {
        const index: number = this.selectedAssets.findIndex(x => x.id === this.allAvailableAssets[i].id);
        if (index === -1) {
          this.selectedAssets.push(this.allAvailableAssets[i]);
        }
      }
    }
  }

  public selectAssetSummary(assetSearchResult: AssetSummary): void {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.ASSET_DETAILS,
      {'id': assetSearchResult.id}, true);
  }

  private refreshAssetsListRequired(): void {
    this.assetsList = [];
    this.populateAssetList();
  }
}
