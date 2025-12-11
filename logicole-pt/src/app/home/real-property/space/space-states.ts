import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {SpaceManagementComponent} from './views/space-management/space-management.component';
import {SpaceDetailsComponent} from './views/space-details/space-details.component';
import {NewSpaceComponent} from './views/new-space/new-space.component';
import {SpaceBulkUpdateSelectFieldsComponent} from './components/space-bulk-update/space-bulk-update-select-fields/space-bulk-update-select-fields.component';
import {SpaceBulkUpdateConfirmComponent} from './components/space-bulk-update/space-bulk-update-confirm/space-bulk-update-confirm.component';
import {SpaceBulkUpdateResultsComponent} from './components/space-bulk-update/space-bulk-update-results/space-bulk-update-results.component';
import {SpaceGraphicalSearchComponent} from './views/space-graphical-search/space-graphical-search.component';
import {SpaceOccupantsComponent} from './views/space-occupants/space-occupants.component';
import {SpaceOccupantDetailsComponent} from './views/space-occupant-details/space-occupant-details.component';
import {NewSpaceOccupantComponent} from './views/new-space-occupant/new-space-occupant.component';
import {SpaceComponent} from './space.component';
import {DrawingManagementComponent} from './views/drawing-management/drawing-management.component';
import {DrawingDetailsComponent} from './views/drawing-details/drawing-details.component';
import {DrawingAddRoomsComponent} from './views/drawing-add-rooms/drawing-add-rooms.component';
import {DrawingAddRoomsResultsComponent} from './views/drawing-add-rooms/drawing-add-rooms-results/drawing-add-rooms-results.component';
import {DrawingDashboardDetailsComponent} from './views/drawing-dashboard-details/drawing-dashboard-details.component';
import {DrawingBulkUploadComponent} from './views/drawing-bulk-upload/drawing-bulk-upload.component';
import {SpaceReportsComponent} from './views/space-reports/space-reports.component';
import {SpaceOccupantGraphicalSearchComponent} from './views/space-occupant-graphical-search/space-occupant-graphical-search.component';

export const SPACE_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.SPACE_ROOT.url,
  name: RouteConstants.SPACE_ROOT.name,
  component: SpaceComponent,
  data: {'route': RouteConstants.SPACE_ROOT}
};

export const REAL_PROPERTY_SPACE_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT.name,
  component: SpaceManagementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT}
};
export const REAL_PROPERTY_SPACE_VIEW: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_VIEW.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_VIEW.name,
  component: SpaceDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_VIEW},
  params: {
    'searchRoomId': null
  }
};

export const REAL_PROPERTY_SPACE_REPORTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_REPORTS.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_REPORTS.name,
  component: SpaceReportsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_REPORTS}
};
export const REAL_PROPERTY_SPACE_REPORTS_VIEW: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_REPORTS_VIEW.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_REPORTS_VIEW.name,
  component: SpaceDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_REPORTS_VIEW},
  params: {
    'searchRoomId': null
  }
};

export const REAL_PROPERTY_NEW_SPACE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_NEW_SPACE.url,
  name: RouteConstants.REAL_PROPERTY_NEW_SPACE.name,
  component: NewSpaceComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_NEW_SPACE}
};
export const REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS.name,
  component: SpaceBulkUpdateSelectFieldsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS}
};
export const REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM.name,
  component: SpaceBulkUpdateConfirmComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM}
};
export const REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS.name,
  component: SpaceBulkUpdateResultsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS}
};

export const REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH.name,
  component: SpaceGraphicalSearchComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH},
  params: {'roomIds': null}
};

export const REAL_PROPERTY_SPACE_OCCUPANTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS.name,
  component: SpaceOccupantsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS}
};
export const REAL_PROPERTY_SPACE_OCCUPANTS_VIEW: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW.name,
  component: SpaceOccupantDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_OCCUPANTS_VIEW}
};
export const REAL_PROPERTY_NEW_SPACE_OCCUPANT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_NEW_SPACE_OCCUPANT.url,
  name: RouteConstants.REAL_PROPERTY_NEW_SPACE_OCCUPANT.name,
  component: NewSpaceOccupantComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_NEW_SPACE_OCCUPANT}
};
export const REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH.name,
  component: SpaceOccupantGraphicalSearchComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH},
  params: {'roomIds': null}
};

export const REAL_PROPERTY_DRAWING_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT.name,
  component: DrawingManagementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT}
};
export const REAL_PROPERTY_DRAWING_VIEW: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_VIEW.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_VIEW.name,
  component: DrawingDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_VIEW}
};
export const REAL_PROPERTY_DRAWING_ADD_ROOMS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS.name,
  component: DrawingAddRoomsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS}
};
export const REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS.name,
  component: DrawingAddRoomsResultsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS}
};
export const REAL_PROPERTY_DRAWING_BULK_UPLOAD: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_BULK_UPLOAD.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_BULK_UPLOAD.name,
  component: DrawingBulkUploadComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_BULK_UPLOAD}
};
export const REAL_PROPERTY_DRAWING_DASHBOARD: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD.name,
  component: DrawingDashboardDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD},
  params: {
    'discrepancyTypes': null,
    'floorsWithFloorPlans': null,
    'floorsWithoutFloorPlans': null
  }
};
export const REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS.name,
  component: DrawingDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS}
};

export const SpaceStates = [
  SPACE_ROOT,
  REAL_PROPERTY_SPACE_MANAGEMENT,
  REAL_PROPERTY_SPACE_OCCUPANTS,
  REAL_PROPERTY_SPACE_VIEW,
  REAL_PROPERTY_SPACE_OCCUPANTS_VIEW,
  REAL_PROPERTY_NEW_SPACE,
  REAL_PROPERTY_SPACE_BULK_UPDATE_SELECT_FIELDS,
  REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM,
  REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS,
  REAL_PROPERTY_NEW_SPACE_OCCUPANT,
  REAL_PROPERTY_SPACE_REPORTS,
  REAL_PROPERTY_SPACE_REPORTS_VIEW,
  REAL_PROPERTY_SPACE_GRAPHICAL_SEARCH,
  REAL_PROPERTY_SPACE_OCCUPANT_GRAPHICAL_SEARCH,
  REAL_PROPERTY_DRAWING_MANAGEMENT,
  REAL_PROPERTY_DRAWING_VIEW,
  REAL_PROPERTY_DRAWING_ADD_ROOMS,
  REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS,
  REAL_PROPERTY_DRAWING_BULK_UPLOAD,
  REAL_PROPERTY_DRAWING_DASHBOARD,
  REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS
];
