import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {TechniciansComponent} from './view/technicians/technicians.component';
import {TechnicianDetailsComponent} from './view/technician-details/technician-details.component';
import {TechnicianNewComponent} from './view/technician-new/technician-new.component';


export const TECHNICIAN_MODULE: Ng2StateDeclaration = {
  name: RouteConstants.MAINTENANCE_TECHNICIANS.name + '.**',
  url: RouteConstants.MAINTENANCE_TECHNICIANS.url,
  loadChildren: () => import('app/home/maintenance/technician/technician.module').then(m => m.TechnicianModule)
};

export const TECHNICIANS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TECHNICIANS.url,
  name: RouteConstants.MAINTENANCE_TECHNICIANS.name,
  component: TechniciansComponent,
  data: {'route': RouteConstants.MAINTENANCE_TECHNICIANS}
};

export const TECHNICIAN_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS.url,
  name: RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS.name,
  component: TechnicianDetailsComponent,
  data: {'route': RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS},
  params: {'id': null}
};

export const TECHNICIAN_NEW: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_TECHNICIAN_NEW.url,
  name: RouteConstants.MAINTENANCE_TECHNICIAN_NEW.name,
  component: TechnicianNewComponent,
  data: {'route': RouteConstants.MAINTENANCE_TECHNICIAN_NEW}
};

export const TechnicianStates = [
  TECHNICIANS,
  TECHNICIAN_DETAILS,
  TECHNICIAN_NEW
];
