import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {UserRequestManagementService} from '../../services/user-request-management.service';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {UserRequestParticipantDetails} from '../../models/user-request-participant-details.model';
import {UserRequestApiService} from '../../services/user-request-api.service';
import {NotificationService} from '../../../../../services/core';
import {MessageBoxConfiguration} from '@lc-app-models';
import {UserRequirement} from '../../../models/user-requirement.model';
import {LcUserRequestParticipantsMessageBoxComponent} from '../lc-user-request-participants-message-box/lc-user-request-participants-message-box.component';
import {UserRequestRequirementsService} from '../../services/user-request-requirements.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants} from '../../../../../constants';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-user-request-participants-list',
  templateUrl: './user-request-participants-list.component.html'
})
export class UserRequestParticipantsListComponent implements OnInit, OnDestroy {

  @Input() public currentUserIsThePrimaryAccessManager: boolean;

  @Output() public participantsListButtonClicked: EventEmitter<UserRequirement[]> = new EventEmitter();

  public participantListPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public participantToRemove: UserRequestParticipantDetails;

  @ViewChild('removeConfirmMessageBox', { static: true })
  public removeConfirmMessageBox: LcMessageBoxComponent;
  public removeConfirmMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public requirementsAddedByParticipant: UserRequirement[] = [];
  public canManageParticipants: boolean = false;

  @ViewChild('removeParticipantWhoAddedRequirementsMessageBox', { static: true })
  public removeParticipantWhoAddedRequirementsMessageBox: LcUserRequestParticipantsMessageBoxComponent;

  @ViewChild('participantListWrapper', { static: true })
  public participantListWrapperComponent: LcDataWrapperComponent;
  public participantListWrapperSettings: LcDataWrapperSettings = {
    id: 'participantListWrapper',
    title: 'Participants',
    titleIcon: 'fas fa-users',
    filterSettings: {
      fields: [
        'participantType',
        'fullName',
        'workPhoneNumber',
        'email',
        'isPrimaryAccessManagerAsString',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'participantType', label: 'Participant Type'},
        {name: 'isPrimaryAccessManagerAsString', label: 'Primary Access Manager'},
        {name: 'fullName', label: 'Name'},
        {name: 'workPhoneNumber', label: 'Phone'},
        {name: 'email', label: 'Email'},
      ],
      sortDirection: '',
      defaultSortField: 'participantType'
    },
    exportSettings: {
      columns: [
        {
          header: 'Participant Type',
          fieldName: 'participantType'
        },
        {
          header: 'Primary Access Manager',
          fieldName: 'isPrimaryAccessManagerAsString'
        },
        {
          header: 'Name',
          fieldName: 'fullName'
        },
        {
          header: 'Phone',
          fieldName: 'workPhoneNumber'
        },
        {
          header: 'Email',
          fieldName: 'email'
        },
      ],
      generateHeaders: true,
      fileName: 'participants',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 50
    },
    showRefresh: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private userRequestApiService: UserRequestApiService,
              public userRequestManagementService: UserRequestManagementService,
              public userRequestRequirementsService: UserRequestRequirementsService) { }

  public ngOnInit() {
    this.userRequestManagementService.participantListWrapperComponent = this.participantListWrapperComponent;
    this.canManageParticipants = this.permissionService.checkElements(ElementConstants.USER_REQUEST_MANAGE_PARTICIPANTS);
  }

  public trackByRecordId(index: number, record: any): string {
    return record._id;
  }

  public participantDetailsDataDisplayUpdated(data: any): void {
    this.userRequestManagementService.participantDetails = data.length ? data : [];
  }

  public removeParticipantConfirm(participant: UserRequestParticipantDetails): void {
    this.participantToRemove = participant;

    if (this.participantToRemove == null) {
      this.notificationService.errorMsg('No participant selected.');
      return;
    }

    this.requirementsAddedByParticipant = [];
    let participantHasAddedRequirements: boolean = false;
    if (this.userRequestManagementService.userRequest.requirements != null && this.userRequestManagementService.userRequest.requirements.length > 0) {
      for (const requirement of this.userRequestManagementService.userRequest.requirements) {
        if (requirement.requiringParty != null
          && requirement.requiringParty.userProfileRef.id === this.participantToRemove.appUserProfileRefId) {
          participantHasAddedRequirements = true;
          this.requirementsAddedByParticipant.push(requirement);
        }
      }
    }

    if (participantHasAddedRequirements) {
      this.removeParticipantWhoAddedRequirementsMessageBox.showDialog();
    } else {
      this.removeConfirmMessageBox.showDialog();
    }
  }

  public removeParticipant(buttonClickedValue: string): void {
    if (buttonClickedValue === 'Yes') {
      this.userRequestApiService.removeParticipant(this.userRequestManagementService.userRequest.id, this.participantToRemove.appUserProfileRefId)
        .pipe(takeUntil(this.destroy$))
        .subscribe((requirements: UserRequirement[]) => {
          for (let i = 0; i < this.userRequestManagementService.userRequest.participants.length; i++) {
            if (this.userRequestManagementService.userRequest.participants[i].userProfileRef.id === this.participantToRemove.appUserProfileRefId) {
              this.userRequestManagementService.userRequest.participants.splice(i, 1);
            }
          }
          this.participantsListButtonClicked.emit(requirements);
          this.userRequestManagementService.getParticipantDetails();
          this.participantToRemove = null;
          this.notificationService.successMsg('Participant successfully removed.');
          this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
          this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
          this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
        });
    }
  }

  public reassignRequirementsToPrimaryAccessManager(): void {
    this.userRequestApiService.reassignRequirementsToPrimaryAccessManager(this.userRequestManagementService.userRequest.id, this.participantToRemove.appUserProfileRefId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirements: UserRequirement[]) => {
        this.participantsListButtonClicked.emit(requirements);
        this.removeParticipant('Yes');
        this.notificationService.successMsg('Requirements successfully reassigned.');
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
      });
  }

  public deleteRequirementsAssignedToParticipant(): void {
    this.userRequestApiService.deleteRequirementsAssignedToParticipant(this.userRequestManagementService.userRequest.id, this.participantToRemove.appUserProfileRefId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((requirements: UserRequirement[]) => {
        this.participantsListButtonClicked.emit(requirements);
        this.removeParticipant('Yes');
        this.notificationService.successMsg('Requirements successfully removed.');
        this.userRequestManagementService.refreshUserRequestManagementTableData$.next(true);
        this.userRequestRequirementsService.determineIfAllRequirementsAreCompleted();
        this.userRequestRequirementsService.determineIfAllRequirementsAreVerified();
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
