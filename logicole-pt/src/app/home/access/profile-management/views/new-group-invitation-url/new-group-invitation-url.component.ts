import {Component, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {ProfileManagementService} from '../../services/profile-management.service';

@Component({
  selector: 'lc-new-group-invitation-url',
  templateUrl: './new-group-invitation-url.component.html'
})
export class NewGroupInvitationUrlComponent implements OnInit {

  public groupInvitation: GroupInvitation;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private userProfileManagementService: ProfileManagementService) {
  }

  public ngOnInit() {
    this.groupInvitation = this.userProfileManagementService.groupInvitation;
    if (!this.groupInvitation) {
      this.goToProfileManagement();
    }
  }

  public onSubmit() {
    this.userProfileManagementService.setGroupInvitation(null);
    this.userProfileManagementService.refresh = true;
    this.goToProfileManagement();
  }

  private goToProfileManagement() {
    this.navigationService.navigateTo(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }
}
