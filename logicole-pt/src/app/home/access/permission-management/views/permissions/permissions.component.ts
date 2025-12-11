import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {PermissionDetailed} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionSelectionService} from '../../services/permission-selection.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-permissions',
  templateUrl: './permissions.component.html'
})
export class PermissionsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoading: boolean;
  public permissions: PermissionDetailed[] = [];

  @ViewChild('permissionWrapper', {static: true})
  public permissionWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'permissionWrapper',
    title: 'Permissions',
    headerButtons: [],
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
      {label: 'Functional Area', name: 'functionalArea', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'functionalArea', label: 'Functional Area'},
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {
          header: 'Name',
          fieldName: 'name'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'FunctionalArea',
          fieldName: 'functionalArea'
        }
      ],
      generateHeaders: true,
      fileName: 'permissions',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  private refreshCacheHeaderButton: LcHeaderButton = {
    actionId: 'refreshCache',
    text: '',
    icon: 'fas fa-database',
    tooltipSettings: {
      text: 'Refresh Permissions Cache',
      placement: 'right',
      ariaLabel: 'Refresh Cache'
    }
  };

  constructor(private navigationService: StateNavigationService,
              private permissionApi: PermissionApiService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionSelectionService: PermissionSelectionService) {
  }

  public ngOnInit(): void {
    this.loadPermissions();
    this.addHeaderButton(this.refreshCacheHeaderButton);
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToPermissionDetails(permission: PermissionDetailed) {
    this.permissionSelectionService.permission = permission;
    this.navigationService.navigateToState(RouteConstants.ACCESS_PERMISSION_DETAILS);
  }

  public goToNewPermission(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESS_NEW_PERMISSION);
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'refreshCache') {
      this.refreshCache();
    }
  }

  public onRefreshClick() {
    this.loadPermissions();
  }

  public dataDisplayUpdated(data: PermissionDetailed[]): void {
    if (data && data.length > 0) {
      this.permissions = data || [];
    }
  }

  public trackPermissions(index: number, permission: PermissionDetailed) {
    return permission.id;
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.wrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private loadPermissions(): void {
    this.isLoading = true;
    const subscription = this.permissionApi.getFullPermissions()
      .pipe(takeUntil(this.destroy$))
      .subscribe((response: Array<PermissionDetailed>) => {
        this.permissions = response;
        this.populateDataWrapper();
      });
    subscription.add(() => this.isLoading = false);
  }

  private populateDataWrapper() {
    this.permissionWrapperComponent.populateDataList(this.permissions);
  }

  private refreshCache() {
    this.permissionApi.refreshEndpointCache()
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.notificationService.successMsg('Permission Cache Refreshed');
      });
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.permissionApi.permissionData$,
      this.loadPermissions.bind(this));
  }

}
