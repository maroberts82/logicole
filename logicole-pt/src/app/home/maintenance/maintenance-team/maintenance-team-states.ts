import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {MaintenanceTeamsComponent} from './view/maintenance-teams/maintenance-teams.component';
import {MaintenanceTeamNewComponent} from './view/maintenance-team-new/maintenance-team-new.component';
import {MaintenanceTeamDetailsComponent} from './view/maintenance-team-details/maintenance-team-details.component';

export const MAINTENANCE_TEAMS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TEAMS.url,
  name: RouteConstants.MAINTENANCE_TEAMS.name,
  component: MaintenanceTeamsComponent,
  data: {'route': RouteConstants.MAINTENANCE_TEAMS}
};

export const MAINTENANCE_TEAM_NEW: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TEAM_NEW.url,
  name: RouteConstants.MAINTENANCE_TEAM_NEW.name,
  component: MaintenanceTeamNewComponent,
  data: {'route': RouteConstants.MAINTENANCE_TEAM_NEW}
};

export const MAINTENANCE_TEAM_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TEAM_DETAILS.url,
  name: RouteConstants.MAINTENANCE_TEAM_DETAILS.name,
  component: MaintenanceTeamDetailsComponent,
  data: {'route': RouteConstants.MAINTENANCE_TEAM_DETAILS},
  params: {'id': null}
};

export const MaintenanceTeamStates = [
  MAINTENANCE_TEAMS,
  MAINTENANCE_TEAM_NEW,
  MAINTENANCE_TEAM_DETAILS
];
