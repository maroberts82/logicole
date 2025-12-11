import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {MaintenanceActivityComponent} from './view/maintenance-activity/maintenance-activity.component';
import {MaintenanceActivityNewComponent} from './view/maintenance-activity-new/maintenance-activity-new.component';
import {MaintenanceActivityDetailsComponent} from './view/maintenance-activity-details/maintenance-activity-details.component';

export const MAINTENANCE_ACTIVITY: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_ACTIVITY.url,
  name: RouteConstants.MAINTENANCE_ACTIVITY.name,
  component: MaintenanceActivityComponent,
  data: {'route': RouteConstants.MAINTENANCE_ACTIVITY}
};

export const MAINTENANCE_ACTIVITY_NEW: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_ACTIVITY_NEW.url,
  name: RouteConstants.MAINTENANCE_ACTIVITY_NEW.name,
  component: MaintenanceActivityNewComponent,
  data: {'route': RouteConstants.MAINTENANCE_ACTIVITY_NEW}
};

export const MAINTENANCE_ACTIVITY_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_ACTIVITY_DETAILS.url,
  name: RouteConstants.MAINTENANCE_ACTIVITY_DETAILS.name,
  component: MaintenanceActivityDetailsComponent,
  data: {'route': RouteConstants.MAINTENANCE_ACTIVITY_DETAILS},
  params: {'id': null}
};

export const MaintenanceActivityStates = [
  MAINTENANCE_ACTIVITY,
  MAINTENANCE_ACTIVITY_NEW,
  MAINTENANCE_ACTIVITY_DETAILS
];
