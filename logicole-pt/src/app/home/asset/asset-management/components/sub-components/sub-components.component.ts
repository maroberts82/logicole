import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {Asset} from '../../models/asset.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {takeUntil, tap} from 'rxjs/operators';
import {AssetApiService} from '../../services/asset-api.service';
import {AssetService} from '../../services/asset.service';
import {PrimeComponent} from '../../models/prime-component.model';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-sub-components',
  templateUrl: './sub-components.component.html',
  styleUrls: []
})
export class SubComponentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCopy: Asset = new Asset();
  public subComponentsForPrime: Asset[] = [];
  public subComponentsNoPrime: Array<PrimeComponent> = [];
  public displaySubComponentsForPrime: Array<Asset> = [];
  public displaySubComponentsNoPrime: Array<Asset> = [];

  public canUpdateSubComponents: boolean;
  public isAllSelected: boolean = false;
  public isMultiSelectEnabled: boolean = false;
  public isMultiSelectNoPrimeEnabled: boolean = false;
  public isSubComponentAdding: boolean = false;
  public loadingSubComponentsForPrime: boolean = false;
  public loadingSubComponentsNoPrime: boolean = false;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  private addSubComponentsHeaderButton: LcHeaderButton = {
    text: 'Add',
    actionId: 'addSubComponents',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add Sub Components',
      placement: 'right',
      ariaLabel: 'Add Sub Components'
    }
  };

  private addSelectedSubComponentsHeaderButton: LcHeaderButton = {
    text: 'Add Selected',
    actionId: 'addSelectedSubComponents',
    icon: 'fas fa-plus',
    tooltipSettings: {
      text: 'Add Selected',
      placement: 'right',
      ariaLabel: 'Add Selected'
    }
  };

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private cancelMultiSelectHeaderNoPrimeButton: LcHeaderButton = {
    actionId: 'cancelMultiSelectNoPrime',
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

  private multiSelectHeaderNoPrimeButton: LcHeaderButton = {
    actionId: 'multiSelectNoPrime',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private removeSubComponentsHeaderButton: LcHeaderButton = {
    text: 'Remove',
    actionId: 'removeSubComponents',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Remove Sub Components',
      placement: 'right',
      ariaLabel: 'Remove Sub Components'
    }
  };

  private removeSelectedSubComponentsHeaderButton: LcHeaderButton = {
    text: 'Remove Selected',
    actionId: 'removeSelectedSubComponents',
    icon: 'fas fa-trash',
    tooltipSettings: {
      text: 'Remove selected',
      placement: 'right',
      ariaLabel: 'Remove selected SubComponents'
    }
  };

  @ViewChild('subComponentsForPrimeWrapper')
  public subComponentsForPrimeWrapperComponent: LcDataWrapperComponent;
  public subComponentsForPrimeWrapperSettings: LcDataWrapperSettings = {
    id: 'subComponentsForPrimeWrapper',
    title: 'Sub Components',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    headerButtons: [],
    isInnerObject: true,
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'assetType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.spaceRef.identifier', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.spaceRef.localName', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {name: 'isActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Type', fieldName: 'assetType'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Organization', fieldName: 'managedByNodeRef.name'},
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Room Number', fieldName: 'locationInformation.spaceRef.identifier'},
        {header: 'Room Name', fieldName: 'roomNameFormatted'},
        {header: 'Record Status', fieldName: 'isActiveFormatted'}
      ],
      fileName: 'SubComponents',
      generateHeaders: true,
      exportAsExcelCsv: true,
    }
  };

  @ViewChild('subComponentsNoPrimeWrapper')
  public subComponentsNoPrimeWrapperComponent: LcDataWrapperComponent;
  public subComponentsNoPrimeWrapperSettings: LcDataWrapperSettings = {
    id: 'subComponentsNoPrimeWrapper',
    title: 'Available Sub Components',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    headerButtons: [],
    isInnerObject: true,
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'assetType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.spaceRef.identifier', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'locationInformation.spaceRef.localName', label: 'Room Name', sortable: true, filterable: true, exportable: true},
      {name: 'isActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Type', fieldName: 'assetType'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Organization', fieldName: 'managedByNodeRef.name'},
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Room Number', fieldName: 'locationInformation.spaceRef.identifier'},
        {header: 'Room Name', fieldName: 'locationInformation.spaceRef.localName'},
        {header: 'Record Status', fieldName: 'isActiveFormatted'}
      ],
      fileName: 'Available Sub Components',
      generateHeaders: true,
      exportAsExcelCsv: true,
    }
  };

  public subComponentsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(public assetService: AssetService,
              private assetApiService: AssetApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.loadSubComponentsForPrime();

    if (this.permissionService.checkElements(this.editRpeElement)) {
      this.canUpdateSubComponents = true;
    }

    this.addHeaderButton(this.addSubComponentsHeaderButton);
    this.addHeaderButton(this.removeSubComponentsHeaderButton);

    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshSubComponents$,
      this.loadSubComponentsForPrime.bind(this));

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadSubComponentsForPrime() {
    this.loadingSubComponentsForPrime = true;
    let subComponentCount: number = 0;

    this.getSubComponentsForPrime().pipe(
      tap(_ => this.loadingSubComponentsForPrime = true),
      takeUntil(this.destroy$)
    )
      .subscribe((subComponents: Array<Asset>) => {
        this.subComponentsForPrime = subComponents;
        subComponentCount = subComponents.length;
        if (this.subComponentsForPrimeWrapperComponent) {
          this.subComponentsForPrimeWrapperComponent.populateDataList(this.subComponentsForPrime);
        }

        this.loadingSubComponentsForPrime = false;
      });
  }

  public loadSubComponentsNoPrime() {
    this.loadingSubComponentsNoPrime = true;
    let subComponentCount: number = 0;

    this.getSubComponentsNoPrime().pipe(
      tap(_ => this.loadingSubComponentsNoPrime = true),
      takeUntil(this.destroy$))
      .subscribe((subComponents: Array<Asset>) => {
        subComponentCount = subComponents.length;
        this.subComponentsNoPrime = subComponents;

        if (subComponentCount > 0) {
          this.subComponentsNoPrimeWrapperComponent.populateDataList(this.subComponentsNoPrime);
        }

        this.loadingSubComponentsNoPrime = false;
      });
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'addSubComponents') {
      this.onAddSubComponents();
    } else if (actionId === 'removeSubComponents') {
      this.onRemoveSubComponents();
    } else if (actionId === 'removeSelectedSubComponents') {
      this.onRemoveSelectedSubComponents();
    }
  }

  public onHeaderButtonNoPrimeClick(actionId: string): void {
    if (actionId === 'multiSelectNoPrime') {
      this.onMultiSelectNoPrime();
    } else if (actionId === 'cancelMultiSelectNoPrime') {
      this.onCancelMultiSelectNoPrime();
    } else if (actionId === 'addSelectedSubComponents') {
      this.onAddSelectedSubComponents();
    }
  }

  public onSelectAllSwitchClick(): void {
    this.subComponentsForPrime.forEach(sub => sub['selected'] = this.isAllSelected);
  }

  public onSelectAllNoPrimeSwitchClick(): void {
    this.subComponentsNoPrime.forEach(asset => asset['selected'] = this.isAllSelected);
  }

  public onSubComponentClick(selectedSubComponent: Asset): void {
    if (selectedSubComponent != null) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_DETAILS, {'id': selectedSubComponent.id}, false);
    }
  }

  public subComponentsDataUpdated(subComponents: Array<Asset>): void {
    this.displaySubComponentsForPrime = subComponents.length ? subComponents : [];
  }

  public subComponentsNoPrimeDataUpdated(subComponents: Array<Asset>): void {
    this.displaySubComponentsNoPrime = subComponents.length ? subComponents : [];
  }

  public trackSubComponents(index: number, subComponent: Asset) {
    return subComponent.id;
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateSubComponents) {
      this.subComponentsForPrimeWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  private addHeaderButtonNoPrime(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateSubComponents) {
      this.subComponentsNoPrimeWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  private getSelectedSubComponentsIdsForPrime(): string[] {
    return this.subComponentsForPrime.filter(subComponent => subComponent['selected']).map(subComponent => subComponent.id);
  }

  private getSelectedSubComponentsIdsNoPrime(): string[] {
    return this.subComponentsNoPrime.filter(subComponent => subComponent['selected']).map(subComponent => subComponent.id);
  }

  private getSubComponentsForPrime(): Observable<Array<PrimeComponent>> {
    return this.assetApiService.getSubComponentsForPrime(this.assetService.selectedAsset.id);
  }

  private getSubComponentsNoPrime(): Observable<Array<Asset>> {
    let primeId: string = '';

    if (!this.utilService.isNullOrEmpty(this.assetService.selectedAsset.parentAssetRef) && !this.utilService.isNullOrEmpty(this.assetService.selectedAsset.parentAssetRef.id)) {
      primeId = this.assetService.selectedAsset.parentAssetRef.id;
    }

    return this.assetApiService.getSubComponentsNoPrime(this.assetService.selectedAsset.id, this.assetService.selectedAsset.locationInformation.facilityRef.id, primeId);
  }

  private onAddSelectedSubComponents() {
    const subComponentIdList: Array<string> = this.getSelectedSubComponentsIdsNoPrime();

    if (subComponentIdList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Sub Components');
    } else {
      this.assetApiService.addSubComponents(this.assetService.selectedAsset.id, subComponentIdList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetRecord => {
          this.assetService.selectedAsset = assetRecord;
          this.isSubComponentAdding = false;
          this.isMultiSelectNoPrimeEnabled = !this.isMultiSelectNoPrimeEnabled;
          this.loadSubComponentsForPrime();
          this.notificationService.successMsg('Sub Component(s) added');
          this.removeHeaderButton(this.removeSubComponentsHeaderButton);
          this.addHeaderButton(this.addSubComponentsHeaderButton);
          this.addHeaderButton(this.removeSubComponentsHeaderButton);
        });
    }
  }

  private onAddSubComponents() {
    this.loadSubComponentsNoPrime();
    this.isMultiSelectNoPrimeEnabled = !this.isMultiSelectNoPrimeEnabled;
    this.isSubComponentAdding = true;
    this.removeHeaderButton(this.addSubComponentsHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButtonNoPrime(this.addSelectedSubComponentsHeaderButton);
    this.removeHeaderButtonNoPrime(this.cancelMultiSelectHeaderNoPrimeButton);
    this.addHeaderButtonNoPrime(this.addSelectedSubComponentsHeaderButton);
    this.addHeaderButtonNoPrime(this.cancelMultiSelectHeaderNoPrimeButton);
  }

  private onCancelMultiSelect(): void {
    this.isSubComponentAdding = false;
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.addSubComponentsHeaderButton);
    this.removeHeaderButton(this.removeSubComponentsHeaderButton);
    this.removeHeaderButton(this.removeSelectedSubComponentsHeaderButton);
    this.addHeaderButton(this.addSubComponentsHeaderButton);
    this.addHeaderButton(this.removeSubComponentsHeaderButton);
    this.unSelectAll();
  }

  private onCancelMultiSelectNoPrime(): void {
    this.isSubComponentAdding = false;
    this.isMultiSelectNoPrimeEnabled = !this.isMultiSelectNoPrimeEnabled;
    this.removeHeaderButtonNoPrime(this.cancelMultiSelectHeaderNoPrimeButton);
    this.removeHeaderButtonNoPrime(this.addSelectedSubComponentsHeaderButton);
    this.removeHeaderButton(this.removeSubComponentsHeaderButton);
    this.addHeaderButton(this.addSubComponentsHeaderButton);
    this.addHeaderButton(this.removeSubComponentsHeaderButton);
    this.unSelectAll();
    this.loadSubComponentsForPrime();
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.addSubComponentsHeaderButton);
    this.addHeaderButton(this.removeSubComponentsHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
  }

  private onMultiSelectNoPrime(): void {
    this.addHeaderButtonNoPrime(this.cancelMultiSelectHeaderNoPrimeButton);
    this.addHeaderButtonNoPrime(this.addSelectedSubComponentsHeaderButton);
    this.removeHeaderButtonNoPrime(this.addSubComponentsHeaderButton);
    this.removeHeaderButtonNoPrime(this.multiSelectHeaderNoPrimeButton);
  }

  private onRemoveSelectedSubComponents() {
    const subComponentIdList: Array<string> = this.getSelectedSubComponentsIdsForPrime();

    if (subComponentIdList.length === 0) {
      this.notificationService.infoMsg('Please select one or more Sub Components');
    } else {
      this.assetApiService.removeSubComponents(this.assetService.selectedAsset.id, subComponentIdList)
        .pipe(takeUntil(this.destroy$))
        .subscribe(assetRecord => {
          this.isSubComponentAdding = false;
          this.assetService.selectedAsset = assetRecord;
          this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
          this.notificationService.successMsg('Sub Component(s) removed');

          this.assetApiService.getSubComponentsForPrime(this.assetService.selectedAsset.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(subComponents => {
              this.subComponentsForPrime = subComponents;

              for (const subComponent of this.subComponentsForPrime) {
                subComponent['isActiveFormatted'] = subComponent.isActive ? 'Active' : 'Inactive';
                subComponent['roomNameFormatted'] = subComponent.locationInformation && subComponent.locationInformation.spaceRef ?
                  subComponent.locationInformation.spaceRef.identifier + ' - ' + subComponent.locationInformation.spaceRef.localName : '';
              }

              this.subComponentsForPrimeWrapperComponent.populateDataList(this.subComponentsForPrime);

              this.loadingSubComponentsForPrime = false;
            }, error => {
              this.loadingSubComponentsForPrime = false;
            });

          this.removeHeaderButton(this.removeSelectedSubComponentsHeaderButton);
          this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
          this.addHeaderButton(this.addSubComponentsHeaderButton);
          this.addHeaderButton(this.removeSubComponentsHeaderButton);
        });
    }
  }

  private onRemoveSubComponents() {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.removeHeaderButton(this.addSubComponentsHeaderButton);
    this.removeHeaderButton(this.removeSubComponentsHeaderButton);
    this.addHeaderButton(this.removeSelectedSubComponentsHeaderButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateSubComponents) {
      const headerButtons = this.subComponentsForPrimeWrapperSettings.headerButtons;
      const index: number = headerButtons.indexOf(lcHeaderButton);
      if (index !== -1) {
        headerButtons.splice(index, 1);
      }
    }
  }

  private removeHeaderButtonNoPrime(lcHeaderButton: LcHeaderButton): void {
    if (this.canUpdateSubComponents) {
      const headerButtons = this.subComponentsNoPrimeWrapperSettings.headerButtons;
      const index: number = headerButtons.indexOf(lcHeaderButton);
      if (index !== -1) {
        headerButtons.splice(index, 1);
      }
    }
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }
}
