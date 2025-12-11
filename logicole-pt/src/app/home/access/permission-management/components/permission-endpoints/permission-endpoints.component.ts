import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionApiService} from '../../services/permission-api.service';
import {UtilService} from '../../../../../services/util.service';
import {PermEndpoint} from '../../../../../models/perm-endpoint.model';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-permission-endpoints',
  templateUrl: './permission-endpoints.component.html'
})
export class PermissionEndpointsComponent implements OnInit, OnDestroy {

  @Input() public permission: PermissionDetailed;

  @ViewChild('messageBox', { static: true }) public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public newPermission: boolean;
  public isShowAllEndpoints: boolean = false;
  private allEndpoints: { selected: boolean, value: PermEndpoint }[] = [];
  public displayedEndpoints: { selected: boolean, value: PermEndpoint }[] = [];
  public endpointsNotFound: PermEndpoint[] = [];
  public endpointFilter: string = '';
  public editEndpoints: boolean = false;
  public noEndpoints: boolean;
  public isEndpointRefsFound: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService, private navigationService: StateNavigationService, private notificationService: NotificationService,
              private permissionService: PermissionApiService, private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.newPermission = this.permission.id === null || this.permission.id === '';
    this.loadData();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData(): void {
    this.permissionService.getEndpoints()
      .pipe(takeUntil(this.destroy$))
      .subscribe(endpoints => {
        if (!this.utilService.isArrayNullOrEmpty(this.permission.endpointRefs)) {
          this.isEndpointRefsFound = true;
        }

        this.allEndpoints = this.utilService.sortByName(endpoints, 'businessMethod').map(endpoint => {
          return {
            selected: false,
            value: endpoint
          };
        });
        this.showAllEndpoints();
        this.buildDisplayedEndpoints();
      });
  }

  public showSelectedEndpoints(): void {
    this.isShowAllEndpoints = false;
    this.buildDisplayedEndpoints();
  }

  public showAllEndpoints(): void {
    this.isShowAllEndpoints = true;
    this.buildDisplayedEndpoints();
  }

  public buildDisplayedEndpoints(): void {
    this.displayedEndpoints = [];

    if (this.isShowAllEndpoints) {
      this.displayedEndpoints = this.allEndpoints;
    } else {
      this.displayedEndpoints = this.allEndpoints.filter(endpointWrapper => endpointWrapper.selected);
    }

    if (this.endpointFilter) {
      this.displayedEndpoints = this.getFilteredEndpoints(this.displayedEndpoints);
    } else {
      this.noEndpoints = this.displayedEndpoints.length === 0;
    }
  }

  private getFilteredEndpoints(endpoints): { selected: boolean, value: PermEndpoint }[] {
    const filteredEndpoints = endpoints.filter(endpointWrapper => endpointWrapper.value.businessMethod.toUpperCase().includes(this.endpointFilter.toUpperCase()));
    this.noEndpoints = filteredEndpoints.length === 0;
    return filteredEndpoints;
  }

  public trackByEndpointId(index: number, endpointWrapper: any): any {
    return endpointWrapper.value.id;
  }

  public getSelectedEndpoints(): PermEndpoint[] {
    return this.allEndpoints.filter(wrappedEndpoint => wrappedEndpoint.selected)
      .map(wrappedEndpoint => wrappedEndpoint.value);
  }

  public editPermissionEndpoints(): void {
    this.editEndpoints = true;
    this.endpointsNotFound = [];

    if (this.isEndpointRefsFound) {
      this.permission.endpointRefs.forEach(endpoint => {
        const foundIndex = this.allEndpoints.findIndex(wrappedEndpoint => wrappedEndpoint.value.id === endpoint.id);
        if (foundIndex > -1) {
          this.allEndpoints[foundIndex].selected = true;
        } else {
          this.endpointsNotFound.push(endpoint);
        }
      });
    }
  }

  public checkForMissingEndpoints(): void {
    if (!this.utilService.isArrayNullOrEmpty(this.endpointsNotFound)) {
      this.messageBox.showDialog();
    } else {
      this.submitEndpoints();
    }
  }

  public confirmSave(value) {
    if (value === 'Yes') {
      this.submitEndpoints();
    }
  }

  public submitEndpoints(): void {
    const permissionUpdate: PermissionDetailed = this.utilService.deepCopy(this.permission);
    permissionUpdate.endpointRefs = this.allEndpoints.filter(endpoint => endpoint.selected).map(editEndpoint => editEndpoint.value);
    this.permissionService.savePermissionEndpoints(permissionUpdate)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.editEndpoints = false; }))
      .subscribe(permission => {
        this.permission = permission;
        this.notificationService.successMsg('Endpoints saved successfully.');
        this.loadData();
      });
  }

  public cancelEditEndpoints(): void {
    this.editEndpoints = false;
  }

  public getSaveConfirmationMessage(): string {
    let saveMsg: string = '<div>The following Endpoint(s) do not exist in the Endpoint collection and will be deleted from this Permission. ';
      saveMsg += 'Are you sure you want to proceed?</div></br>';

    this.endpointsNotFound.forEach((endpoint) => {
      saveMsg += '<div>' + endpoint.businessMethod + ' - id: ' + endpoint.id + '</div>';
    });

    return saveMsg;
  }

}
