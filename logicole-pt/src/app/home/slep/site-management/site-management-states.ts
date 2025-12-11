import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {SlepSiteManagementComponent} from './site-management.component';
import {AddSiteComponent} from './add-site/add-site.component';
import {EditSiteComponent} from './edit-site/edit-site.component';

export class SiteManagementStates {

  public static SLEP_SITE_MANAGEMENT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_SITE_MANAGEMENT.url,
    name: RouteConstants.SLEP_SITE_MANAGEMENT.name,
    component: SlepSiteManagementComponent,
    data: {'route': RouteConstants.SLEP_SITE_MANAGEMENT}
  };
  public static SLEP_ADD_SITE: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_SITE.url,
    name: RouteConstants.SLEP_ADD_SITE.name,
    component: AddSiteComponent,
    data: {'route': RouteConstants.SLEP_ADD_SITE}
  };
  public static SLEP_EDIT_SITE: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_EDIT_SITE.url,
    name: RouteConstants.SLEP_EDIT_SITE.name,
    component: EditSiteComponent,
    data: {'route': RouteConstants.SLEP_EDIT_SITE},
    params: {
      'slepSite': null
    }
  };
}
