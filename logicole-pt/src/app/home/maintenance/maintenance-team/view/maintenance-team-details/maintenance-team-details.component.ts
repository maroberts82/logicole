import {Component, OnInit, ViewChild} from '@angular/core';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {Observable, of} from 'rxjs';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {catchError, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {BaseMaintenanceComponent} from '../../../components/base-maintenance/base-maintenance.component';
import {MaintenanceTeamService} from '../../services/maintenance-team.service';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from "../../../../../services/util.service";
import {NgForm} from "@angular/forms";

@Component({
  selector: 'lc-maintenance-team-details',
  templateUrl: './maintenance-team-details.component.html'
})
export class MaintenanceTeamDetailsComponent extends BaseMaintenanceComponent<MaintenanceTeam> implements OnInit {
  public readonly pageTitle: string = 'Team Details';
  public team$: Observable<MaintenanceTeam>;
  public team: MaintenanceTeam;
  public id: string;
  public isAllowedToEdit: boolean;
  public isAllowedToDelete: boolean;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('teamForm')
  public teamForm: NgForm;
  public editTeam: MaintenanceTeam;
  public isSaving: boolean = false;

  constructor(private maintenanceTeamApiService: MaintenanceTeamApiService,
              private maintenanceTeamService: MaintenanceTeamService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              private permissionService: PermissionService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    if (this.transition.params() && this.transition.params().id) {
      this.id = this.transition.params().id;
      this.loadTeam();
      this.checkElements();
    }
  }

  public loadTeam(): void {
    this.team$ = this.maintenanceTeamApiService.findById(this.id).pipe(
      takeUntil(this.destroy$),
      catchError(error => this.processLoadError(error))
    );
  }

  private checkElements(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TEAM_EDIT);
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TEAM_DELETE);
  }

  public onEditTeam(maintenanceTeam: MaintenanceTeam): void {
    this.editTeam = this.utilService.deepCopy(maintenanceTeam);
    this.onEdit();
  }

  public onCancelEditTeam(): void {
    super.onCancelEdit();
    this.editTeam = null;
  }

  private processLoadError(error: any): Observable<any> {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_TECHNICIANS);
    return of(null);
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public updateTeam(): void {
    this.maintenanceTeamApiService.updateMaintenanceTeam(this.editTeam)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Team updated successfully')
        this.maintenanceTeamService.refreshTeams$.next(true);
        this.onCancelEdit();
        this.loadTeam();
      });
  }

  public onSaveTeam(): void {
    if (this.teamForm.valid) {
      this.updateTeam();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.teamForm));
  }

  public onDelete(team: MaintenanceTeam): void {
    this.team = team;
    this.messageBox.showDialog();
  }

  public onConfirmDelete(button: string): void {
    if (button === 'Yes') {
      this.maintenanceTeamApiService.deleteMaintenanceTeamById(this.team.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.notificationService.successMsg('Team deleted successfully')
          this.maintenanceTeamService.refreshTeams$.next(true);
          this.navigationService.back();
        });
    }
  }
}
