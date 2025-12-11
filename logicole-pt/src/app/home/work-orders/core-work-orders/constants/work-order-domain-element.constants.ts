import {WorkOrderDomain} from '../../models/work-order-domain.enum';
import {ElementConstants} from '../../../../constants';

export class WorkOrderDomainElementConstants {
  // TODO - these should be ElementConstants
  public static readonly CORE_WORK_ORDER_DETAILS_ASSOCIATED_RECORDS = 'core.workOrderDetails.associatedRecords';
  public static readonly CORE_WORK_ORDER_DETAILS_ASSOCIATED_WORK_ORDERS = 'core.workOrderDetails.associatedWorkOrders';
  public static readonly CORE_WORK_ORDER_DETAILS_NOTES = 'core.workOrderDetails.notes';
  public static readonly CORE_WORK_ORDER_DETAILS_ATTACHMENTS = 'core.workOrderDetails.attachments';
  public static readonly CORE_WORK_ORDER_DETAILS_ASSOCIATED_PROJECT_REQUIREMENTS = 'core.workOrderDetails.associatedProjectRequirements';
  public static readonly CORE_WORK_ORDER_DETAILS_PARTS_MATERIAL = 'core.workOrderDetails.partsMaterial';
  public static readonly CORE_WORK_ORDER_DETAILS_FIELD_DESCRIPTION = 'core.workOrderDetails.description';
  // Header
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_EDIT = ElementConstants.WORK_ORDERS_EDIT_QUALITY; // TODO - to support legacy FM permissions
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_WORK_ORDER_NUMBER = 'core.workOrderDetails.header.field.workOrderNumber';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_DMLSS_WORK_REQUEST_NUMBER = 'core.workOrderDetails.header.field.dmlssWorkRequestNumber';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_STATUS = 'core.workOrderDetails.header.field.status';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_QUALITY_CONTROL = 'core.workOrderDetails.header.field.qualityControl';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_QUALITY_ASSURANCE = 'core.workOrderDetails.header.field.qualityAssurance';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_EXTERNAL_WORK_ORDER_ID = 'core.workOrderDetails.header.field.externalWorkOrderId';
  public static readonly CORE_WORK_ORDER_DETAILS_HEADER_FIELD_SERVICE_REQUEST = 'core.workOrderDetails.header.field.serviceREquest';

  public static readonly MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_MAIN = 'medicalEquipment.workOrderDetails.main';
  public static readonly MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_WORK_ACTIONS = 'medicalEquipment.workOrderDetails.workActions';
  public static readonly MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_ASSOCIATED_RECORDS = 'medicalEquipment.workOrderDetails.associatedRecords';
  public static readonly MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_PARTS_MATERIALS = 'medicalEquipment.workOrderDetails.partsMaterials';
  public static readonly MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_ESTIMATE = 'medicalEquipment.workOrderDetails.estimate';

  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_DETAILS = 'realProperty.workOrderDetails.details';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_EQUIPMENT = 'realProperty.workOrderDetails.equipment';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_SPACE = 'realProperty.workOrderDetails.space';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_COSTS_ASSIGNMENT = 'realProperty.workOrderDetails.costsAssignment';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_IMPACTS = 'realProperty.workOrderDetails.impacts';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_PARTS_MATERIAL = 'realProperty.workOrderDetails.partsMaterial';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_WORKFLOW_HISTORY = 'realProperty.workOrderDetails.workflowHistory';
  public static readonly REAL_PROPERTY_WORK_ORDER_DETAILS_SURVEY = 'realProperty.workOrderDetails.survey';

  public static readonly MEDICAL_EQUIPMENT = [
    // Header
    // Main
    WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_MAIN,
    // Work Actions
    WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_WORK_ACTIONS,
    // Estimate
    WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_ESTIMATE,
    // Associated Records
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ASSOCIATED_RECORDS,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ASSOCIATED_WORK_ORDERS,
    // Notes
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_NOTES,
    // Parts & Materials
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_PARTS_MATERIAL,
    WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS_PARTS_MATERIALS,
    // Attachments
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ATTACHMENTS

  ];
  public static readonly REAL_PROPERTY = [
    // Header
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_EDIT,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_WORK_ORDER_NUMBER,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_DMLSS_WORK_REQUEST_NUMBER,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_STATUS,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_QUALITY_CONTROL,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_QUALITY_ASSURANCE,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_EXTERNAL_WORK_ORDER_ID,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_HEADER_FIELD_SERVICE_REQUEST,
    // Details
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_DETAILS,
    // Equipment
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_EQUIPMENT,
    // Space
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_SPACE,
    // Costs / Assignment
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_COSTS_ASSIGNMENT,
    // Impacts
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_IMPACTS,
    // Parts & Materials
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_PARTS_MATERIAL,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_PARTS_MATERIAL,
    // Associated Records
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ASSOCIATED_RECORDS,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ASSOCIATED_WORK_ORDERS,
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ASSOCIATED_PROJECT_REQUIREMENTS,
    // Workflow History
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_WORKFLOW_HISTORY,
    // Survey
    WorkOrderDomainElementConstants.REAL_PROPERTY_WORK_ORDER_DETAILS_SURVEY,
    // Notes
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_NOTES,
    // Attachments
    WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_ATTACHMENTS
  ];
  public static readonly CORE = [];
  public static readonly CONFIGURATION = {
    [WorkOrderDomain.MEDICAL_EQUIPMENT]: WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT,
    [WorkOrderDomain.REAL_PROPERTY]: WorkOrderDomainElementConstants.REAL_PROPERTY,
    [WorkOrderDomain.CORE]: WorkOrderDomainElementConstants.CORE
  };

  public static readonly MEDICAL_EQUIPMENT_CONFIGURATIONS: Map<string, WorkOrderDomainElementConfiguration>
    = new Map<string, WorkOrderDomainElementConfiguration>([
    [WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_PARTS_MATERIAL, {label: 'Parts and Materials'}]
  ]);

  public static readonly CORE_CONFIGURATIONS: Map<string, WorkOrderDomainElementConfiguration>
    = new Map<string, WorkOrderDomainElementConfiguration>([
    [WorkOrderDomainElementConstants.CORE_WORK_ORDER_DETAILS_PARTS_MATERIAL, {label: 'Parts/Material'}]
  ]);

  public static readonly ELEMENT_DOMAIN_CONFIGURATION: Map<string, Map<string, WorkOrderDomainElementConfiguration>>
    = new Map<WorkOrderDomain, Map<string, WorkOrderDomainElementConfiguration>>([
      [WorkOrderDomain.MEDICAL_EQUIPMENT, WorkOrderDomainElementConstants.MEDICAL_EQUIPMENT_CONFIGURATIONS],
      [WorkOrderDomain.CORE, WorkOrderDomainElementConstants.CORE_CONFIGURATIONS]
    ]
  );
}

export class WorkOrderDomainElementConfiguration {
  public label: string;
  public isRequired?: boolean;
  public isReadOnly?: boolean;
}
