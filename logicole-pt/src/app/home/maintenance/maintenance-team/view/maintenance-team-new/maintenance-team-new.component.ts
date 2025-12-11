import {Component, ViewChild} from '@angular/core';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceTeamService} from '../../services/maintenance-team.service';

@Component({
  selector: 'lc-maintenance-team-new',
  templateUrl: './maintenance-team-new.component.html'
})
export class MaintenanceTeamNewComponent {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly pageTitle: string = 'New Team';
  public newTeam: MaintenanceTeam = new MaintenanceTeam();

  @ViewChild('teamForm')
  public teamForm: NgForm;

  constructor(private maintenanceTeamApiService: MaintenanceTeamApiService,
              private maintenanceTeamService: MaintenanceTeamService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.teamForm.valid) {
      this.createTeam();
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.teamForm));
    }
  }

  private createTeam(): void {
    this.maintenanceTeamApiService.createMaintenanceTeam(this.newTeam).pipe(
      takeUntil(this.destroy$)
    ).subscribe(team => {
      this.maintenanceTeamService.refreshTeams$.next(true);
      this.notificationService.successMsg('Team created successfully');
      const id = team.id;
      this.navigationService.navigateToStateWithDataAndOptions(RouteConstants.MAINTENANCE_TEAM_DETAILS, {id}, {location: 'replace'});
    });
  }
}
