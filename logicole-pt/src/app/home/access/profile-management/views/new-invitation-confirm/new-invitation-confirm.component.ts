import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {Organization} from '../../../../../models/organization.model';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-new-invitation-confirm',
  templateUrl: './new-invitation-confirm.component.html'
})
export class NewInvitationConfirmComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public scopedOrganizationRefs: Array<OrganizationRef>;
  public assignedRoles: Array<RoleRef>;
  public scopeCovers: Array<Organization>;
  public levelName: string;
  public isConfirming: boolean = false;
  public isLoadingAccessTo: boolean;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private organizationService: OrganizationService,
              private profileApiService: ProfileApiService,
              private scopeCoversService: ScopeCoversService,
              public userProfileManagementService: ProfileManagementService) {
  }

  public ngOnInit(): void {
    if (this.userProfileManagementService.userProfile) {
      this.scopedOrganizationRefs = this.userProfileManagementService.userProfile.scopeNodeRefs;
      this.assignedRoles = this.userProfileManagementService.userProfile.roleRefs;
      this.levelName = this.userProfileManagementService.userProfile.nodeTypeRef.name;
      this.getScopeCovers();
    } else {
      this.goToUserProfileManagement();
    }
  }

  private getScopeCovers(): void {
    this.isLoadingAccessTo = true;
    this.scopeCoversService.getScopeCoversByOrganizationRefs(this.userProfileManagementService.userProfile.nodeTypeRef.id, this.userProfileManagementService.userProfile.scopeNodeRefs)
      .pipe(takeUntil(this.destroy$))
      .subscribe(organizations => {
        this.scopeCovers = organizations;
        this.isLoadingAccessTo = false;
      });
  }

  public onSubmit(): void {
    this.isConfirming = true;
    this.profileApiService.addProfile(this.userProfileManagementService.userProfile).subscribe(profile => {
      if (profile) {
        if (profile && profile.invitation && profile.invitation.sentDate) {
          this.notificationService.successMsg('Successfully created the new profile and sent an application invitation.');
        } else {
          this.notificationService.warningMsg('Successfully created the new profile; however unable to send the application invitation. ' +
            'The profile edit page will allow you to attempt to resend the invitation.');
        }
        this.userProfileManagementService.refresh = true;
        this.goToUserProfileManagement();
      } else {
        this.isConfirming = false;
        this.notificationService.errorMsg('Error while creating new profile');
      }
    }, error => {
      this.isConfirming = false;
    });
  }

  public goToRoles(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_NEW_INVITATION_ROLES);
  }

  private goToUserProfileManagement(): void {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }
  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
