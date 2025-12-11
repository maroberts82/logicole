import {NavigationConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ElementConsultantConstants} from './element-consultant.constants';

export class RouteConsultantConstants {

  public static readonly CONSULTANT_ROOT: RouteInfo = {
    url: '/consultant',
    name: 'home.consultant',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };

  public static readonly CONSULTANT_MANAGEMENT: RouteInfo = {
    url: '/consultantManagement',
    name: 'home.consultant.consultantManagement',
    breadcrumb: 'Consultant',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementConsultantConstants.CONSULTANT_MANAGEMENT_VIEW,
    selectionText: 'Consultant'
  };

  public static readonly NEW_CONSULTANT: RouteInfo = {
    url: '/new',
    name: 'home.consultant.consultantManagement.new',
    breadcrumb: 'New Consultant',
    parent: RouteConsultantConstants.CONSULTANT_MANAGEMENT,
    selectionText: 'New Consultant'
  };

  public static readonly CONSULTANT_DETAILS: RouteInfo = {
    url: '/:id',
    name: 'home.consultant.consultantManagement.details',
    breadcrumb: 'Consultant Details',
    parent: RouteConsultantConstants.CONSULTANT_MANAGEMENT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };
}
