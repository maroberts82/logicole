import {NavigationConstants, RouteConstants} from '@lc-constants/*';
import {ElementAssemblageConstants} from './element-assemblage.constants';

export interface RouteInfo {
  url: string;
  name: string; // dotted state
  perm?: string; // permission string
  breadcrumb?: string; // should have this unless in login area
  navigationId?: string; // dropdown parent area (NavigationConstant Order, Inventory, etc)
  shown?: boolean; // show or hide dropdown
  selectionText?: string; // dropdown text TODO use breadcrumb text ?
  dividerFollows?: boolean; // dropdown divider
  parent?: RouteInfo; // previous page: all except HOME_ROOT should have one
  clickEvent?: any; // a function name that is called on click (must reside in main-nav-selector.component.ts),
}

export class RouteAssemblageConstants {

  public static readonly ASSEMBLAGE_MANAGEMENT: RouteInfo = {
    url: '/assemblageManagement',
    name: 'home.assemblageManagement',
    breadcrumb: 'Assemblage Management',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblage Management',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW
  };

  public static readonly AUTHORITATIVE_ASSEMBLAGES: RouteInfo = {
    url: '/authoritativeAssemblages',
    name: 'home.assemblageManagement.authoritativeAssemblages',
    breadcrumb: 'Authoritative Assemblages',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Authoritative Assemblages',
    perm: ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_VIEW
  };

  public static readonly ASSEMBLAGES: RouteInfo = {
    url: '/assemblage',
    name: 'home.assemblageManagement.assemblage',
    breadcrumb: 'Assemblages',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Assemblages',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_MASS_UPDATE: RouteInfo = {
    url: '/assemblageMassUpdate',
    name: 'home.assemblageManagement.assemblageMassUpdate',
    breadcrumb: 'Assemblage Mass Update',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Assemblage Mass Update',
    perm: ElementAssemblageConstants.ASSEMBLAGE_MASS_UPDATE,
    dividerFollows: true
  };

