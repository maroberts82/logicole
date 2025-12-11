import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FeatureFlag, Role, RoleRef} from '@lc-app-models';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {finalize, takeUntil} from 'rxjs/operators';
import {RoleApiService} from '../../../../access/role-management/services/role-api.service';
import {Subject} from 'rxjs';

type FeatureRole = Role & {isChecked: boolean};

@Component({
  selector: 'lc-feature-flag-roles',
  templateUrl: './feature-flag-roles.component.html'
})
export class FeatureFlagRolesComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public featureFlag: FeatureFlag;
  @Input() public isEditable: boolean;

  @Output() public editing = new EventEmitter<boolean>();
  @Output() public selectionsChanged = new EventEmitter<RoleRef[]>();

  @ViewChild('availableRolesTableWrapper', {static: false}) private availableRolesTableWrapper: LcDataWrapperComponent;

  public readonly LABEL: string = 'Roles';

  private allRoles: FeatureRole[] = [];
  public currentRoles: FeatureRole[] = [];
  public selectedRoles: FeatureRole[] = [];
  public isLoadingRoles: boolean = false;
  public isAllRolesSelected: boolean = false;
  public isSelectingRoles: boolean = false;

  public availableRolesTableWrapperSettings: LcDataWrapperSettings = {
    id: 'availableRolesTableWrapper',
    title: 'All Roles',
    dataFields: [
      {name: 'name', label: 'Role Name', sortable: true, filterable: true, exportable: false},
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
              private roleService: RoleApiService) { }

  public ngOnInit(): void {
    this.loadRoles();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadRoles() {
    this.isLoadingRoles = true;
    this.roleService.getAllRoles()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingRoles = false)
      )
      .subscribe((roles: Array<Role>) => {
        this.allRoles = roles.map(role => ({...role, isChecked: false}));
        this.selectedRoles = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.roleRefList, this.allRoles);
        this.emitSelected(this.selectedRoles);
      });
  }

  private emitSelected(roles: FeatureRole[]){
    this.selectionsChanged.emit(
      roles.map(role => {
        return {id: role.id, name: role.name};
      })
    );
  }

  public allDataUpdated(data: FeatureRole[]): void {
    this.allRoles = data.length ? data : [];
  }

  public currentDataUpdated(data: FeatureRole[]): void {
    this.currentRoles = data.length ? data : [];
  }

  public trackById(index, role: FeatureRole): string {
    return role.id;
  }

  public onSelect() {
    this.isSelectingRoles = true;
    this.editing.emit(this.isSelectingRoles);
    this.availableRolesTableWrapper.populateDataList(this.allRoles);
  }

  public onCancel() {
    this.selectedRoles = this.systemFeatureFlagService.getSelectedRecords(this.featureFlag.roleRefList, this.allRoles);
    this.isSelectingRoles = false;
    this.editing.emit(this.isSelectingRoles);
  }

  public onClose() {
    this.isSelectingRoles = false;
    this.editing.emit(this.isSelectingRoles);
    this.emitSelected(this.selectedRoles);
  }

  public onToggleAllCheckboxes(selected: boolean): void {
    this.selectedRoles = this.systemFeatureFlagService.onToggleAllCheckboxes(selected, this.allRoles);
  }

  public onCheckboxChange(isChecked: boolean, role: FeatureRole): void {
    this.systemFeatureFlagService.onCheckboxChange(isChecked, role, this.selectedRoles, this.allRoles);
  }
}
