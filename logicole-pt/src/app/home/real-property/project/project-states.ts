import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {ProjectComponent} from './project.component';
import {ProjectManagementComponent} from './views/project-management/project-management.component';
import {ProjectDetailsComponent} from './views/project-details/project-details.component';
import {NewProjectComponent} from './views/new-project/new-project.component';
import {ProjectBulkUpdateConfirmComponent} from './views/project-bulk-update/project-bulk-update-confirm/project-bulk-update-confirm.component';
import {ProjectBulkUpdateResultsComponent} from './views/project-bulk-update/project-bulk-update-results/project-bulk-update-results.component';
import {ProjectJournalActionInfoComponent} from './views/project-journal-action-info/project-journal-action-info.component';
import {ProjectMilestoneDueInfoComponent} from './views/project-milestone-due-info/project-milestone-due-info.component';
import {ProjectGraphicalSearchComponent} from './views/project-graphical-search/project-graphical-search.component';

export const PROJECT_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.PROJECT_ROOT.url,
  name: RouteConstants.PROJECT_ROOT.name,
  component: ProjectComponent,
  data: {'route': RouteConstants.PROJECT_ROOT}
};

export const REAL_PROPERTY_PROJECT_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT.name,
  component: ProjectManagementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT},
  params: {
    'searchRoomId': null,
    'searchRoomNumber': null
  }
};

export const REAL_PROPERTY_PROJECT_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_DETAILS.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_DETAILS.name,
  component: ProjectDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_DETAILS},
  params: {
    'id': null,
    'project': null,
  }
};

export const REAL_PROPERTY_NEW_PROJECT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_NEW_PROJECT.url,
  name: RouteConstants.REAL_PROPERTY_NEW_PROJECT.name,
  component: NewProjectComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_NEW_PROJECT}
};

export const REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM.name,
  component: ProjectBulkUpdateConfirmComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM},
  params: {
    'ids': null
  }
};

export const REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS.name,
  component: ProjectBulkUpdateResultsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS}
};
export const REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO.name,
  component: ProjectJournalActionInfoComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO}
};
export const REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO.name,
  component: ProjectMilestoneDueInfoComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO}
};
export const REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH.url,
  name: RouteConstants.REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH.name,
  component: ProjectGraphicalSearchComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH},
  params: {'roomIds': null}
};

export const ProjectStates = [
  PROJECT_ROOT,
  REAL_PROPERTY_PROJECT_MANAGEMENT,
  REAL_PROPERTY_PROJECT_DETAILS,
  REAL_PROPERTY_NEW_PROJECT,
  REAL_PROPERTY_PROJECT_BULK_UPDATE_CONFIRM,
  REAL_PROPERTY_PROJECT_BULK_UPDATE_RESULTS,
  REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO,
  REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO,
  REAL_PROPERTY_PROJECT_GRAPHICAL_SEARCH
];
