import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {
  AuthenticationService,
  LoggerService,
  LoginService,
  NotificationService,
  StateNavigationService
} from '@lc-services/*';
import {ProfileStatusConstants, RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {UserProfile} from '../../../models/user-profile.model';
import {OrganizationRef} from '../../../models/organization-ref.model';
import {RoleRef} from '../../../models/role-ref.model';
import {Organization} from '../../../models/organization.model';
import {ProfileIdentificationComponent} from '../../../home/access/profile-management/components/profile-identification/profile-identification.component';
import {InvitationApiService} from '../../../home/access/profile-management/services/invitation-api.service';
import {ScopeCoversService} from '../../../services/scope-covers.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-group-invitation',
  templateUrl: './group-invitation.component.html'
})
export class GroupInvitationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public invitationId: string;
  public newUserProfile: UserProfile = new UserProfile();
  public scopedOrganizationRefs: Array<OrganizationRef>;
  public assignedRoles: Array<RoleRef>;
  public scopeCovers: Array<Organization>;
  public levelName: string;
  public isLoadingAccessTo: boolean;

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

  private checkInvitation(): void {
    this.invitationId = this.transition.params().invitationId;
    if (!this.invitationId) {
      this.invitationNotFoundError();
    } else {
      this.invitationApiService.getProfileByGroupInvitationId(this.invitationId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(userProfile => {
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
    this.isLoadingAccessTo = true;
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.profileIdentificationComponent.userProfileEdit.nodeTypeRef.id, this.profileIdentificationComponent.userProfileEdit.scopeNodeRefs)
      .subscribe(organizationRefs => {
      this.scopeCovers = organizationRefs;
      this.isLoadingAccessTo = false;
    });
  }

  public goToLogin(): void {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public goToInvitationInfo(): void {
    this.loginService.isSingleInvitation = false;
    this.navigationService.navigateTo(RouteConstants.INVITATION_INFO);
  }

  public acceptInvitation(): void {
    this.invitationApiService.acceptGroupInvitation(this.profileIdentificationComponent.userProfileEdit).subscribe(() => {
      this.notificationService.successMsg('Invitation accepted and sent to the Access Manager');
      this.loginService.isInvitationAccepted = true;
      this.goToInvitationInfo();
    });
  }

  public declineInvitation(): void {
    this.invitationApiService.groupInvitationDeniedByUser(this.profileIdentificationComponent.userProfileEdit.id).subscribe(() => {
      this.notificationService.successMsg('Invitation declined');
      this.loginService.isInvitationAccepted = false;
      this.goToInvitationInfo();
    });
  }

  private invitationNotFoundError() {
    this.notificationService.warningMsg('The invitation was not found, please contact your Access Manager.');
    this.loginService.isInvitationError = true;
    this.logger.error(`The group invitation entered by the user was not found.`);
    this.goToInvitationInfo();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
