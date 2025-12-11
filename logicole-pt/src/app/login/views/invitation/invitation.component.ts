import {Component, DoCheck, OnInit, ViewChild} from '@angular/core';
import {
  AuthenticationService,
  LoggerService,
  LoginService,
  NotificationService,
  StateNavigationService
} from '@lc-services/*';
import {ContentConstants, ProfileStatusConstants, RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {OrganizationRef} from '../../../models/organization-ref.model';
import {RoleRef} from '../../../models/role-ref.model';
import {Organization} from '../../../models/organization.model';
import {ProfileIdentificationComponent} from '../../../home/access/profile-management/components/profile-identification/profile-identification.component';
import {InvitationApiService} from '../../../home/access/profile-management/services/invitation-api.service';
import {ScopeCoversService} from '../../../services/scope-covers.service';
import {UserProfile} from '@lc-app-models';

@Component({
  selector: 'app-invitation',
  templateUrl: './invitation.component.html'
})
export class InvitationComponent implements OnInit, DoCheck {

  public invitationId: string;
  public newUserProfile: UserProfile = new UserProfile();
  public scopedOrganizationRefs: Array<OrganizationRef>;
  public assignedRoles: Array<RoleRef>;
  public scopeCovers: Array<Organization>;
  public levelName: string;
  public isLoadingAccessTo: boolean;
  public isFormValid: boolean;

  @ViewChild(ProfileIdentificationComponent, { static: true })
  public profileIdentificationComponent: ProfileIdentificationComponent;

  constructor(private authenticationService: AuthenticationService,
              private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              public loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private scopeCoversService: ScopeCoversService,
              private transition: Transition) {
  }

  public ngOnInit(): void {
    this.loginService.isInvitationError = false;
    this.newUserProfile.phoneNumbers[0] = {
      value: '',
      phoneNumberType: 'WORK'
    };
    this.checkInvitation();
  }

  public ngDoCheck(): void {
    if (this.profileIdentificationComponent.userProfileEdit != null && this.profileIdentificationComponent.userProfileEdit.userProfileStatus != null) {
      this.isFormValid = this.profileIdentificationComponent.profileIdentificationForm.valid
        && this.profileIdentificationComponent.userProfileEdit.userProfileStatus === ProfileStatusConstants.STATUS_PENDING;
    }
  }

  private checkInvitation(): void {
    this.invitationId = this.transition.params().invitationId;
    if (!this.invitationId) {
      this.invitationNotFoundError();
    } else {
      this.invitationApiService.getProfileByInvitationId(this.invitationId).subscribe(userProfile => {
        if (userProfile) {
          this.profileIdentificationComponent.userProfileEdit = userProfile;
          if (this.profileIdentificationComponent.userProfileEdit && this.profileIdentificationComponent.userProfileEdit.userProfileStatus === ProfileStatusConstants.STATUS_ACTIVE) {
            this.notificationService.warningMsg('Your access has already been activated. Proceed to login.');
            this.goToLogin();
          } else {
            this.scopedOrganizationRefs = this.profileIdentificationComponent.userProfileEdit.scopeNodeRefs;
            this.assignedRoles = this.profileIdentificationComponent.userProfileEdit.roleRefs;
            this.levelName = this.profileIdentificationComponent.userProfileEdit.nodeTypeRef.name;
            this.getScopeCovers();
          }
        } else {
          this.invitationNotFoundError();
        }
      }, error => {
        this.invitationNotFoundError();
      });
    }
  }

  private getScopeCovers(): void {
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.profileIdentificationComponent.userProfileEdit.nodeTypeRef.id,
      this.profileIdentificationComponent.userProfileEdit.scopeNodeRefs).subscribe(organizationRefs => {
      this.scopeCovers = organizationRefs;
    });
  }

  public goToLogin(): void {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public goToInvitationInfo(): void {
    this.loginService.isSingleInvitation = true;
    this.navigationService.navigateTo(RouteConstants.INVITATION_INFO);
  }

  public acceptInvitation(): void {
    this.invitationApiService.acceptInvitationByPendingUser(this.profileIdentificationComponent.userProfileEdit).subscribe(() => {
      this.notificationService.successMsg('Invitation accepted.');
      this.sendUserInvitationDecisionEmail();
      this.loginService.isInvitationAccepted = true;
      this.goToLogin();
    });
  }

  public cancelInvitation(): void {
    this.invitationApiService.invitationDeniedByUser(this.invitationId).subscribe(() => {
      this.notificationService.successMsg('Invitation canceled');
      this.sendUserInvitationDecisionEmail();
      this.loginService.isInvitationAccepted = false;
      this.goToInvitationInfo();
    });
  }

  private sendUserInvitationDecisionEmail() {
    this.invitationApiService.sendUserInvitationDecisionEmail(this.profileIdentificationComponent.userProfileEdit.id, true).subscribe(() => {
      this.notificationService.successMsg(ContentConstants.EMAIL_SENT_TO_MANAGER);
    }, error => {
      this.notificationService.warningMsg(ContentConstants.UNABLE_TO_SEND_EMAIL_TO_MANAGER);
      this.logger.error(`Error sending email: ${error.statusText}`);
    });
  }

  public isValid(): boolean {
    return this.isFormValid;
  }

  private invitationNotFoundError() {
    this.notificationService.warningMsg('The invitation was not found, please contact your Access Manager.');
    this.loginService.isInvitationError = true;
    this.logger.error(`The invitation entered by the user was not found.`);
    this.goToInvitationInfo();
  }
}
