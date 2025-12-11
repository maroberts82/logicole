import {AfterContentChecked, Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {LoggerService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {ProfileStatusConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {LcDataWrapperComponent} from '../../../../../common-components/lc-data-wrapper/lc-data-wrapper.component';
import {UserProfile} from '../../../../../models/user-profile.model';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {ProfileManagementService} from '../../services/profile-management.service';
import {InvitationApiService} from '../../services/invitation-api.service';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {UtilService} from '../../../../../services/util.service';
import {InputConfiguration} from '../../../../../models/input-configuration.model';

@Component({
  selector: 'app-profile-management',
  templateUrl: './profile-management.component.html',
})
export class ProfileManagementComponent implements OnInit, AfterContentChecked {

  @ViewChild('individualInvitationsWrapper', { static: true })
  public individualInvitationsWrapperComponent: LcDataWrapperComponent;
  public isLoadingGroupInvite: boolean = false;
  public isLoadingUserProfiles: boolean = false;
  public isLoadingInvitations: boolean = false;

  public individualInvitationsWrapperSettings: LcDataWrapperSettings = {
    id: 'individualInvitationsWrapper',
    title: 'Individual Invitations',
    filterSettings: {
      fields: [
        'profileName',
        'lastName',
        'firstName',
        'email',
        'managedByNodeRefName',
        'invitationSentDateFormatted',
        'invitationStatus',
        'invitationExpired'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'profileName', label: 'Profile Name'},
        {name: 'lastName', label: 'Last Name'},
        {name: 'firstName', label: 'First Name'},
        {name: 'email', label: 'Email'},
        {name: 'managedByNodeRefName', label: 'Managed By'},
        {name: 'invitationSentDateFormatForSort', label: 'Date Sent'},
        {name: 'invitationStatus', label: 'Status'},
        {name: 'invitationExpired', label: 'Expired'}
      ],
      sortDirection: '-',
      defaultSortField: 'invitationSentDateFormatForSort'
    },
    exportSettings: {
      columns: [
        {
          header: 'Profile Name',
          fieldName: 'profileName'
        },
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
          header: 'Managed By',
          fieldName: 'managedByNodeRefName'
        },
        {
          header: 'Date Sent',
          fieldName: 'invitationSentDateFormatForCsv'
        },
        {
          header: 'Status',
          fieldName: 'invitationStatus'
        },
        {
          header: 'Expired',
          fieldName: 'invitationExpired'
        }
      ],
      generateHeaders: true,
      fileName: 'individualInvitations',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };
  public individualInvitations: UserProfile[] = [];

  @ViewChild('groupInvitationsWrapper', { static: true })
  public groupInvitationsWrapperComponent: LcDataWrapperComponent;
  public groupInvitationsWrapperSettings: LcDataWrapperSettings = {
    id: 'groupInvitationsWrapper',
    title: 'Group Invitations',
    filterSettings: {
      fields: [
        'name',
        'expirationDateFormatted',
        'profileExpDateFormatted',
        'reason',
        'pendingCount',
        'activeCount',
        'deniedCount'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Invitation Name'},
        {name: 'expirationDate', label: 'Invitation Expiration'},
        {name: 'profileExpDate', label: 'Profile Expiration'},
        {name: 'reason', label: 'Reason'},
        {name: 'pendingCount', label: 'Pending Count'},
        {name: 'activeCount', label: 'Active Count'},
        {name: 'deniedCount', label: 'Declined Count'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {
          header: 'Invitation Name',
          fieldName: 'name'
        },
        {
          header: 'Invitation Expiration',
          fieldName: 'expirationDateFormatForCsv'
        },
        {
          header: 'Profile Expiration',
          fieldName: 'profileExpDateFormatForCsv'
        },
        {
          header: 'Reason',
          fieldName: 'reason'
        },
        {
          header: 'Pending Count',
          fieldName: 'pendingCount'
        },
        {
          header: 'Active Count',
          fieldName: 'activeCount'
        },
        {
          header: 'Declined Count',
          fieldName: 'deniedCount'
        }
      ],
      generateHeaders: true,
      fileName: 'groupInvitations',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };
  public groupInvitations: GroupInvitation[] = [];

  @ViewChild('profilesWrapper', { static: true })
  public profilesWrapperComponent: LcDataWrapperComponent;
  @ViewChild('profilesWrapper', { read: ElementRef, static: true })
  public profilesWrapperElement: ElementRef;
  public profilesWrapperSettings: LcDataWrapperSettings = {
    id: 'profilesWrapper',
    title: 'User Profiles',
    filterSettings: {
      fields: [
        'profileName',
        'lastName',
        'firstName',
        'email',
        'managedByNodeRefName',
        'lastLoginDateFormatted',
        'profileExpirationDate',
        'userProfileStatus'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'profileName', label: 'Profile Name'},
        {name: 'lastName', label: 'Last Name'},
        {name: 'firstName', label: 'First Name'},
        {name: 'email', label: 'Email'},
        {name: 'managedByNodeRefName', label: 'Managed By'},
        {name: 'lastLoginDateFormatForSort', label: 'Last Login'},
        {name: 'profileExpirationDate', label: 'Expiration'},
        {name: 'userProfileStatus', label: 'Status'}
      ],
      sortDirection: '-',
      defaultSortField: 'lastLoginDateFormatForSort'
    },
    exportSettings: {
      columns: [
        {
          header: 'Profile Name',
          fieldName: 'profileName'
        },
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
          header: 'Managed By',
          fieldName: 'managedByNodeRefName'
        },
        {
          header: 'Last Login',
          fieldName: 'lastLoginDateFormatForCsv'
        },
        {
          header: 'Expiration',
          fieldName: 'profileExpirationDateFormatForCsv'
        },
        {
          header: 'Status',
          fieldName: 'userProfileStatus'
        }
      ],
      generateHeaders: true,
      fileName: 'userProfiles',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    inputSelectorSettings: {
      selectLabel: 'Managed:',
      inputId: 'managedBySelector',
      selectLabelClasses: 'bold ml-2 mr-1 pt-2',
      preSelectedValue: this.userProfileManagementService.scrollToUserProfilesTable ? this.userProfileManagementService.scrollToUserProfilesTableManagedBy : 'Here'
    },
    buttonGroupSettings: {
      buttonGroupId: 'profileStatusGroup',
      containerClasses: ' mt-1 mb-1',
      buttonIdPrefix: 'profileStatusButton',
      buttonGroupLabel: 'Profile statuses',
      buttonGroupTitle: 'Click one or more Profile Statuses to filter the User Profiles table.',
      preSelectedButtons: this.userProfileManagementService.scrollToUserProfilesTable ? [this.userProfileManagementService.scrollToUserProfilesTableStatus] : []
    },
    showRefresh: true,
    showButtonGroup: true,
    showSelectInput: true
  };
  public profiles: any[] = [];

  private userStatus: string = null;
  private managedBy: string = null;

  public buttonAriaLabel = 'Click to show/hide {status} profiles in the User Profiles table';
  public managedSelections: Array<string> = ['All', 'Here', 'Above', 'Below'];
  public statusSelections: Array<InputConfiguration> = [
    {
      name: this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_ACTIVE),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_ACTIVE))
    },
    {
      name: this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_INACTIVE),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_INACTIVE))
    },
    {
      name: this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_LOCKED),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_LOCKED))
    },
    {
      name: this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_RELOCKED),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_RELOCKED))
    },
    {
      name: this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_EXPIRED),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(ProfileStatusConstants.STATUS_EXPIRED))
    },
    {
      name: 'Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days',
      title: 'Click to show/hide Active Profiles Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days in the User Profiles table'
    }
  ];

  constructor(private logger: LoggerService, private userProfileManagementService: ProfileManagementService,
              private profileApiService: ProfileApiService, private navigationService: StateNavigationService,
              private invitationApiService: InvitationApiService, private dmlesTitleCase: DmlesTitleCasePipe,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.managedBy = this.userProfileManagementService.scrollToUserProfilesTable ? this.userProfileManagementService.scrollToUserProfilesTableManagedBy : 'Here';
    this.loadData();
  }

  public ngAfterContentChecked(): void {
    if (this.userProfileManagementService.refresh || this.userProfileManagementService.reloadProfileManagementComponent) {
      this.userProfileManagementService.refresh = false;
      this.userProfileManagementService.reloadProfileManagementComponent = false;
      this.loadData();
    }
  }

  private loadData(): void {
    this.loadPendingUserProfiles();
    this.loadGroupInvitations();
    this.loadApprovedUserProfiles();
  }

  public loadPendingUserProfiles(): void {
    this.isLoadingInvitations = true;
    this.profileApiService.getPendingUserProfiles().subscribe(profiles => {
      this.individualInvitations = profiles;
      this.individualInvitationsWrapperComponent.populateDataList(this.individualInvitations);
      this.isLoadingInvitations = false;
    });
  }

  public loadGroupInvitations(): void {
    this.isLoadingGroupInvite = true;
    this.invitationApiService.getAllGroupInvitations().subscribe(groupInvitations => {
      this.groupInvitations = groupInvitations;
      this.groupInvitationsWrapperComponent.populateDataList(this.groupInvitations);
      this.isLoadingGroupInvite = false;
    });
  }

  public loadApprovedUserProfiles(): void {
    this.isLoadingUserProfiles = true;
    if (this.userProfileManagementService.scrollToUserProfilesTable) {
      this.managedBy = this.userProfileManagementService.scrollToUserProfilesTableManagedBy;
      this.userStatus = this.userProfileManagementService.scrollToUserProfilesTableStatus;
    }
    this.profileApiService.getApprovedUserProfiles(this.userStatus, this.managedBy).subscribe(profiles => {
      this.profiles = profiles;
      this.profilesWrapperComponent.populateDataList(this.profiles);
      this.isLoadingUserProfiles = false;
      if (this.userProfileManagementService.scrollToUserProfilesTable) {
        this.scrollToUserProfilesTableAndSetFilters();
      }
    }, () => {
      this.userProfileManagementService.scrollToUserProfilesTable = false;
      this.userProfileManagementService.scrollToUserProfilesTableManagedBy = null;
      this.userProfileManagementService.scrollToUserProfilesTableStatus = null;
    });
  }

  public individualInvitationSelected(userProfile: UserProfile): void {
    this.userProfileManagementService.viewUserProfile(userProfile);
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE);
  }

  public groupInvitationSelected(groupInvitation: GroupInvitation): void {
    this.userProfileManagementService.viewGroupInvitation(groupInvitation);
    this.navigationService.navigateTo(RouteConstants.ACCESS_GROUP_INVITATION);
  }

  public profileSelected(userProfile: UserProfile): void {
    this.userProfileManagementService.viewUserProfile(userProfile);
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE);
  }

  public goToNewInvitationView(): void {
    this.userProfileManagementService.startNewInvitation();
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION);
  }

  public goToNewGroupInvitationView(): void {
    this.userProfileManagementService.startNewGroupInvitation();
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION);
  }

  public individualInvitationsDataDisplayUpdated(data: any): void {
    this.individualInvitations = data.length ? data : [];
  }

  public trackIndividualInvitation(index: number, profile: UserProfile) {
    return profile.id;
  }

  public groupInvitationsDataDisplayUpdated(data: any): void {
    this.groupInvitations = data.length ? data : [];
  }

  public trackGroupInvitation(index: number, invitation: GroupInvitation) {
    return invitation.id;
  }

  public profilesDataDisplayUpdated(data: any): void {
    this.profiles = data.length ? data : [];
  }

  public trackProfiles(index: number, profile: UserProfile) {
    return profile.id;
  }

  public onManagedByChanged(managedBy: string) {
    this.managedBy = managedBy;
    this.loadApprovedUserProfiles();
  }

  public onStatusChange(statuses: Array<string>) {
    if (statuses.length > 0) {
      this.userStatus = this.utilService.convertListToCsv(statuses);
    } else {
      this.userStatus = null;
    }
    this.loadApprovedUserProfiles();
  }

  private scrollToUserProfilesTableAndSetFilters() {
    setTimeout(() => {
      this.profilesWrapperElement.nativeElement.scrollIntoView({ behavior: 'smooth' });
      this.userProfileManagementService.scrollToUserProfilesTable = false;
      this.userProfileManagementService.scrollToUserProfilesTableManagedBy = null;
      this.userProfileManagementService.scrollToUserProfilesTableStatus = null;
    }, 1000);
  }
}
