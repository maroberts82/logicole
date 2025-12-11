import {Ng2StateDeclaration} from '@uirouter/angular';
import {ConsultantComponent} from './consultant.component';
import {ConsultantManagementComponent} from './consultant-management/consultant-management.component';
import {RouteConsultantConstants} from './constants/route-consultant.constants';
import {NewConsultantComponent} from './views/new-consultant/new-consultant.component';
import {ConsultantDetailsComponent} from './views/consultant-details/consultant-details.component';

export const CONSULTANT: Ng2StateDeclaration = {
  url: RouteConsultantConstants.CONSULTANT_ROOT.url,
  name: RouteConsultantConstants.CONSULTANT_ROOT.name,
  abstract: true,
  component: ConsultantComponent,
  data: {'route': RouteConsultantConstants.CONSULTANT_ROOT}
};

export const CONSULTANT_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteConsultantConstants.CONSULTANT_MANAGEMENT.url,
  name: RouteConsultantConstants.CONSULTANT_MANAGEMENT.name,
  component: ConsultantManagementComponent,
  data: {'route': RouteConsultantConstants.CONSULTANT_MANAGEMENT}
};

export const NEW_CONSULTANT: Ng2StateDeclaration = {
  url: RouteConsultantConstants.NEW_CONSULTANT.url,
  name: RouteConsultantConstants.NEW_CONSULTANT.name,
  component: NewConsultantComponent,
  data: {'route': RouteConsultantConstants.NEW_CONSULTANT}
};

export const CONSULTANT_DETAILS: Ng2StateDeclaration = {
  url: RouteConsultantConstants.CONSULTANT_DETAILS.url,
  name: RouteConsultantConstants.CONSULTANT_DETAILS.name,
  component: ConsultantDetailsComponent,
  data: {'route': RouteConsultantConstants.CONSULTANT_DETAILS},
  params: {'id': null, 'code': null}
};

export const ConsultantStates: Ng2StateDeclaration[] = [
  CONSULTANT,
  CONSULTANT_MANAGEMENT,
  CONSULTANT_DETAILS,
  NEW_CONSULTANT
];
