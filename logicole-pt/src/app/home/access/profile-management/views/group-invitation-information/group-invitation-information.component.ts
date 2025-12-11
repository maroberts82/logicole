import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {InvitationApiService} from '../../services/invitation-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {GroupInvitation} from '@lc-app-models';

@Component({
  selector: 'lc-group-invitation-information',
  templateUrl: './group-invitation-information.component.html'
})
export class GroupInvitationInformationComponent implements OnInit {

  public cardHeader: string;
  private currentUser: CurrentUserProfile;
  private currentNodeRefId: string = '';
  private currentNodeRefName: string = '';
  public minDate: Date = new Date();
  public newInvitationMode: boolean;
  public groupInvitationEdit: GroupInvitation;
  public cardHeaderScreenReaderText: string;

  @ViewChild('groupInvitationInformationForm', { static: true }) public groupInvitationInformationForm: NgForm;

  @Input() public editGroupInvitationMode: boolean;
  @Input() public editingGroupInvitation: boolean;
  @Output() public editingGroupInvitationChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  constructor(private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private userProfileManagementService: ProfileManagementService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.newInvitationMode = this.userProfileManagementService.isNewInvitation();

    if (this.newInvitationMode) {
      this.cardHeader = 'New Group Invitation';
      this.cardHeaderScreenReaderText = 'The next four pages will allow you to create a new group invitation.';
    } else {
      this.cardHeader = 'Group Invitation Information';
    }
    this.currentUser = this.loginService.getCurrentUser();
    this.currentNodeRefId = this.currentUser.profile.currentNodeRef.id;
    this.currentNodeRefName = this.currentUser.profile.currentNodeRef.name;

    this.groupInvitationEdit = this.utilService.deepCopy(this.userProfileManagementService.groupInvitation);
  }

  public saveInvitation(): void {
    const invitationUrl = this.userProfileManagementService.groupInvitation.invitationUrl;
    this.invitationApiService.updateGroupInvitation(this.groupInvitationEdit).subscribe(groupInvitation => {
      this.userProfileManagementService.groupInvitation = groupInvitation;
      this.userProfileManagementService.groupInvitation.invitationUrl = invitationUrl;
      this.userProfileManagementService.setGroupInvitation(this.userProfileManagementService.groupInvitation);
      this.userProfileManagementService.refresh = true;
      this.notificationService.successMsg('Group Invitation information saved successfully.');
      if (this.editGroupInvitationMode) {
        this.editingGroupInvitation = false;
        this.editingGroupInvitationChange.emit(this.editingGroupInvitation);
      } else {
        this.goBack();
      }
    });
  }

  public goToAccessPage(): void {
    if (this.groupInvitationInformationForm.valid) {
      // These may change in Access page; so don't directly reference using currentUser.
      this.groupInvitationEdit.userProfileTemplate.currentNodeRef.id = this.currentNodeRefId;
      this.groupInvitationEdit.userProfileTemplate.currentNodeRef.name = this.currentNodeRefName;

      // New User is managed by the current User.
      this.groupInvitationEdit.userProfileTemplate.managedByNodeRef.id = this.currentNodeRefId;
      this.groupInvitationEdit.userProfileTemplate.managedByNodeRef.name = this.currentNodeRefName;

      this.groupInvitationEdit.userProfileTemplate.nodeTypeRef = this.currentUser.profile.nodeTypeRef;
      this.userProfileManagementService.setGroupInvitation(this.groupInvitationEdit);
      this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_ACCESS);
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.groupInvitationInformationForm));
    }
  }

  public goBack(): void {
    if (this.newInvitationMode) {
      this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
    } else {
      this.navigationService.back();
    }
  }

}
