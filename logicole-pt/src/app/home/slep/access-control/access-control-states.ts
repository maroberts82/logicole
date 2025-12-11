import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {AccessControlComponent} from './access-control.component';

export class AccessControlStates {

  public static SLEP_ACCESS_CONTROL: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ACCESS_CONTROL.url,
    name: RouteConstants.SLEP_ACCESS_CONTROL.name,
    component: AccessControlComponent,
    data: {'route': RouteConstants.SLEP_ACCESS_CONTROL}
  };
}
