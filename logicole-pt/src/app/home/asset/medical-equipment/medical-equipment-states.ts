import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteMedicalEquipmentConstants} from './constants/route-medical-equipment.constants';
import {MedicalEquipmentComponent} from './medical-equipment.component';
import {MedicalEquipmentManagementComponent} from './medical-equipment-management/medical-equipment-management.component';
import {MedicalEquipmentDetailsComponent} from './views/medical-equipment-details/medical-equipment-details.component';
import {MedicalEquipmentNewComponent} from './views/medical-equipment-new/medical-equipment-new.component';
import {MedicalEquipmentLoanDetailsComponent} from './views/medical-equipment-loan-details/medical-equipment-loan-details.component';
import {MedicalEquipmentLoanSearchComponent} from './views/medical-equipment-loan-search/medical-equipment-loan-search.component';
import {MedicalEquipmentSoftwareManagementComponent} from './views/medical-equipment-software-management/medical-equipment-software-management.component';
import {MedicalEquipmentSoftwareDetailsComponent} from './views/medical-equipment-software-details/medical-equipment-software-details.component';
import {BulkUpdateConfirmComponent} from './views/bulk-update-confirm/bulk-update-confirm.component';
import {TransferSelectComponent} from './views/medical-equipment-transfer/transfer-select/transfer-select.component';
import {TransferConfirmComponent} from './views/medical-equipment-transfer/transfer-confirm/transfer-confirm.component';
import {TransferResultsComponent} from './views/medical-equipment-transfer/transfer-results/transfer-results.component';
import {LossSelectComponent} from './views/medical-equipment-loss/loss-select/loss-select.component';
import {LossConfirmComponent} from './views/medical-equipment-loss/loss-confirm/loss-confirm.component';
import {LossResultsComponent} from './views/medical-equipment-loss/loss-results/loss-results.component';
import {MedicalEquipmentSoftwareNewComponent} from './views/medical-equipment-software-new/medical-equipment-software-new.component';


export const MEDICAL_EQUIPMENT: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_ROOT.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_ROOT.name,
  abstract: true,
  component: MedicalEquipmentComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_ROOT}
};

export const MEDICAL_EQUIPMENT_MANAGEMENT: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT.name,
  component: MedicalEquipmentManagementComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT}
};

export const MEDICAL_EQUIPMENT_DETAILS: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS.name,
  component: MedicalEquipmentDetailsComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS},
  params: {
    'id': null
  }
};

export const MEDICAL_EQUIPMENT_GAIN: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_GAIN.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_GAIN.name,
  component: MedicalEquipmentNewComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_GAIN},
};

export const MEDICAL_EQUIPMENT_LOSS_SELECT: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_SELECT.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_SELECT.name,
  component: LossSelectComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_SELECT},
  params: {
    'medicalEquipment': null,
    'medicalEquipmentLossRequest': null
  }
};

export const MEDICAL_EQUIPMENT_LOSS_CONFIRM: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_CONFIRM.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_CONFIRM.name,
  component: LossConfirmComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_CONFIRM},
  params: {
    'medicalEquipment': null,
    'medicalEquipmentLossRequest': null
  }
};

export const MEDICAL_EQUIPMENT_LOSS_RESULTS: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_RESULTS.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_RESULTS.name,
  component: LossResultsComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_RESULTS},
  params: {
    'medicalEquipment': null,
    'medicalEquipmentLossRequest': null
  }
};

export const MEDICAL_EQUIPMENT_LOAN: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN.name,
  component: MedicalEquipmentLoanSearchComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN},
};

export const MEDICAL_EQUIPMENT_LOAN_DETAILS: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_DETAILS.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_DETAILS.name,
  component: MedicalEquipmentLoanDetailsComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_DETAILS},
  params: {
    'id': null
  }
};

export const MEDICAL_EQUIPMENT_SOFTWARE: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE.name,
  component: MedicalEquipmentSoftwareManagementComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE}
};

export const MEDICAL_EQUIPMENT_SOFTWARE_NEW: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_NEW.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_NEW.name,
  component: MedicalEquipmentSoftwareNewComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_NEW}
};

export const MEDICAL_EQUIPMENT_SOFTWARE_DETAILS: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS.name,
  component: MedicalEquipmentSoftwareDetailsComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS},
  params: {
    'id': null
  }
};

export const MEDICAL_EQUIPMENT_TRANSFER_SELECT: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_SELECT.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_SELECT.name,
  component: TransferSelectComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_SELECT},
  params: {
    'medicalEquipment': null,
    'toOrganization': null,
    'toCustomer': null
  }
};

export const MEDICAL_EQUIPMENT_TRANSFER_CONFIRM: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_CONFIRM.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_CONFIRM.name,
  component: TransferConfirmComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_CONFIRM},
  params: {
    'medicalEquipment': null,
    'toOrganization': null,
    'toCustomer': null
  }
};

export const MEDICAL_EQUIPMENT_TRANSFER_RESULTS: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_RESULTS.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_RESULTS.name,
  component: TransferResultsComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_RESULTS},
  params: {
    'medicalEquipment': null,
    'toOrganization': null,
    'toCustomer': null
  }
};

export const MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM: Ng2StateDeclaration = {
  url: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM.url,
  name: RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM.name,
  component: BulkUpdateConfirmComponent,
  data: {'route': RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM},
  params: {
    'id': null
  }
};

export const MedicalEquipmentStates: Ng2StateDeclaration[] = [
  MEDICAL_EQUIPMENT,
  MEDICAL_EQUIPMENT_MANAGEMENT,
  MEDICAL_EQUIPMENT_DETAILS,
  MEDICAL_EQUIPMENT_GAIN,
  MEDICAL_EQUIPMENT_LOSS_SELECT,
  MEDICAL_EQUIPMENT_LOSS_CONFIRM,
  MEDICAL_EQUIPMENT_LOSS_RESULTS,
  MEDICAL_EQUIPMENT_LOAN,
  MEDICAL_EQUIPMENT_LOAN_DETAILS,
  MEDICAL_EQUIPMENT_SOFTWARE,
  MEDICAL_EQUIPMENT_SOFTWARE_NEW,
  MEDICAL_EQUIPMENT_SOFTWARE_DETAILS,
  MEDICAL_EQUIPMENT_TRANSFER_SELECT,
  MEDICAL_EQUIPMENT_TRANSFER_CONFIRM,
  MEDICAL_EQUIPMENT_TRANSFER_RESULTS,
  MEDICAL_EQUIPMENT_BULK_UPDATE_CONFIRM
];
