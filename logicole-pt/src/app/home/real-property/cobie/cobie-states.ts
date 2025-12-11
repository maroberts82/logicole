import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {COBieComponent} from './cobie.component';
import {COBieAdministrationComponent} from './views/cobie-administration/cobie-administration.component';
import {COBieDetailsComponent} from './views/cobie-details/cobie-details.component';

export const COBIE_ROOT: Ng2StateDeclaration = {
  url: RouteConstants.COBIE_ROOT.url,
  name: RouteConstants.COBIE_ROOT.name,
  component: COBieComponent,
  data: {'route': RouteConstants.COBIE_ROOT}
};

export const REAL_PROPERTY_COBIE_ADMINISTRATION: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_COBIE_ADMINISTRATION.url,
  name: RouteConstants.REAL_PROPERTY_COBIE_ADMINISTRATION.name,
  component: COBieAdministrationComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_COBIE_ADMINISTRATION}
};
export const REAL_PROPERTY_COBIE_DETAILS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_COBIE_DETAILS.url,
  name: RouteConstants.REAL_PROPERTY_COBIE_DETAILS.name,
  component: COBieDetailsComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_COBIE_DETAILS},
  params: {
    'cobieFileImport': null
  }
};

export const COBieStates = [
  COBIE_ROOT,
  REAL_PROPERTY_COBIE_ADMINISTRATION,
  REAL_PROPERTY_COBIE_DETAILS
];
