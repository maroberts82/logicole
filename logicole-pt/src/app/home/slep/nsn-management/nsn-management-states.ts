import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {NsnManagementComponent} from './nsn-management.component';
import {AddNsnComponent} from './add-nsn/add-nsn.component';
import {EditNsnComponent} from './edit-nsn/edit-nsn.component';

export class NsnManagementStates {

  public static SLEP_NSN_MANAGEMENT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_NSN_MANAGEMENT.url,
    name: RouteConstants.SLEP_NSN_MANAGEMENT.name,
    component: NsnManagementComponent,
    data: {'route': RouteConstants.SLEP_NSN_MANAGEMENT}
  };
  public static SLEP_ADD_NSN: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_NSN.url,
    name: RouteConstants.SLEP_ADD_NSN.name,
    component: AddNsnComponent,
    data: {'route': RouteConstants.SLEP_ADD_NSN}
  };
  public static SLEP_EDIT_NSN: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_EDIT_NSN.url,
    name: RouteConstants.SLEP_EDIT_NSN.name,
    component: EditNsnComponent,
    data: {'route': RouteConstants.SLEP_EDIT_NSN}
  };
}
