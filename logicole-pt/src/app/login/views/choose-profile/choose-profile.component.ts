import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';

import {
  LoggerService,
  LoginService,
  NotificationService,
  ProfileApiService,
  StateNavigationService
} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {UserProfile} from '@lc-app-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ProfileFlattened} from '../../models/profile-flattened';
import {Subject} from 'rxjs';

@Component({
  selector: 'app-choose-profile',
  templateUrl: './choose-profile.component.html',
})
export class ChooseProfileComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public activeProfilesFlattened: Array<ProfileFlattened> = [];
  public inactiveProfilesFlattened: Array<ProfileFlattened> = [];
  public isProfileDataLoading: boolean = false;

  @ViewChild('activeProfilesWrapper', { static: true })
  public activeProfilesWrapper: LcDataWrapperComponent;

  @ViewChild('inactiveProfilesWrapper', { static: true })
  public inactiveProfilesWrapper: LcDataWrapperComponent;

  public activeProfilesWrapperSettings: LcDataWrapperSettings = {
    id: 'activeProfilesWrapper',
    title: 'Active Profiles',
    filterSettings: {
      fields: [
        'profileName',
        'managedByNodeRefName',
        'lastLoginDate',
        'profileExpirationDate'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'profileName', label: 'Profile Name'},
        {name: 'managedByNodeRefName', label: 'Managed By'},
        {name: 'lastLoginDate', label: 'Last Login'},
        {name: 'profileExpirationDate', label: 'Expiration'}
      ],
      sortDirection: '',
      defaultSortField: 'profileName'
    },
    exportSettings: null,
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  public inactiveProfilesWrapperSettings: LcDataWrapperSettings = {
    id: 'inactiveProfilesWrapper',
    title: 'Inactive Profiles',
    filterSettings: {
      fields: [
        'profileName',
        'managedByNodeRefName',
        'lastLoginDate',
        'profileExpirationDate',
        'userProfileStatus'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'profileName', label: 'Profile Name'},
        {name: 'managedByNodeRefName', label: 'Managed By'},
        {name: 'lastLoginDate', label: 'Last Login'},
        {name: 'profileExpirationDate', label: 'Expiration'},
        {name: 'userProfileStatus', label: 'Status'}
      ],
      sortDirection: '',
      defaultSortField: 'profileName'
    },
    exportSettings: null,
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };

  constructor(
    public loginService: LoginService,
    private logger: LoggerService,
    private profileApiService: ProfileApiService,
    private notificationService: NotificationService,
    private navigationService: StateNavigationService
  ) {
  }

  public ngOnInit() {
    if (this.loginService.getCurrentUser()) {
      this.loadProfiles();
    } else {
      this.goToLogin();
    }
  }

  private loadProfiles() {
    this.isProfileDataLoading = true;

    const pkiDn: string = this.loginService.getCurrentUser().profile.pkiDn;
    this.profileApiService.getUserProfilesByPkiDn(pkiDn).pipe(
      finalize(() => {
        this.isProfileDataLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe(
      data => {
        this.addFlattenedProfiles(data);
      }
    );
  }

  private addFlattenedProfiles(profilesToAdd: Array<UserProfile>) {
    this.activeProfilesFlattened = [];
    this.inactiveProfilesFlattened = [];

    profilesToAdd.forEach(activeProfile => {
      const flattenedProfile: ProfileFlattened = new ProfileFlattened();
      flattenedProfile.id = activeProfile.id;
      flattenedProfile.profileName = activeProfile.profileName;
      flattenedProfile.managedByNodeRefName = activeProfile.managedByNodeRef.name;
      flattenedProfile.lastLoginDate = activeProfile.lastLoginDate;
      flattenedProfile.profileExpirationDate = activeProfile.profileExpirationDate;
      flattenedProfile.userProfileStatus = activeProfile.userProfileStatus;
      if (activeProfile.userProfileStatus && activeProfile.userProfileStatus === 'ACTIVE') {
        this.activeProfilesFlattened.push(flattenedProfile);
        this.activeProfilesWrapper.populateDataList(this.activeProfilesFlattened);
      } else {
        this.inactiveProfilesFlattened.push(flattenedProfile);
        this.inactiveProfilesWrapper.populateDataList(this.inactiveProfilesFlattened);
      }
    });
  }

  public selectProfile(selectedProfile: ProfileFlattened) {
    if (selectedProfile.userProfileStatus.toUpperCase() === 'ACTIVE') {
      this.changeMyProfile(selectedProfile.id);
    }
  }

  private changeMyProfile(profileId: string) {
    this.profileApiService.setCurrentProfile(profileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(
        response => {
          this.loginService.setCurrentUser(response);
          this.login();
        }
      );
  }

  private login() {
    this.loginService.login(false)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.goToDashboard();
      });
  }

  public reloadProfiles() {
    this.loadProfiles();
  }

  public activeProfilesDataDisplayUpdated(data: any): void {
    this.activeProfilesFlattened = data.length ? data : [];
  }

  public inactiveProfilesDataDisplayUpdated(data: any): void {
    this.inactiveProfilesFlattened = data.length ? data : [];
  }

  private goToDashboard() {
    this.navigationService.navigateTo(RouteConstants.MY_DASHBOARD);
  }

  public goToLogin() {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public trackById(index, profile) {
    return profile.id;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
