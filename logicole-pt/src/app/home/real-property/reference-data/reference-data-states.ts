import {RouteConstants} from '@lc-constants/*';
import {CapitalImprovementReasonComponent} from './plans-projects-lookup/components/capital-improvement/capital-improvement-reason.component';
import {ProjectMilestoneListComponent} from './plans-projects-lookup/components/project-milestone/project-milestone-list.component';
import {ProjectCodeComponent} from './plans-projects-lookup/components/project-code/project-code.component';
import {ProjectTypeComponent} from './plans-projects-lookup/components/project-type/project-type.component';
import {RpirProjectTypeComponent} from './plans-projects-lookup/components/rpir-project-type/rpir-project-type.component';
import {CleaningRequirementComponent} from './space-management-lookup/components/cleaning-requirement/cleaning-requirement.component';
import {SpaceHazardTypesComponent} from './space-management-lookup/components/space-hazard-types/space-hazard-types.component';
import {ZoneTypeComponent} from './space-management-lookup/components/zone-type/zone-type.component';
import {SpaceTypeComponent} from './space-management-lookup/components/space-type/space-type.component';
import {AttributeTypeComponent} from './space-management-lookup/components/attribute-type/attribute-type.component';
import {RequirementCategoryComponent} from './requirements-lookup/components/requirement-category/requirement-category.component';
import {RequirementCodeComponent} from './requirements-lookup/components/requirement-code/requirement-code.component';
import {RequirementExecutionMethodComponent} from './requirements-lookup/components/requirement-execution-method/requirement-execution-method.component';
import {RequirementTypeComponent} from './requirements-lookup/components/requirement-type/requirement-type.component';
import {RequirementWorkMethodComponent} from './requirements-lookup/components/requirement-work-method/requirement-work-method.component';
import {PaintTypeComponent} from './sections-lookup/components/paint-type/paint-type.component';
import {ComponentSubtypeComponent} from './sections-lookup/components/component-sub-type/component-sub-type.component';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {ComponentSubtypeHierarchyComponent} from './sections-lookup/components/component-subtype-hierarchy/component-subtype-hierarchy.component';
import {FloorPlanLayerComponent} from './drawing-management-lookup/components/floor-plan-layer/floor-plan-layer.component';
import {RealPropertyReferenceDataComponent} from './real-property-reference-data/real-property-reference-data.component';
import {DmisIdComponent} from './facility-management-lookup/components/dmis-id/dmis-id.component';
import {FacilityAttributeComponent} from './facility-management-lookup/components/facility-attribute/facility-attribute.component';
import {ComponentSubtypeUnitComponent} from './sections-lookup/components/component-subtype-unit/component-subtype-unit.component';


export const REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT.url,
  name: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT.name,
  component: CapitalImprovementReasonComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT},
};

export const REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE.url,
  name: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE.name,
  component: ProjectMilestoneListComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE},
};

export const REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE.url,
  name: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE.name,
  component: ProjectCodeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE},
};

export const REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE.url,
  name: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE.name,
  component: ProjectTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE},
};

export const REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE.url,
  name: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE.name,
  component: RpirProjectTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE},
};

export const REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS.name,
  component: CleaningRequirementComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS}
};

export const REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES.name,
  component: SpaceHazardTypesComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES}
};

export const REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES.name,
  component: ZoneTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES}
};

export const REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES.name,
  component: SpaceTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES}
};
export const REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES.url,
  name: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES.name,
  component: AttributeTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES}
};


export const REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY.name,
  component: RequirementCategoryComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY}
};

export const REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE.name,
  component: RequirementCodeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE}
};

export const REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD.name,
  component: RequirementExecutionMethodComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD}
};

export const REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE.name,
  component: RequirementTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE}
};

export const REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD.url,
  name: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD.name,
  component: RequirementWorkMethodComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD}
};

export const REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE.url,
  name: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE.name,
  component: PaintTypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE}
};

export const REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE.url,
  name: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE.name,
  component: ComponentSubtypeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE}
};

export const REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT.url,
  name: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT.name,
  component: ComponentSubtypeUnitComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT}
};

export const REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY.url,
  name: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY.name,
  component: ComponentSubtypeHierarchyComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY}
};

export const REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_LAYER_CATEGORY: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_FLOOR_PLAN_LAYER.url,
  name: RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_FLOOR_PLAN_LAYER.name,
  component: FloorPlanLayerComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_FLOOR_PLAN_LAYER},
};

export const REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID.url,
  name: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID.name,
  component: DmisIdComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID},
};

export const REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE.url,
  name: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE.name,
  component: FacilityAttributeComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE},
};

export const REAL_PROPERTY_REFERENCE_DATA: Ng2StateDeclaration = {
  url: RouteConstants.REAL_PROPERTY_REFERENCE_DATA.url,
  name: RouteConstants.REAL_PROPERTY_REFERENCE_DATA.name,
  component: RealPropertyReferenceDataComponent,
  data: {'route': RouteConstants.REAL_PROPERTY_REFERENCE_DATA},
};

export const ReferenceDataStates = [
  REAL_PROPERTY_REFERENCE_DATA,
  REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT,
  REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE,
  REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE,
  REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE,
  REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE,
  REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS,
  REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES,
  REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES,
  REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES,
  REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES,
  REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY,
  REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE,
  REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD,
  REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE,
  REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD,
  REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE,
  REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE,
  REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT,
  REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_LAYER_CATEGORY,
  REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY,
  REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID,
  REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE
];
