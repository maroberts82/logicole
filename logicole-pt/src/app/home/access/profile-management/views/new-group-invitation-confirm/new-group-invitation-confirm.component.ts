import {Component, OnInit} from '@angular/core';
import {LoggerService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {Organization} from '../../../../../models/organization.model';
import {InvitationApiService} from '../../services/invitation-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {ProfileManagementService} from '../../services/profile-management.service';

@Component({
  selector: 'lc-new-group-invitation-confirm',
  templateUrl: './new-group-invitation-confirm.component.html'
})
export class NewGroupInvitationConfirmComponent implements OnInit {
  public groupInvitation: GroupInvitation;
  public scopedOrganizationRefs: Array<OrganizationRef>;
  public assignedRoles: Array<RoleRef>;
  public scopeCovers: Array<Organization>;
  public levelName: string;
  public isConfirming: boolean = false;
  public isLoadingAccessTo: boolean;

  constructor(private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private organizationService: OrganizationService,
              private profileApiService: ProfileApiService,
              private scopeCoversService: ScopeCoversService,
              private userProfileManagementService: ProfileManagementService) {
  }

  public ngOnInit(): void {
    this.groupInvitation = this.userProfileManagementService.groupInvitation;
    if (this.groupInvitation) {
      this.scopedOrganizationRefs = this.groupInvitation.userProfileTemplate.scopeNodeRefs;
      this.assignedRoles = this.groupInvitation.userProfileTemplate.roleRefs;
      this.levelName = this.groupInvitation.userProfileTemplate.nodeTypeRef.name;
      this.getScopeCovers();
    } else {
      this.goToUserProfileManagement();
    }
  }

  private getScopeCovers(): void {
    this.isLoadingAccessTo = true;
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.groupInvitation.userProfileTemplate.nodeTypeRef.id,
      this.groupInvitation.userProfileTemplate.scopeNodeRefs).subscribe(organizations => {
      this.scopeCovers = organizations;
      this.isLoadingAccessTo = false;
    });
  }

  public onSubmit(): void {
    this.isConfirming = true;
    this.invitationApiService.createGroupInvitation(this.groupInvitation).subscribe(groupInvitation => {
      if (groupInvitation) {
        const invitationId = groupInvitation.id;
        this.invitationApiService.getGroupInvitationUrl(invitationId).subscribe(url => {
          this.groupInvitation.invitationUrl = url;
          this.isConfirming = false;
          this.userProfileManagementService.setGroupInvitation(this.groupInvitation);
          this.notificationService.successMsg('Your group invitation has been created!');
          this.goToGroupInvitationUrlView();
        }, error => {
          this.notificationService.errorMsg('Error retrieving URL');
        });
      }
    }, error => {
      this.isConfirming = false;
    });
  }

  public goToRoles(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_ROLES);
  }

  private goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }

  private goToGroupInvitationUrlView(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_GROUP_INVITATION_URL);
  }

}
