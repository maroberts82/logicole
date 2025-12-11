import {NavigationConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ElementModalityConstants} from './element-modality.constants';

export class RouteModalityConstants {

  public static readonly MODALITY_ROOT: RouteInfo = {
    url: '/modality',
    name: 'home.modality',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };

  public static readonly MODALITY_MANAGEMENT: RouteInfo = {
    url: '/modalityManagement',
    name: 'home.modality.modalityManagement',
    breadcrumb: 'Modality',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementModalityConstants.MODALITY_MANAGEMENT_SEARCH,
    selectionText: 'Modality'
  };

  public static readonly NEW_MODALITY: RouteInfo = {
    url: '/new',
    name: 'home.modality.modalityManagement.new',
    breadcrumb: 'New Modality',
    parent: RouteModalityConstants.MODALITY_MANAGEMENT,
    selectionText: 'New Modality'
  };

  public static readonly MODALITY_DETAILS: RouteInfo = {
    url: '/:id',
    name: 'home.modality.modalityManagement.details',
    breadcrumb: 'Modality Details',
    parent: RouteModalityConstants.MODALITY_MANAGEMENT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };
}
