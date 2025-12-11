import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {MaintenanceTeamApiService} from '../../services/maintenance-team-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {MaintenanceTeamService} from '../../services/maintenance-team.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-maintenance-teams',
  templateUrl: './maintenance-teams.component.html'
})
export class MaintenanceTeamsComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly MAINTENANCE_TEAM_CREATE: string = ElementConstants.MAINTENANCE_TEAM_CREATE;

  public isLoading: boolean = false;
  @ViewChild(LcDataWrapperComponent, {static: true})
  public maintenanceTeamDataWrapper: LcDataWrapperComponent;
  public maintenanceTeamDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenanceTeamDataWrapper',
    title: 'Teams',
    sortSettings: {
      defaultSortField: 'name'
    },
    dataFields: [
      {name: 'name', label: 'Name', sortable: true, filterable: true, clickCallback: (team: MaintenanceTeam) => this.viewTeam(team.id)}
    ],
    showRefresh: true
  };

  constructor(private maintenanceTeamApiService: MaintenanceTeamApiService,
              private maintenanceTeamService: MaintenanceTeamService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.loadMaintenanceTeams();
    this.utilService.subscribeToRefresh(this.destroy$, this.maintenanceTeamService.refreshTeams$, this.loadMaintenanceTeams.bind(this));
  }

  public loadMaintenanceTeams(): void {
    this.isLoading = true;
    this.maintenanceTeamApiService.getMaintenanceTeams().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoading = false)
    ).subscribe(teams => this.maintenanceTeamDataWrapper.populateDataList(teams));
  }

  public onNewTeam(): void {
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_TEAM_NEW);
  }

  public viewTeam(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_TEAM_DETAILS, {id});
  }
}
