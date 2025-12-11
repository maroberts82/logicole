import {NavigationConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ElementMedicalEquipmentConstants} from './element-medical-equipment.constants';

export class RouteMedicalEquipmentConstants {

  public static readonly MEDICAL_EQUIPMENT_ROOT: RouteInfo = {
    url: '/medicalEquipment',
    name: 'home.medicalEquipment',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID
  };

  public static readonly MEDICAL_EQUIPMENT_MANAGEMENT: RouteInfo = {
    url: '/medicalEquipmentManagement',
    name: 'home.medicalEquipment.medicalEquipmentManagement',
    breadcrumb: 'Medical Equipment Records',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_SEARCH,
    selectionText: 'Medical Equipment Records'
  };

  public static readonly MEDICAL_EQUIPMENT_DETAILS: RouteInfo = {
    url: '/details',
    name: 'home.medicalEquipment.medicalEquipmentManagement.details',
    breadcrumb: 'Medical Equipment Details',
    parent: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    selectionText: 'Medical Equipment Details'
  };

  public static readonly MEDICAL_EQUIPMENT_GAIN: RouteInfo = {
    url: '/medicalEquipmentGain',
    name: 'home.medicalEquipment.medicalEquipmentGain',
    breadcrumb: 'Medical Equipment Gain',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_GAIN,
    selectionText: 'Medical Equipment Gain'
  };

  public static readonly MEDICAL_EQUIPMENT_LOSS_SELECT: RouteInfo = {
    url: '/medicalEquipmentLossSelect',
    name: 'home.medicalEquipment.medicalEquipmentLossSelect',
    breadcrumb: 'Medical Equipment Loss - Select',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_TRANSFER,
    selectionText: 'Medical Equipment Loss - Select'
  };

  public static readonly MEDICAL_EQUIPMENT_LOSS_CONFIRM: RouteInfo = {
    url: '/medicalEquipmentLossConfirm',
    name: 'home.medicalEquipment.medicalEquipmentLossConfirm',
    breadcrumb: 'Medical Equipment Loss - Confirm',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_LOSS,
    selectionText: 'Medical Equipment Loss'
  };

  public static readonly MEDICAL_EQUIPMENT_LOSS_RESULTS: RouteInfo = {
    url: '/medicalEquipmentLossResults',
    name: 'home.medicalEquipment.medicalEquipmentLossResults',
    breadcrumb: 'Medical Equipment Loss - Results',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_LOSS,
    selectionText: 'Medical Equipment Loss - Results'
  };

  public static readonly MEDICAL_EQUIPMENT_LOAN: RouteInfo = {
    url: '/medicalEquipmentLoan',
    name: 'home.medicalEquipment.medicalEquipmentLoan',
    breadcrumb: 'Medical Equipment Loan',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_VIEW,
    selectionText: 'Medical Equipment Loan'
  };

  public static readonly MEDICAL_EQUIPMENT_LOAN_DETAILS: RouteInfo = {
    url: '/details',
    name: 'home.medicalEquipment.medicalEquipmentLoan.details',
    breadcrumb: 'Medical Equipment Loan Details',
    parent: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    selectionText: 'Medical Equipment Loan Details'
  };

  public static readonly MEDICAL_EQUIPMENT_SOFTWARE: RouteInfo = {
    url: '/medicalEquipmentSoftwareManagement',
    name: 'home.medicalEquipment.medicalEquipmentSoftwareManagement',
    breadcrumb: 'Medical Equipment Software',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_SOFTWARE,
    selectionText: 'Medical Equipment Software'
  };

  public static readonly MEDICAL_EQUIPMENT_SOFTWARE_NEW: RouteInfo = {
    url: '/new',
    name: 'home.medicalEquipment.medicalEquipmentSoftwareManagement.new',
    breadcrumb: 'New Medical Equipment Software',
    parent: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    selectionText: 'New Medical Equipment Software'
  };

  public static readonly MEDICAL_EQUIPMENT_SOFTWARE_DETAILS: RouteInfo = {
    url: '/details',
    name: 'home.medicalEquipment.medicalEquipmentSoftwareManagement.details',
    breadcrumb: 'Medical Equipment Software Details',
    parent: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    selectionText: 'Medical Equipment Software Details'
  };

  public static readonly MEDICAL_EQUIPMENT_TRANSFER_SELECT: RouteInfo = {
    url: '/medicalEquipmentTransferSelect',
    name: 'home.medicalEquipment.medicalEquipmentTransferSelect',
    breadcrumb: 'Medical Equipment Transfer - Select',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_TRANSFER,
    selectionText: 'Medical Equipment Transfer - Select'
  };

  public static readonly MEDICAL_EQUIPMENT_TRANSFER_CONFIRM: RouteInfo = {
    url: '/medicalEquipmentTransferConfirm',
    name: 'home.medicalEquipment.medicalEquipmentTransferConfirm',
    breadcrumb: 'Medical Equipment Transfer - Confirm',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_TRANSFER,
    selectionText: 'Medical Equipment Transfer'
  };

  public static readonly MEDICAL_EQUIPMENT_TRANSFER_RESULTS: RouteInfo = {
    url: '/medicalEquipmentTransferResults',
    name: 'home.medicalEquipment.medicalEquipmentTransferResults',
    breadcrumb: 'Medical Equipment Transfer - Results',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_TRANSFER,
    selectionText: 'Medical Equipment Transfer - Results'
  };

  public static readonly MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM: RouteInfo = {
    url: '/medicalEquipmentBulkUpdateConfirm',
    name: 'home.medicalEquipment.medicalEquipmentBulkUpdateConfirm',
    breadcrumb: 'Bulk Update - Confirm',
    parent: RouteConstants.HOME_ROOT,
    navigationId: NavigationConstants.EQUIPMENT_MANAGEMENT_NAV_ID,
    perm: ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_BULK_UPDATE_CONFIRM,
    selectionText: 'Bulk Update - Confirm'
  };
}
