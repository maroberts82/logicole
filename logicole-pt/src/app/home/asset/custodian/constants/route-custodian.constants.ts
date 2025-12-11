import {NavigationConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ElementCustodianConstants} from './element-custodian.constants';

export class RouteCustodianConstants {

  public static readonly CUSTODIAN_ROOT: RouteInfo = {
    url: '/custodian',
    name: 'home.custodian',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };

  public static readonly CUSTODIAN_MANAGEMENT: RouteInfo = {
    url: '/custodianManagement',
    name: 'home.custodian.custodianManagement',
    breadcrumb: 'Custodian',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementCustodianConstants.ASSET_CUSTODIAN_VIEW,
    selectionText: 'Custodian'
  };

  public static readonly CUSTODIAN_DETAILS: RouteInfo = {
    url: '/:id',
    name: 'home.custodian.custodianManagement.details',
    breadcrumb: 'Details',
    parent: RouteCustodianConstants.CUSTODIAN_MANAGEMENT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementCustodianConstants.ASSET_CUSTODIAN_VIEW,
    selectionText: 'Details'
  };

  public static readonly CUSTODIAN_NEW: RouteInfo = {
    url: '/new',
    name: 'home.custodian.custodianManagement.new',
    breadcrumb: 'New Custodian',
    parent: RouteCustodianConstants.CUSTODIAN_MANAGEMENT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementCustodianConstants.ASSET_CUSTODIAN_CREATE,
    selectionText: 'New Custodian'
  };
}
