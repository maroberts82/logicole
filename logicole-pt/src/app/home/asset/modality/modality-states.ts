import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteModalityConstants} from './constants/route-modality.constants';
import {ModalityComponent} from './modality.component';
import {ModalityManagementComponent} from './views/modality-management/modality-management.component';
import {ModalityDetailsComponent} from './views/modality-details/modality-details.component';
import {NewModalityComponent} from './views/new-modality/new-modality.component';

export const MODALITY: Ng2StateDeclaration = {
  url: RouteModalityConstants.MODALITY_ROOT.url,
  name: RouteModalityConstants.MODALITY_ROOT.name,
  abstract: true,
  component: ModalityComponent,
  data: {'route': RouteModalityConstants.MODALITY_ROOT}
};

export const MODALITY_DETAILS: Ng2StateDeclaration = {
  url: RouteModalityConstants.MODALITY_DETAILS.url,
  name: RouteModalityConstants.MODALITY_DETAILS.name,
  component: ModalityDetailsComponent,
  data: {'route': RouteModalityConstants.MODALITY_DETAILS},
  params: {'id': null, 'code': null}
};


export const MODALITY_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteModalityConstants.MODALITY_MANAGEMENT.url,
  name: RouteModalityConstants.MODALITY_MANAGEMENT.name,
  component: ModalityManagementComponent,
  data: {'route': RouteModalityConstants.MODALITY_MANAGEMENT}
};

export const NEW_MODALITY: Ng2StateDeclaration = {
  url: RouteModalityConstants.NEW_MODALITY.url,
  name: RouteModalityConstants.NEW_MODALITY.name,
  component: NewModalityComponent,
  data: {'route': RouteModalityConstants.NEW_MODALITY}
};

export const ModalityStates: Ng2StateDeclaration[] = [
  MODALITY,
  MODALITY_DETAILS,
  MODALITY_MANAGEMENT,
  NEW_MODALITY
];
