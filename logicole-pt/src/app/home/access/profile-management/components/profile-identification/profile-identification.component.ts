import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UserProfile} from '../../../../../models/user-profile.model';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UtilService} from '../../../../../services/util.service';
import {ContentConstants} from '../../../../../constants';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-profile-identification',
  templateUrl: './profile-identification.component.html'
})
export class ProfileIdentificationComponent implements OnInit {

  @Input() public newUserProfile: UserProfile;
  @Input() public invitationMode: boolean;
  @Input() public acceptSingleInvitationMode: boolean;

  @ViewChild('profileIdentificationForm', { static: true })  public profileIdentificationForm: NgForm;

  @Input() public editProfileMode: boolean;
  @Input() public editingIdentification: boolean;
  @Output() public editingIdentificationChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  public newProfileMode: boolean;
  public minDate: Date = new Date();

  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public constantDatePlaceholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;

  public userProfileEdit: UserProfile;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public userProfileManagementService: ProfileManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.newUserProfile) {
      this.userProfileManagementService.userProfile = this.newUserProfile;
    } else {
      this.newProfileMode = this.userProfileManagementService.isNewInvitation();
    }

    this.userProfileEdit = this.utilService.deepCopy(this.userProfileManagementService.userProfile);
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public saveIdentification(): void {
    if (this.profileIdentificationForm.valid) {
      this.userProfileManagementService.updateProfileByAdmin(this.userProfileEdit).subscribe(profile => {
        this.userProfileManagementService.userProfile = profile;
        this.notificationService.successMsg('Profile Identification saved successfully.');
        if (this.editProfileMode) {
          this.editingIdentification = false;
          this.editingIdentificationChange.emit(this.editingIdentification);
          this.userProfileManagementService.reloadProfileComponent = true;
          this.userProfileManagementService.reloadProfileManagementComponent = true;
        } else {
          this.goBack();
        }
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.profileIdentificationForm));
    }
  }

  public isValid(): boolean {
    return this.profileIdentificationForm.valid;
  }
}