  public static readonly ASSEMBLAGE_REFERENCE_DATA: RouteInfo = {
    url: '/referenceData',
    name: 'home.assemblageManagement.referenceData',
    breadcrumb: 'Reference Data',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Reference Data',
    perm: ElementAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_CRITICAL_CODE: RouteInfo = {
    url: '/criticalCode',
    name: 'home.assemblageManagement.referenceData.criticalCode',
    breadcrumb: 'Critical Code',
    parent: RouteAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    perm: ElementAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_DEFERRED_CODE: RouteInfo = {
    url: '/deferredCode',
    name: 'home.assemblageManagement.referenceData.deferredCode',
    breadcrumb: 'Deferred Code',
    parent: RouteAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    perm: ElementAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGES_NEW: RouteInfo = {
    url: '/new',
    name: 'home.assemblageManagement.assemblageNew',
    breadcrumb: 'New Assemblages',
    parent: RouteAssemblageConstants.ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'New Assemblages',
    perm: ElementAssemblageConstants.ASSEMBLAGE_NEW
  };

  public static readonly ASSEMBLAGE_ITEM_NEW: RouteInfo = {
    url: '/newItem',
    name: 'home.assemblageManagement.assemblageItemNew',
    breadcrumb: 'New Assemblage Item',
    parent: RouteAssemblageConstants.ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'New Assemblage Items',
    perm: ElementAssemblageConstants.ASSEMBLAGE_ITEM_NEW
  };

  public static readonly ASSEMBLAGE_DETAILS: RouteInfo = {
    url: '/details/:id',
    name: 'home.assemblageManagement.assemblage.assemblageDetails',
    breadcrumb: 'Details',
    parent: RouteAssemblageConstants.ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW,
    shown: false
  };

  public static readonly ASSEMBLAGE_CATALOG_ITEM_DETAILS: RouteInfo = {
    url: '/assemblageCatalogItemDetails',
    name: 'home.assemblageManagement.assemblage.assemblageDetails.assemblageCatalogItemDetails',
    breadcrumb: 'Assemblage Catalog Item Details',
    parent: RouteAssemblageConstants.ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
  };

  public static readonly ASSEMBLAGE_ASSET_INTERNAL_TRANSFER: RouteInfo = {
    url: '/assemblageAssetInternalTransfer',
    name: 'home.assemblageManagement.assemblage.assemblageDetails.assemblageAssetInternalTransfer',
    breadcrumb: 'Asset Internal Transfer',
    parent: RouteAssemblageConstants.ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
  };

  public static readonly AUTHORITATIVE_ASSEMBLAGE_DETAILS: RouteInfo = {
    url: '/details/:id',
    name: 'home.assemblageManagement.authoritativeAssemblages.authoritativeAssemblageDetails',
    breadcrumb: 'Details',
    parent: RouteAssemblageConstants.AUTHORITATIVE_ASSEMBLAGES,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW,
    shown: false
  };

  public static readonly ASSEMBLAGE_EQUIPMENT_REPORTING_CODE: RouteInfo = {
    url: '/equipmentReportingCode',
    name: 'home.assemblageManagement.referenceData.equipmentReportingCode',
    breadcrumb: 'Equipment Readiness Code',
    parent: RouteAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    perm: ElementAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_ALLOWANCE: RouteInfo = {
    url: '/assemblageAllowance',
    name: 'home.assemblageManagement.assemblageAllowance',
    breadcrumb: 'Assemblage Allowance',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Assemblage Allowance',
    perm: ElementAssemblageConstants.ASSEMBLAGE_ALLOWANCE,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_ALLOWANCE_UPLOAD: RouteInfo = {
    url: '/assemblageAllowanceUpload',
    name: 'home.assemblageManagement.assemblageAllowanceUpload',
    breadcrumb: 'Assemblage Allowance Upload',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Assemblage Allowance Upload',
    perm: ElementAssemblageConstants.ASSEMBLAGE_ALLOWANCE,
    dividerFollows: true
  };

  public static readonly ASSEMBLAGE_SHIPMENTS: RouteInfo = {
    url: '/assemblageShipments',
    name: 'home.assemblageManagement.assemblageShipments',
    breadcrumb: 'Assemblage Shipments',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    selectionText: 'Assemblage Shipments',
    perm: ElementAssemblageConstants.ASSEMBLAGE_SHIPMENTS,
    dividerFollows: true
  };

  public static readonly ASSEMBLAGE_ALLOWANCE_UPLOAD_CORRECTION: RouteInfo = {
    url: '/assemblageAllowanceUploadCorrection',
    name: 'home.assemblageManagement.assemblageAllowanceUploadCorrection',
    breadcrumb: 'Assemblage Allowance Upload Correction',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblage Allowance Upload Correction',
    perm: ElementAssemblageConstants.ASSEMBLAGE_ALLOWANCE
  };

  public static readonly SET_BUILDER: RouteInfo = {
    url: '/setBuilder',
    name: 'home.assemblageManagement.setBuilder',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
  };

  public static readonly VIEW_STAGING_RECORDS: RouteInfo = {
    url: '/viewStagingRecords',
    name: 'home.assemblageManagement.setBuilder.viewStagingRecords',
    breadcrumb: 'View Staging',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING,
    selectionText: 'Authoritative Assemblage - Builder',
    dividerFollows: true
  };

  public static readonly MOVE_RECORDS_TO_PRODUCTION: RouteInfo = {
    url: '/moveRecordsToProduction',
    name: 'home.assemblageManagement.setBuilder.moveRecordsToProduction',
    breadcrumb: 'Move Staging To Production',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING
  };

  public static readonly EDIT_STAGING_RECORD: RouteInfo = {
    url: '/editStagingRecord',
    name: 'home.assemblageManagement.setBuilder.viewStagingRecords.editStagingRecord',
    breadcrumb: 'Edit Authoritative Assemblage Staging',
    parent: RouteAssemblageConstants.VIEW_STAGING_RECORDS,
    navigationId: NavigationConstants.ADMIN_NAV_ID,
    perm: ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING,
  };

  public static readonly AUTHORITATIVE_ASSEMBLAGE_ITEM_NEW: RouteInfo = {
    url: '/newAuthoritativeAssemblageItem',
    name: 'home.assemblageManagement.setBuilder.viewStagingRecords.authoritativeAssemblageItemNew',
    breadcrumb: 'New Authoritative Assemblage Item',
    parent: RouteAssemblageConstants.EDIT_STAGING_RECORD,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'New Authoritative Assemblage Items',
    perm: ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING
  };

  public static readonly ASSEMBLAGE_COMMINGLED_CODE: RouteInfo = {
    url: '/commingledCode',
    name: 'home.assemblageManagement.referenceData.commingledCode',
    breadcrumb: 'Commingled Code',
    parent: RouteAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: true,
    perm: ElementAssemblageConstants.ASSEMBLAGE_REFERENCE_DATA_VIEW,
    dividerFollows: false
  };

  public static readonly ASSEMBLAGE_CART: RouteInfo = {
    url: '/assemblage-cart',
    name: 'home.assemblageManagement.assemblageCart',
    breadcrumb: 'Cart',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.ASSEMBLAGE_CART_VIEW,
    selectionText: 'Cart',
    dividerFollows: true,
    shown: true
  };

  public static readonly ASSEMBLAGE_CART_ITEM_DETAILS: RouteInfo = {
    url: '/assemblageCatalogItemDetails',
    name: 'home.assemblageManagement.assemblageCatalogItemDetails',
    breadcrumb: 'Assemblage Catalog Item Details',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
  };

  public static readonly ASSEMBLAGE_CART_CHECKOUT: RouteInfo = {
    url: '/assemblageCheckout',
    name: 'home.assemblageManagement.assemblageCart.assemblageCheckout',
    breadcrumb: 'Assemblage Checkout',
    parent: RouteAssemblageConstants.ASSEMBLAGE_CART,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
  };

  public static readonly ASSEMBLAGE_FUNDS_ASSOCIATION_MANAGEMENT: RouteInfo = {
    url: '/assemblage-funds-association-management',
    name: 'home.assemblageManagement.assemblageFundsAssociationManagement',
    breadcrumb: 'Funds Association',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    perm: ElementAssemblageConstants.ASSEMBLAGE_FUNDS_ASSOCIATION_MANAGEMENT,
    selectionText: 'Funds Association',
    dividerFollows: true,
    shown: true
  };

  public static readonly ASSEMBLAGE_FUND_VIEW: RouteInfo = {
    url: '/assemblage-fund-view',
    name: 'home.assemblageManagement.assemblageFundView',
    breadcrumb: 'View Fund',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'View Fund ',
    perm: ElementAssemblageConstants.ASSEMBLAGE_FUND_VIEW
  };

  public static readonly ASSEMBLAGE_CART_SUMMARY: RouteInfo = {
    url: '/assemblageCartSummary',
    name: 'home.assemblageManagement.assemblageCart.assemblageCheckout.assemblageCartSummary',
    breadcrumb: 'Assemblage Order Summary',
    parent: RouteAssemblageConstants.ASSEMBLAGE_CART_CHECKOUT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID
  };

  public static readonly ASSEMBLAGE_DASHBOARD_MISSING_BUILD_CONTROL_NUMBER: RouteInfo = {
    url: '/assemblage-dashboard-missing-bcn',
    name: 'home.assemblageManagement.assemblageDashboardMissingBcn',
    breadcrumb: 'Assemblages Missing Build Control Number',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblages Missing Build Control Number',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW
  };

  public static readonly ASSEMBLAGE_DASHBOARD_MISSING_INVENTORY_CYCLE: RouteInfo = {
    url: '/assemblage-dashboard-missing-inventory-cycle',
    name: 'home.assemblageManagement.assemblageDashboardMissingInventoryCycle',
    breadcrumb: 'Assemblages Missing Inventory Cycle',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblages Missing Inventory Cycle',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW
  };

  public static readonly ASSEMBLAGE_DASHBOARD_UPCOMING_INVENTORIES: RouteInfo = {
    url: '/assemblage-dashboard-upcoming-inventories',
    name: 'home.assemblageManagement.assemblageDashboardUpcomingInventories',
    breadcrumb: 'Assemblages with Upcoming Inventories',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblages with Upcoming Inventories',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW
  };

  public static readonly ASSEMBLAGE_DASHBOARD_MISSING_FUND: RouteInfo = {
    url: '/assemblage-dashboard-missing-fund',
    name: 'home.assemblageManagement.assemblageDashboardMissingFund',
    breadcrumb: 'Assemblages Missing Fund',
    parent: RouteAssemblageConstants.ASSEMBLAGE_MANAGEMENT,
    navigationId: NavigationConstants.ASSEMBLAGE_NAV_ID,
    shown: false,
    selectionText: 'Assemblages Missing Fund',
    perm: ElementAssemblageConstants.ASSEMBLAGE_VIEW
  };
}
