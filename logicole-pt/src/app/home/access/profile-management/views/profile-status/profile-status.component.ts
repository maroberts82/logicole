import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, ProfileApiService, ProfileService, StateNavigationService} from '@lc-services/*';
import {ProfileStatusConstants} from '@lc-constants/*';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UserProfile} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-profile-status',
  templateUrl: './profile-status.component.html'
})
export class ProfileStatusComponent implements OnInit {

  public userProfileEdit: UserProfile;
  private deletionReason: string = null;

  public showSuspensionInputs: boolean;
  public suspenseStartDate: Date;
  public suspenseEndDate: Date;

  public isPendingUserProfile: boolean;
  public isProfileLocked: boolean = false;

  public profilePendingStatus: string = ProfileStatusConstants.STATUS_PENDING;

  @Input() public editProfileMode: boolean;
  @Input() public editingStatus: boolean;
  @Output() public editingStatusChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('profileStatusForm') public profileStatusForm: NgForm;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private currentProfileService: ProfileService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService,
              public userProfileManagementService: ProfileManagementService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.userProfileManagementService.userProfile) {
      this.isPendingUserProfile = (this.userProfileManagementService.userProfile.invitation &&
        this.userProfileManagementService.userProfile.invitation.acceptedDate === null);
      if (this.showLock()) {
        this.isProfileLocked = true;
      }

      this.userProfileEdit = this.utilService.deepCopy(this.userProfileManagementService.userProfile);
    } else {
      this.goBack();
    }
  }

  public showStatusActions(): boolean {
    return this.userProfileManagementService.userProfile.userProfileStatus !== ProfileStatusConstants.STATUS_PENDING;
  }

  public showLock(): boolean {
    return this.userProfileManagementService.userProfile.userProfileStatus === ProfileStatusConstants.STATUS_ACTIVE;
  }

  public showSeeSuspensionDates(): boolean {
    return this.userProfileManagementService.userProfile.userProfileStatus === ProfileStatusConstants.STATUS_SUSPENDED;
  }

  public showAddSuspension(): boolean {
    return !this.userProfileManagementService.userProfile.lockEndDate && this.userProfileManagementService.userProfile.userProfileStatus !== ProfileStatusConstants.STATUS_DELETED;
  }

  public showSuspensionDates(): boolean {
    return this.userProfileManagementService.userProfile.lockEndDate && this.userProfileManagementService.userProfile.userProfileStatus !== ProfileStatusConstants.STATUS_DELETED;
  }

  public cancelSuspension(): void {
    this.showSuspensionInputs = false;
  }

  private checkCurrentUser(){
    if (this.loginService.getCurrentUser().profile.pkiDn === this.userProfileManagementService.userProfile.pkiDn) {
      this.currentProfileService.getProfiles().subscribe(() => {
        this.notificationService.successMsg('Your active profiles have been updated.');
      });
    }
  }

  public editSuspension(): void {
    this.showSuspensionInputs = true;
  }

  public submitRenewal(): void {
    if (this.profileStatusForm.valid) {
      if (typeof this.userProfileEdit.profileExpirationDate === 'string') {
        this.userProfileEdit.profileExpirationDate = new Date(this.userProfileEdit.profileExpirationDate);
      }
      this.userProfileManagementService.expireUserProfile(this.userProfileManagementService.userProfile.id, this.userProfileEdit.profileExpirationDate).subscribe(userProfile => {
        this.checkCurrentUser();
        this.userProfileManagementService.userProfile = userProfile;
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
        this.notificationService.successMsg('Profile expiration updated');
        if (this.editProfileMode) {
          this.editingStatus = false;
          this.editingStatusChange.emit(this.editingStatus);
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.profileStatusForm));
    }
  }

  public submitSuspension(): void {
    if (!this.suspenseStartDate) {
      this.notificationService.errorMsg('Suspension start date required');
      return;
    }

    if (!this.suspenseEndDate) {
      this.notificationService.errorMsg('Suspension end date required');
      return;
    }

    const suspStartDateOnly = new Date(this.suspenseStartDate.getFullYear(), this.suspenseStartDate.getMonth(), this.suspenseStartDate.getDate());
    const currentDate = new Date();
    const currentDateOnly = new Date(currentDate.getFullYear(), currentDate.getMonth(), currentDate.getDate());

    if (suspStartDateOnly < currentDateOnly) {
      this.notificationService.errorMsg('Invalid Suspension Start date. Suspension start date must be greater than or equal to current date.');
      return;
    }

    if (this.suspenseEndDate < this.suspenseStartDate) {
      this.notificationService.errorMsg('Invalid Suspension end date. Suspension end date must be greater than or equal to suspension start date.');
      return;
    }

    this.userProfileManagementService.suspendUserProfile(this.userProfileManagementService.userProfile.id, this.suspenseStartDate, this.suspenseEndDate).subscribe(userProfile => {
      this.checkCurrentUser();
      this.showSuspensionInputs = false;
      this.userProfileManagementService.userProfile = userProfile;
      this.userProfileManagementService.reloadProfileComponent = true;
      this.userProfileManagementService.reloadProfileManagementComponent = true;
      this.notificationService.successMsg('Profile suspension dates set');
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

}
