import {Component, OnInit, ViewChild, ElementRef, OnDestroy} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {UserRequestManagementService} from './services/user-request-management.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {UserRequest} from './models/user-request.model';
import {UserRequestApiService} from './services/user-request-api.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../services/permission.service';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'app-user-request-management',
  templateUrl: './user-request-management.component.html',
})
export class UserRequestManagementComponent implements OnInit, OnDestroy {

  public canCreateNewUserRequest: boolean = false;
  public loadingUserRequests: boolean = false;

  @ViewChild('userRequestsWrapper', { static: true })
  public userRequestsWrapperComponent: LcDataWrapperComponent;
  @ViewChild('userRequestsWrapper', { read: ElementRef, static: true })
  public userRequestsWrapperElement: ElementRef;
  public userRequestsWrapperSettings: LcDataWrapperSettings = {
    id: 'userRequestsWrapper',
    title: 'User Requests',
    filterSettings: {
      fields: [
        'lastName',
        'firstName',
        'email',
        'createdDateFormatted',
        'supervisor',
        'primaryAccessManager',
        'expirationDateFormatted',
        'managedByNodeRef.name',
        'state'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'lastName', label: 'Last Name'},
        {name: 'firstName', label: 'First Name'},
        {name: 'email', label: 'Email'},
        {name: 'createdDateFormatForSort', label: 'Created'},
        {name: 'supervisor', label: this.userRequestManagementService.PARTICIPANT_SUPERVISOR},
        {name: 'primaryAccessManager', label: 'Primary Access Manager'},
        {name: 'expirationDateFormatForSort', label: 'Request Expiration'},
        {name: 'managedByNodeRef.name', label: 'Managed By'},
        {name: 'state', label: 'State'}
      ],
      sortDirection: '-',
      defaultSortField: 'createdDateFormatForSort'
    },
    exportSettings: {
      columns: [
        {
          header: 'Last Name',
          fieldName: 'lastName'
        },
        {
          header: 'First Name',
          fieldName: 'firstName'
        },
        {
          header: 'Email',
          fieldName: 'email'
        },
        {
          header: 'Created',
          fieldName: 'createdDateFormatForCsv'
        },
        {
          header: this.userRequestManagementService.PARTICIPANT_SUPERVISOR,
          fieldName: 'supervisor'
        },
        {
          header: 'Primary Access Manager',
          fieldName: 'primaryAccessManager'
        },
        {
          header: 'Request Expiration',
          fieldName: 'expirationDateFormatForCsv'
        },
        {
          header: 'Managed By',
          fieldName: 'managedByNodeRef.name'
        },
        {
          header: 'State',
          fieldName: 'state'
        }
      ],
      generateHeaders: true,
      fileName: 'userRequests',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    inputSelectorSettings: {
      selectLabel: 'State:',
      inputId: 'stateSelector',
      selectLabelClasses: 'bold ml-2 mr-1 pt-2',
      preSelectedValue: this.userRequestManagementService.clickedOnDashboardStat ? this.userRequestManagementService.clickedOnDashboardStatStatus : 'All'
    },
    showRefresh: true,
    showButtonGroup: true,
    showSelectInput: true
  };

  public requestState: string = 'All';
  public userRequestStateSelections: Array<string> = ['All',
    this.userRequestManagementService.PRESUBMITTAL_LABEL,
    this.userRequestManagementService.SUPERVISOR_FOR_REWORK_LABEL,
    this.userRequestManagementService.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL,
    this.userRequestManagementService.ACCESS_MANAGER_REVIEW_LABEL,
    this.userRequestManagementService.WITHDRAWN_FROM_CANDIDATE_LABEL,
    this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL,
    this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL,
    this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL,
    this.userRequestManagementService.ACTIVATED_LABEL,
    this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL,
    this.userRequestManagementService.CANCELLED_LABEL,
    this.userRequestManagementService.USER_DECLINED_LABEL];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.subscribeToTableRefresh();
    this.canCreateNewUserRequest = this.permissionService.checkElements(ElementConstants.USER_REQUEST_CREATE);
    this.requestState = this.userRequestManagementService.clickedOnDashboardStat ? this.userRequestManagementService.clickedOnDashboardStatStatus : 'All';
    this.userRequestManagementService.userRequestsWrapperComponent = this.userRequestsWrapperComponent;
    this.getUserRequests();
  }

  private subscribeToTableRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.userRequestManagementService.refreshUserRequestManagementTableData$,
      this.getUserRequests.bind(this));
  }

  public onStateChanged(state: string): void {
    this.requestState = state;
    this.getUserRequests();
  }

  public getUserRequests(): void {
    this.loadingUserRequests = true;
    if (this.userRequestManagementService.clickedOnDashboardStat) {
      this.requestState = this.userRequestManagementService.clickedOnDashboardStatStatus;
    }
    this.userRequestApiService.getUserRequests(this.requestState)
      .pipe(takeUntil(this.destroy$))
      .subscribe((userRequests: UserRequest[]) => {
        userRequests.forEach(userRequest => {
          userRequest = this.userRequestManagementService.formatDates(userRequest);
          userRequest.supervisor = this.getSupervisor(userRequest);
          userRequest.primaryAccessManager = '';
          if (userRequest.participants && userRequest.participants.length > 0) {
            for (let i = 0; i < userRequest.participants.length; i++) {
              if (userRequest.participants[i].participantType === this.userRequestManagementService.PARTICIPANT_PRIMARY_ACCESS_MANAGER) {
                userRequest.primaryAccessManager = userRequest.participants[i].userProfileRef.fullName;
                break;
              }
            }
          }
          return userRequests;
        });
        this.userRequestManagementService.userRequests = userRequests;
        this.userRequestsWrapperComponent.populateDataList(userRequests);
        this.loadingUserRequests = false;
        if (this.userRequestManagementService.clickedOnDashboardStat) {
          this.userRequestManagementService.clickedOnDashboardStat = false;
          this.userRequestManagementService.clickedOnDashboardStatStatus = null;
        }
      }, () => {
        this.loadingUserRequests = false;
        if (this.userRequestManagementService.clickedOnDashboardStat) {
          this.userRequestManagementService.clickedOnDashboardStat = false;
          this.userRequestManagementService.clickedOnDashboardStatStatus = null;
        }
      });
  }

  private getSupervisor(userRequest: UserRequest): string {
    let supervisor: string = '';
    if (userRequest && userRequest.participants && userRequest.participants.length > 0) {
      for (let i: number = 0; i < userRequest.participants.length; i++) {
        if (userRequest.participants[i].participantType === this.userRequestManagementService.PARTICIPANT_SUPERVISOR) {
          supervisor = userRequest.participants[i].userProfileRef.fullName;
          break;
        }
      }
    }
    return supervisor;
  }

  public requestsDataDisplayUpdated(data: any): void {
    this.userRequestManagementService.userRequests = data.length ? data : [];
  }

  public trackRequests(index: number, request: UserRequest): string {
    return request.id;
  }

  public goToNewRequestView(): void {
    this.userRequestManagementService.userRequest = new UserRequest();
    this.userRequestManagementService.userRequest.phoneNumbers[0] = {
      value: '',
      phoneNumberType: 'WORK'
    };
    this.navigationService.navigateTo(RouteConstants.ACCESS_USER_REQUEST);
  }

  public requestSelected(userRequest: UserRequest): void {
    this.userRequestManagementService.viewUserRequest(userRequest);
    this.navigationService.navigateTo(RouteConstants.ACCESS_USER_REQUEST);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
