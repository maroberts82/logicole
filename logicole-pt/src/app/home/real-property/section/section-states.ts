import {RouteConstants} from '@lc-constants/*';
import {SectionManagementComponent} from './views/section-management/section-management.component';
import {SectionDetailsComponent} from './views/section-details/section-details.component';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {SectionComponent} from './section.component';
import {SectionBulkUpdateConfirmComponent} from './components/section-bulk-update/section-bulk-update-confirm/section-bulk-update-confirm.component';
import {SectionBulkUpdateResultsComponent} from './components/section-bulk-update/section-bulk-update-results/section-bulk-update-results.component';
import {NewSectionComponent} from './views/new-section/new-section.component';
import {SectionReportsComponent} from './views/section-reports/section-reports.component';

export const SECTION_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.SECTION_ROOT.url,
  name: RouteConstants.SECTION_ROOT.name,
  component: SectionComponent,
  data: {'route': RouteConstants.SECTION_ROOT}
};

export const REAL_PROPERTY_SECTION_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT.url,
  name: RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT.name,
  component: SectionManagementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT}
};

export const REAL_PROPERTY_SECTION_REPORTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTION_REPORTS.url,
  name: RouteConstants.REAL_PROPERTY_SECTION_REPORTS.name,
  component: SectionReportsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTION_REPORTS},
  params: {
    'reportSelection': null
  }
};
export const REAL_PROPERTY_SECTION_VIEW: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTION_VIEW.url,
  name: RouteConstants.REAL_PROPERTY_SECTION_VIEW.name,
  component: SectionDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTION_VIEW},
  params: {'id': null}
};
export const REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM.url,
  name: RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM.name,
  component: SectionBulkUpdateConfirmComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM}
};
export const REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS.url,
  name: RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS.name,
  component: SectionBulkUpdateResultsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS}
};

export const REAL_PROPERTY_NEW_SECTION: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_NEW_SECTION.url,
  name: RouteConstants.REAL_PROPERTY_NEW_SECTION.name,
  component: NewSectionComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_NEW_SECTION}
};

export const SectionStates = [
  SECTION_ROOT,
  REAL_PROPERTY_SECTION_MANAGEMENT,
  REAL_PROPERTY_SECTION_VIEW,
  REAL_PROPERTY_SECTION_REPORTS,
  REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM,
  REAL_PROPERTY_SECTION_BULK_UPDATE_RESULTS,
  REAL_PROPERTY_NEW_SECTION,
];
