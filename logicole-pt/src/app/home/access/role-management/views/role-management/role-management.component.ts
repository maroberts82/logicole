import {AfterContentChecked, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Role} from '@lc-app-models';
import {RoleApiService} from '../../services/role-api.service';
import {RoleSelectionService} from '../../services/role-selection.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'app-role-management',
  templateUrl: './role-management.component.html'
})
export class RoleManagementComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public displayData: Role[];
  public canAddRole: boolean = false;

  @ViewChild('roleWrapper', {static: true})
  public roleWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'roleWrapper',
    title: 'Roles',
    headerButtons: [],
    dataFields: [
      {label: 'Name', name: 'name', filterable: true, sortable: true},
      {label: 'Description', name: 'description', filterable: true, sortable: true},
      {label: 'Functional Area', name: 'functionalArea', filterable: true, sortable: true},
      {label: 'Enabled', name: 'isActive', filterable: true, sortable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Functional Area', fieldName: 'functionalArea'},
        {header: 'Enabled', fieldName: 'isActive'}
      ],
      generateHeaders: true,
      fileName: 'LogiColeRoles',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 100
    }
  };

  public rowData: Role[] = [];

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private roleApiService: RoleApiService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private roleSelectionService: RoleSelectionService) {
  }

  public ngOnInit(): void {
    if (this.permissionService.checkElements(ElementConstants.ROLE_MANAGEMENT_ADD_ROLE)){
      this.canAddRole = true;
    }
    this.subscribeToRefresh();
    this.loadRoles();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadRoles(): void {
    this.isLoading = true;
    this.rowData = [];
    this.roleApiService.getAllRoles()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
      this.rowData = responseData;
      this.roleWrapper.populateDataList(this.rowData);
    });
  }

  public goToNewRole(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESS_NEW_ROLE);
  }

  public goToRowDetails(role): void {
    this.roleSelectionService.selectedRole = role;
    this.navigationService.navigateToState(RouteConstants.ACCESS_ROLE_DETAILS);
  }

  public trackById(index: number, role: Role): string {
    return role.id;
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.roleApiService.roleData$,
      this.loadRoles.bind(this));
  }

}
