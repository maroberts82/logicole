import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {finalize, takeUntil} from 'rxjs/operators';
import {FeatureFlag, PermissionDetailed, PermissionRef} from '@lc-app-models';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';

type FeaturePermission = PermissionDetailed & {isChecked: boolean};

@Component({
  selector: 'lc-feature-flag-permissions',
  templateUrl: './feature-flag-permissions.component.html'
})
export class FeatureFlagPermissionsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public featureFlag: FeatureFlag;
  @Input() public isEditable: boolean;

  @Output() public editing = new EventEmitter<boolean>();
  @Output() public selectionsChanged = new EventEmitter<PermissionRef[]>();

  @ViewChild('availablePermissionsTableWrapper', {static: false}) private availablePermissionsTableWrapper: LcDataWrapperComponent;

  public readonly LABEL: string = 'Permissions';

  private allPermissions: FeaturePermission[] = [];
  public currentPermissions: FeaturePermission[] = [];
  public selectedPermissions: FeaturePermission[] = [];
  public isLoadingPermissions: boolean = false;
  public isAllPermissionsSelected: boolean = false;
  public isSelectingPermissions: boolean = false;

  public availablePermissionsTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availablePermissionsTableWrapper',
    title: 'All Permissions',
    dataFields: [
      {name: 'name', label: 'Permission Name', sortable: true, filterable: true, exportable: false},
      {name: 'description', label: 'Permission Description', sortable: true, filterable: true, exportable: false},
      {name: 'functionalArea', label: 'Functional Area', sortable: true, filterable: true, exportable: false}
    ],
    showRefresh: true,
    showExport: false,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: false
  };

  public availablePagingSelections: number[] = [10, 25, 50, 75, 100];

  constructor(private systemFeatureFlagService: SystemFeatureFlagService,
              private permissionService: PermissionApiService) { }

  public ngOnInit(): void {
    this.loadPermissions();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public allDataUpdated(data: FeaturePermission[]): void {
    this.allPermissions = data.length ? data : [];
  }

  public currentDataUpdated(data: FeaturePermission[]): void {
    this.currentPermissions = data.length ? data : [];
  }

  public onSelect() {
    this.isSelectingPermissions = true;
    this.editing.emit(this.isSelectingPermissions);
    this.availablePermissionsTableWrapper.populateDataList(this.allPermissions);
  }

  public onCancel() {
    this.selectedPermissions = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.permissionRefList, this.allPermissions);
    this.isSelectingPermissions = false;
    this.editing.emit(this.isSelectingPermissions);
  }

  public onClose() {
    this.isSelectingPermissions = false;
    this.editing.emit(this.isSelectingPermissions);
    this.emitSelected(this.selectedPermissions);
  }

  public trackById(index, permission: FeaturePermission): string {
    return permission.id;
  }

  public loadPermissions() {
    this.isLoadingPermissions = true;
    this.permissionService.getFullPermissions()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingPermissions = false)
      )
      .subscribe((permissions: Array<PermissionDetailed>) => {
        this.allPermissions = permissions.map(permission => ({...permission, isChecked: false}));
        this.selectedPermissions = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.permissionRefList, this.allPermissions);
        this.emitSelected(this.selectedPermissions);
      });
  }

  private emitSelected(permissions: FeaturePermission[]){
    this.selectionsChanged.emit(
      permissions.map(permission => {
        return {id: permission.id, name: permission.name, hashValue: null};
      })
    );
  }

  public onCheckboxChange(isChecked: boolean, permission: FeaturePermission): void {
    this.systemFeatureFlagService.onCheckboxChange(isChecked, permission, this.selectedPermissions, this.allPermissions);
  }

  public onToggleAllCheckboxes(selected: boolean): void {
    this.selectedPermissions = this.systemFeatureFlagService.onToggleAllCheckboxes(selected, this.allPermissions);
  }

}
