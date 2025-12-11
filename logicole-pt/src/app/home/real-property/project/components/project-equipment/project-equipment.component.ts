import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {switchMap, takeUntil} from 'rxjs/operators';
import {ProjectService} from '../../../services/project.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {Project} from '../../models/project.model';
import {PermissionService} from '../../../../../services/permission.service';
import {AssetRef} from '../../../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../../../asset/asset-management/models/asset-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NomenclatureRef} from '../../../../asset/classification/nomenclature/models/nomenclature-ref.model';
import {FacilityRef} from '../../../models/facility-ref.model';

@Component({
  selector: 'lc-project-equipment',
  templateUrl: './project-equipment.component.html'
})
export class ProjectEquipmentComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Input() public newProject: boolean = false;
  @Input() public assetsCollapsed: boolean = false;

  public loadingAssets: boolean = false;
  public isAllSelected: boolean = false;
  public hasEditAssetsPermission = false;
  public assets: AssetSummary[] = [];
  public assetsList: AssetSummary[] = [];
  public currentAvailableAssets: AssetSummary[] = [];
  public allAvailableAssets: AssetSummary[] = [];
  public selectedAssets: AssetSummary[] = [];
  public canViewSelectedAssets: boolean = false;
  public editingAssets: boolean = false;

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

  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    }
    this.canViewSelectedAssets = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT);
    this.hasEditAssetsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ASSET_UPDATE);
    this.loadAssetList();
    this.projectUpdated$.next(true);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingAssets = value;
    this.projectService.editingChanged$.next(value);
  }

  public cancelEditAssets(): void {
    this.setEditing(false);
  }

  public editAssets() {
    this.setEditing(true);
    this.selectedAssets = [];
    this.loadAssets();
  }

  public loadAssetList() {
    this.populateAssetList();
  }

  private populateAssetList() {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.assetsList = [];
          if (this.project.assetRefList) {
            return this.projectService.getAssetsByIds(this.project.assetRefList);
          }
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(assets => {
        this.utilService.sortByName(assets, 'identifier').forEach(asset => {
          asset.id = asset.assetRef.id;
          asset.isAssetActiveFormatted = this.utilService.getActiveFormatted(asset.isActive);
          this.assetsList.push(new AssetSummary(<AssetSummary>asset));
        });
      });
  }

  public loadAssets(): void {
    this.loadingAssets = true;
    this.allAvailableAssets = [];
    this.projectService.getRpeAssetsByFacilityIds(this.project.facilityRefList)
      .pipe(takeUntil(this.destroy$))
      .subscribe(assets => {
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
          console.log(error);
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

   public saveAssets(): void {
    const listToSend: AssetRef[] = [];
    if (this.selectedAssets.length > 0) {
      for (let i = 0; i < this.selectedAssets.length; i++) {
        const ref: AssetRef = new AssetRef();
        ref.id = this.selectedAssets[i].id;
        ref.identifier = this.selectedAssets[i].identifier;
        ref.nomenclatureRef = new NomenclatureRef(this.selectedAssets[i].nomenclatureRef);
        ref.facilityRef = new FacilityRef(this.selectedAssets[i].facilityRef);
        listToSend.push(ref);
      }
    }
    this.projectService.saveProjectAssets(listToSend, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.assetsList = this.utilService.sortByName(this.selectedAssets, 'identifier');
        this.setEditing(false);
      });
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
    // Put the asset in the list to display at the top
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

  public selectAssetSummary(assets: AssetSummary): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS, {'id' : assets.assetRef.id}, true);
  }
}
