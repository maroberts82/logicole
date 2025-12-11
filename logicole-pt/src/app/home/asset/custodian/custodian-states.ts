import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteCustodianConstants} from './constants/route-custodian.constants';
import {CustodianComponent} from './custodian.component';
import {CustodianManagementComponent} from './custodian-management/custodian-management.component';
import {CustodianDetailsComponent} from './views/custodian-details/custodian-details.component';
import {CustodianNewComponent} from './views/custodian-new/custodian-new.component';

export const CUSTODIAN: Ng2StateDeclaration = {
  url: RouteCustodianConstants.CUSTODIAN_ROOT.url,
  name: RouteCustodianConstants.CUSTODIAN_ROOT.name,
  abstract: true,
  component: CustodianComponent,
  data: {'route': RouteCustodianConstants.CUSTODIAN_ROOT}
};

export const CUSTODIAN_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteCustodianConstants.CUSTODIAN_MANAGEMENT.url,
  name: RouteCustodianConstants.CUSTODIAN_MANAGEMENT.name,
  component: CustodianManagementComponent,
  data: {'route': RouteCustodianConstants.CUSTODIAN_MANAGEMENT}
};

export const CUSTODIAN_DETAILS: Ng2StateDeclaration = {
  url: RouteCustodianConstants.CUSTODIAN_DETAILS.url,
  name: RouteCustodianConstants.CUSTODIAN_DETAILS.name,
  component: CustodianDetailsComponent,
  data: {'route': RouteCustodianConstants.CUSTODIAN_DETAILS},
  params: {
    'id': null
  }
};

export const CUSTODIAN_NEW: Ng2StateDeclaration = {
  url: RouteCustodianConstants.CUSTODIAN_NEW.url,
  name: RouteCustodianConstants.CUSTODIAN_NEW.name,
  component: CustodianNewComponent,
  data: {'route': RouteCustodianConstants.CUSTODIAN_NEW}
};

export const CustodianStates: Ng2StateDeclaration[] = [
  CUSTODIAN,
  CUSTODIAN_MANAGEMENT,
  CUSTODIAN_DETAILS,
  CUSTODIAN_NEW
];
