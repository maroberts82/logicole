import {Ng2StateDeclaration} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {ReferenceDataLookupComponent} from './view/reference-data-lookup/reference-data-lookup.component';
import {SkillComponent} from '../../../common-components/lc-reference-data/skill/skill.component';
import {CmmsExpenseCenterComponent} from './component/work-orders/cmms-expense-center/cmms-expense-center.component';
import {WorkOrderTypeComponent} from './component/work-orders/work-order-type/work-order-type.component';
import {PriorityGroupComponent} from './component/work-orders/priority-group/priority-group.component';
import {ClassificationTypeComponent} from './component/work-orders/classification-type/classification-type.component';
import {GenericPartsComponent} from './component/maintenance-procedures/generic-parts/generic-parts.component';
import {TestEquipmentSpecialToolsComponent} from './component/maintenance-procedures/test-equipment-special-tools/test-equipment-special-tools.component';
import {MiscellaneousSuppliesComponent} from './component/maintenance-procedures/miscellaneous-supplies/miscellaneous-supplies.component';
import {SpecialCharactersComponent} from './component/maintenance-procedures/special-characters/special-characters.component';
import {MasterTrainingComponent} from './component/personnel/master-training/master-training.component';

export const REFERENCE_DATA_MODULE: Ng2StateDeclaration = {
  name: RouteConstants.MAINTENANCE_REFERENCE_DATA.name + '.**',
  url: RouteConstants.MAINTENANCE_REFERENCE_DATA.url,
  loadChildren: () => import('app/home/maintenance/reference-data/reference-data.module').then(m => m.ReferenceDataModule)
};

export const MAINTENANCE_REFERENCE_DATA: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_REFERENCE_DATA.url,
  name: RouteConstants.MAINTENANCE_REFERENCE_DATA.name,
  component: ReferenceDataLookupComponent,
  data: {'route': RouteConstants.MAINTENANCE_REFERENCE_DATA}
};

export const WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE.url,
  name: RouteConstants.WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE.name,
  component: ClassificationTypeComponent,
  data: {'route': RouteConstants.WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE}
};

export const WORK_ORDER_LOOKUP_PRIORITY_GROUP: Ng2StateDeclaration = {
  url: RouteConstants.WORK_ORDER_LOOKUP_PRIORITY_GROUP.url,
  name: RouteConstants.WORK_ORDER_LOOKUP_PRIORITY_GROUP.name,
  component: PriorityGroupComponent,
  data: {'route': RouteConstants.WORK_ORDER_LOOKUP_PRIORITY_GROUP}
};

export const WORK_ORDER_LOOKUP_WORK_ORDER_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.WORK_ORDER_LOOKUP_WORK_ORDER_TYPE.url,
  name: RouteConstants.WORK_ORDER_LOOKUP_WORK_ORDER_TYPE.name,
  component: WorkOrderTypeComponent,
  data: {'route': RouteConstants.WORK_ORDER_LOOKUP_WORK_ORDER_TYPE}
};

export const WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER: Ng2StateDeclaration = {
  url: RouteConstants.WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER.url,
  name: RouteConstants.WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER.name,
  component: CmmsExpenseCenterComponent,
  data: {'route': RouteConstants.WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER}
};

export const WORK_ORDER_LOOKUP_SHOPS: Ng2StateDeclaration = {
  url: RouteConstants.WORK_ORDER_LOOKUP_SHOPS.url,
  name: RouteConstants.WORK_ORDER_LOOKUP_SHOPS.name,
  component: SkillComponent,
  data: {'route': RouteConstants.WORK_ORDER_LOOKUP_SHOPS}
};

export const MAINTENANCE_PROCEDURE_GENERIC_PARTS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_PROCEDURE_GENERIC_PARTS.url,
  name: RouteConstants.MAINTENANCE_PROCEDURE_GENERIC_PARTS.name,
  component: GenericPartsComponent,
  data: {'route': RouteConstants.MAINTENANCE_PROCEDURE_GENERIC_PARTS}
};

export const MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS.url,
  name: RouteConstants.MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS.name,
  component: TestEquipmentSpecialToolsComponent,
  data: {'route': RouteConstants.MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS}
};

export const MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES.url,
  name: RouteConstants.MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES.name,
  component: MiscellaneousSuppliesComponent,
  data: {'route': RouteConstants.MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES}
};

export const MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS.url,
  name: RouteConstants.MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS.name,
  component: SpecialCharactersComponent,
  data: {'route': RouteConstants.MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS}
};

export const MAINTENANCE_MASTER_TRAINING: Ng2StateDeclaration = {
  url: RouteConstants.MAINTENANCE_MASTER_TRAINING.url,
  name: RouteConstants.MAINTENANCE_MASTER_TRAINING.name,
  component: MasterTrainingComponent,
  data: {'route': RouteConstants.MAINTENANCE_MASTER_TRAINING}
};

export const ReferenceDataStates = [
  MAINTENANCE_REFERENCE_DATA,
  WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE,
  WORK_ORDER_LOOKUP_PRIORITY_GROUP,
  WORK_ORDER_LOOKUP_WORK_ORDER_TYPE,
  WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER,
  WORK_ORDER_LOOKUP_SHOPS,
  MAINTENANCE_PROCEDURE_GENERIC_PARTS,
  MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS,
  MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES,
  MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS,
  MAINTENANCE_MASTER_TRAINING
];
