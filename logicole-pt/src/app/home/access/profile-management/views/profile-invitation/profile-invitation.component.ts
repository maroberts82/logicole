import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UserProfile} from '@lc-app-models';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-profile-invitation',
  templateUrl: './profile-invitation.component.html'
})
export class ProfileInvitationComponent implements OnInit {

  public minDate: Date = new Date();
  public userProfileEdit: UserProfile;

  @Input() public editProfileMode: boolean;
  @Input() public editingInvitation: boolean;
  @Output() public editingInvitationChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('profileInvitationForm', { static: true }) public profileInvitationForm: NgForm;

  constructor(private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public userProfileManagementService: ProfileManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (!this.userProfileManagementService.userProfile) {
      this.goBack();
    }

    this.userProfileEdit = this.utilService.deepCopy(this.userProfileManagementService.userProfile);
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public saveInvitation(): void {
    if (this.profileInvitationForm.valid) {
      this.userProfileManagementService.updateProfileInvitationByAdmin(this.userProfileEdit).subscribe(userProfile => {
        this.userProfileManagementService.userProfile = userProfile;
        this.userProfileManagementService.reloadProfileComponent = true;
        this.userProfileManagementService.reloadProfileManagementComponent = true;
        this.notificationService.successMsg('Profile Invitation saved successfully.');
        if (this.editProfileMode) {
          this.editingInvitation = false;
          this.editingInvitationChange.emit(this.editingInvitation);
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.profileInvitationForm));
    }
  }

}
