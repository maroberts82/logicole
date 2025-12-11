import {NavigationConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ElementUtilitiesConstants} from './element-utilities.constants';

export class RouteUtilitiesConstants {

  public static readonly UTILITIES_ROOT: RouteInfo = {
    url: '/utilities',
    name: 'home.utilities',
    breadcrumb: 'Utilities',
    parent: RouteConstants.HOME_ROOT,
    perm: ElementUtilitiesConstants.UTILITIES,
    navigationId: NavigationConstants.UTIL_NAV_ID
  };

  public static readonly BUSINESS_CONTACTS: RouteInfo = {
    url: '/businessContacts',
    name: 'home.utilities.businessContacts',
    breadcrumb: 'Business Contacts',
    parent: RouteUtilitiesConstants.UTILITIES_ROOT,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.BUSINESS_CONTACTS,
    selectionText: 'Business Contacts'
  };

  public static readonly NEW_BUSINESS_CONTACT: RouteInfo = {
    url: '/newBusinessContact',
    name: 'home.utilities.businessContacts.newBusinessContact',
    parent: RouteUtilitiesConstants.BUSINESS_CONTACTS,
    breadcrumb: 'New Business Contact',
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.BUSINESS_CONTACT_CREATE,
    selectionText: 'New Business Contact'
  };

  public static readonly BUSINESS_CONTACT_DETAILS: RouteInfo = {
    url: '/businessContactDetails',
    name: 'home.utilities.businessContacts.businessContactDetails',
    parent: RouteUtilitiesConstants.BUSINESS_CONTACTS,
    breadcrumb: 'Business Contact Details',
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.BUSINESS_CONTACT_DETAILS,
    selectionText: 'Business Contact Details'
  };

  public static readonly CUSTOM_FIELDS: RouteInfo = {
    url: '/customFields',
    name: 'home.utilities.customFields',
    breadcrumb: 'Custom Fields',
    parent: RouteUtilitiesConstants.UTILITIES_ROOT,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.CUSTOM_FIELDS_VIEW,
    selectionText: 'Custom Fields'
  };

  public static TAG_MANAGEMENT: RouteInfo = {
    url: '/tagManagement',
    name: 'home.utilities.tagManagement',
    breadcrumb: 'Tag Management',
    parent: RouteUtilitiesConstants.UTILITIES_ROOT,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.TAG_MANAGEMENT,
    selectionText: 'Tag Management',
  };

  public static readonly TRANSACTION_HISTORY_SHELL: RouteInfo = {
    url: '/transactionHistory',
    name: 'home.utilities.transactionHistory',
    breadcrumb: 'Transaction History',
    parent: RouteUtilitiesConstants.UTILITIES_ROOT,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.TRANSACTION_HISTORY_SHELL,
    selectionText: 'Transaction History',
  };

  public static readonly TRANSACTION_HISTORY_DETAILS: RouteInfo = {
    url: '/transactionHistoryDetails',
    name: 'home.utilities.transactionHistory.details',
    breadcrumb: 'Transaction History Details',
    parent: RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.TRANSACTION_HISTORY_SHELL
  };

  public static readonly EQUIPMENT_ARCHIVE_TRANSACTION_DETAILS: RouteInfo = {
    url: '/equipmentArchiveTransactionDetails',
    name: 'home.utilities.transactionHistory.equipmentArchiveTransactionDetails',
    breadcrumb: 'Equipment Archive Transaction Details',
    parent: RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.TRANSACTION_HISTORY_SHELL
  };

  public static readonly MM_ARCHIVE_TRANSACTION_DETAILS: RouteInfo = {
    url: '/mmArchiveTransactionHistoryDetails',
    name: 'home.utilities.transactionHistory.mmArchiveTransactionDetails',
    breadcrumb: 'Materiel Management Archive Transaction Details',
    parent: RouteUtilitiesConstants.TRANSACTION_HISTORY_SHELL,
    navigationId: NavigationConstants.UTIL_NAV_ID,
    perm: ElementUtilitiesConstants.TRANSACTION_HISTORY_SHELL
  };
}
