import {RouteConstants} from '@lc-constants/*';
import {RequirementsManagementComponent} from './views/requirements-management/requirements-management.component';
import {RequirementsDetailsComponent} from './views/requirements-details/requirements-details.component';
import {NewRequirementComponent} from './views/new-requirement/new-requirement.component';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {RequirementsComponent} from './requirements.component';
import {RequirementBulkUpdateConfirmComponent} from './components/requirement-bulk-update/requirement-bulk-update-confirm/requirement-bulk-update-confirm.component';
import {RequirementBulkUpdateResultsComponent} from './components/requirement-bulk-update/requirement-bulk-update-results/requirement-bulk-update-results.component';
import {RequirementJournalActionInfoComponent} from './views/requirement-journal-action-info/requirement-journal-action-info.component';
import {RequirementsRequestActionInfoComponent} from './views/requirements-request-action-info/requirements-request-action-info.component';
import {RequirementsPrioritizationComponent} from './views/requirements-prioritization/requirements-prioritization.component';
import {RequirementsGraphicalSearchComponent} from './views/requirements-graphical-search/requirements-graphical-search.component';
import {RequirementsFormGenerationComponent} from './views/requirements-form-generation/requirements-form-generation.component';

export const REQUIREMENTS_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.REQUIREMENTS_ROOT.url,
  name: RouteConstants.REQUIREMENTS_ROOT.name,
  component: RequirementsComponent,
  data: {'route': RouteConstants.REQUIREMENTS_ROOT}
};

export const REAL_PROPERTY_REQUIREMENTS_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT.name,
  component: RequirementsManagementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT},
  params: {
    'searchRoomId': null,
    'searchRoomNumber': null
  }
};
export const REAL_PROPERTY_REQUIREMENTS_PRIORITIZATION: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_PRIORITIZATION.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_PRIORITIZATION.name,
  component: RequirementsPrioritizationComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_PRIORITIZATION}
};
export const REAL_PROPERTY_REQUIREMENTS_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS.name,
  component: RequirementsDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_DETAILS},
  params: {
    'id': null,
    'requirement': null,
  }
};
export const REAL_PROPERTY_NEW_REQUIREMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT.url,
  name: RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT.name,
  component: NewRequirementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_NEW_REQUIREMENT},
  params: {'requirement': null}
};
export const REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM.name,
  component: RequirementBulkUpdateConfirmComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM}
};
export const REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS.name,
  component: RequirementBulkUpdateResultsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS}
};

export const REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO.name,
  component: RequirementJournalActionInfoComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO}
};

export const REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO.name,
  component: RequirementsRequestActionInfoComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO}
};

export const REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH.name,
  component: RequirementsGraphicalSearchComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH},
  params: {'roomIds': null}
};

export const REAL_PROPERTY_REQUIREMENT_FORM_GENERATION: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENT_FORM_GENERATION.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENT_FORM_GENERATION.name,
  component: RequirementsFormGenerationComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENT_FORM_GENERATION},
  params: {'requirementSummaries': null}
};

export const RequirementStates = [
  REQUIREMENTS_ROOT,
  REAL_PROPERTY_REQUIREMENTS_MANAGEMENT,
  REAL_PROPERTY_REQUIREMENTS_PRIORITIZATION,
  REAL_PROPERTY_REQUIREMENTS_DETAILS,
  REAL_PROPERTY_NEW_REQUIREMENT,
  REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_CONFIRM,
  REAL_PROPERTY_REQUIREMENT_BULK_UPDATE_RESULTS,
  REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO,
  REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO,
  REAL_PROPERTY_REQUIREMENT_GRAPHICAL_SEARCH,
  REAL_PROPERTY_REQUIREMENT_FORM_GENERATION
];
