import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {UtilService} from '../../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '../../../../../../constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {Section} from '../../../models/section.model';
import {AssetSummary} from '../../../../../asset/asset-management/models/asset-summary.model';
import {AssetRef} from '../../../../../asset/asset-management/models/asset-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-section-assets',
  templateUrl: './section-assets.component.html',
  styles: []
})
export class SectionAssetsComponent implements OnInit, OnDestroy {
  @Input() public section: Section;

  @Input() public newSection: boolean = false;

  @Input() public assetsCollapsed: boolean = false;

  public collapsed: boolean = false;
  public loadingAssets: boolean = false;
  public isAllSelected: boolean = false;
  public hasEditAssetsPermission: boolean = false;
  public canViewSelectedAssets: boolean = false;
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
      {name: 'facilitySystemRef.description', label: 'Facility System', sortable: true, filterable: true, exportable: true},
      {name: 'facilitySubsystemRef.description', label: 'Facility Subsystem', sortable: true, filterable: true, exportable: true},
      {name: 'assemblyCategoryRef.description', label: 'Assembly Category', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'installDateFormatted', label: 'Installation Year', sortable: true, filterable: true, exportable: true},
      {name: 'isLinkedToBuildFormatted', label: 'Linked to SMS', sortable: true, filterable: true, exportable: true},
      {name: 'isAssetActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public availableAssetsPagingSelections: number[] = [10, 25, 50, 75, 100];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public utilService: UtilService,
              public sectionService: SectionService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private datePipe: DmlesDatePipe) {
    this.sectionService.editingAssets = false;
  }

  public ngOnInit() {
    this.canViewAssetDetails();
    this.hasEditAssetsPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_ASSETS_UPDATE);
    this.populateAssetList();
    this.subscribeToAssetsAfterUpdate();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewAssetDetails() {
    this.canViewSelectedAssets = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT);
  }

  public cancelEditAssets(): void {
    this.sectionService.editingAssets = false;
    this.sectionService.editingAnyComponent = false;
  }

  public editAssets() {
    this.sectionService.editingAssets = true;
    this.sectionService.editingAnyComponent = true;
    this.selectedAssets = [];
    this.loadAssets();
  }

  public populateAssetList() {
    if (this.sectionService.selectedSection.assetRefList) {
      this.sectionService.getAssetsByIds(this.sectionService.selectedSection.assetRefList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assets => {
          assets.forEach(value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier);
          assets.forEach(value => value.installDateFormatted = this.datePipe.transform(value.installDate));
          assets.forEach(value => value.isAssetActiveFormatted = this.utilService.getActiveFormatted(value.isActive));
          assets.forEach(value => value.isLinkedToSMSFormatted =
            this.utilService.isNullOrUndefined(value.isLinkedToSMSFormatted) ? 'No' : 'Yes');
          this.assetsList = this.utilService.sortByName(assets, 'identifier');
          if (this.availableAssetsTableWrapperComponent) {
            this.availableAssetsTableWrapperComponent.populateDataList(this.assetsList);
          }
        });
    }
  }

  public loadAssets(): void {
    this.loadingAssets = true;
    this.allAvailableAssets = [];
    this.sectionService.getRpeAssetsByFacilityAndSystem(this.sectionService.selectedSection.id, this.sectionService.selectedSection.facilityRef.id,
      this.sectionService.selectedSection.systemRef.id,
      this.sectionService.selectedSection.subsystemRef.id,
      this.sectionService.selectedSection.assemblyCategoryRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe( assets => {
          assets.forEach(value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier);
          this.allAvailableAssets = this.utilService.sortByName(assets, 'identifier');
          this.setSelectedAssets();
          for (let i = 0; i < this.allAvailableAssets.length; i++) {
            this.allAvailableAssets[i].installDateFormatted = this.datePipe.transform(this.allAvailableAssets[i].installDate);
            this.allAvailableAssets[i].isAssetActiveFormatted = this.utilService.getActiveFormatted(this.allAvailableAssets[i].isActive);
            this.allAvailableAssets[i].isLinkedToSMSFormatted =
              (this.utilService.isNullOrUndefined(this.allAvailableAssets[i].isLinkedToSMSFormatted) ? 'No' : 'Yes') ;
            this.allAvailableAssets[i].id = this.allAvailableAssets[i].assetRef.id;
            this.allAvailableAssets[i].selected = this.selectedAssets.filter(selection => selection.id === this.allAvailableAssets[i].assetRef.id).length > 0;
          }

          if (this.availableAssetsTableWrapperComponent) {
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
    for (let i = 0; i < this.assetsList.length; i++) {
      const asset: AssetSummary = new AssetSummary();
      asset.id = this.assetsList[i].assetRef.id;
      asset.assetRef.id = this.assetsList[i].assetRef.id;
      asset.identifier = this.assetsList[i].identifier;
      asset.nomenclatureRef.nomenclatureText = this.assetsList[i].nomenclatureRef.nomenclatureText;
      asset.facilityRef.name = this.assetsList[i].facilityRef.name;
      asset.facilitySystemRef.description = this.assetsList[i].facilitySystemRef.description;
      asset.facilitySubsystemRef.description = this.assetsList[i].facilitySubsystemRef.description;
      asset.assemblyCategoryRef.description = this.assetsList[i].assemblyCategoryRef.description;
      asset.otherLocation = this.assetsList[i].otherLocation;
      asset.installDateFormatted = this.assetsList[i].installDateFormatted;
      asset.isAssetActiveFormatted = this.assetsList[i].isAssetActiveFormatted;
      asset.isLinkedToSMSFormatted = this.assetsList[i].isLinkedToSMSFormatted;

      const index: number = this.selectedAssets.findIndex(x => x.id === asset.id);
      if (index === -1) {
        this.selectedAssets.push(asset);
      }
    }
  }

  public saveAssets(): void {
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
    this.sectionService.saveSectionAssets(listToSend)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.sectionService.editingAssets = false;
        this.sectionService.editingAnyComponent = false;
      });
    this.selectedAssets.forEach( value => value.identifier = this.utilService.isNullOrEmpty(value.identifier) ? '' : value.identifier );
    this.assetsList = this.utilService.sortByName(this.selectedAssets, 'identifier');
  }

  public trackById(index, asset: AssetSummary): string {
    return asset.id;
  }

  public availableAssetsAllDataUpdated(data: any): void {
    this.allAvailableAssets = data.length ? data : [];
  }

  public assetsListDataUpdated(data: any): void {
    this.assetsList = data.length ? data : [];
  }

  public availableAssetsDataUpdated(data: any): void {
    this.currentAvailableAssets = data.length ? data : [];
  }

  public onCheckboxChange(selected: boolean, asset: AssetSummary): void {
    if (selected) {
      this.selectedAssets.push(asset);
    } else {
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

  public subscribeToAssetsAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.sectionService.refreshAssetListRequired$,
      this.populateAssetList.bind(this)
    );
  }

}
