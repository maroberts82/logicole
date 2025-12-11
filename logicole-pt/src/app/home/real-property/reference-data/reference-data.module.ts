import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';

import {ReferenceDataRoutingModule} from './reference-data-routing.module';
import {FloorPlanLayerComponent} from './drawing-management-lookup/components/floor-plan-layer/floor-plan-layer.component';
import {CapitalImprovementReasonComponent} from './plans-projects-lookup/components/capital-improvement/capital-improvement-reason.component';
import {ProjectMilestoneListComponent} from './plans-projects-lookup/components/project-milestone/project-milestone-list.component';
import {ProjectCodeComponent} from './plans-projects-lookup/components/project-code/project-code.component';
import {ProjectTypeComponent} from './plans-projects-lookup/components/project-type/project-type.component';
import {RequirementCategoryComponent} from './requirements-lookup/components/requirement-category/requirement-category.component';
import {RequirementCodeComponent} from './requirements-lookup/components/requirement-code/requirement-code.component';
import {RequirementExecutionMethodComponent} from './requirements-lookup/components/requirement-execution-method/requirement-execution-method.component';
import {RequirementTypeComponent} from './requirements-lookup/components/requirement-type/requirement-type.component';
import {RequirementWorkMethodComponent} from './requirements-lookup/components/requirement-work-method/requirement-work-method.component';
import {ComponentSubtypeHierarchyComponent} from './sections-lookup/components/component-subtype-hierarchy/component-subtype-hierarchy.component';
import {ComponentSubtypeComponent} from './sections-lookup/components/component-sub-type/component-sub-type.component';
import {PaintTypeComponent} from './sections-lookup/components/paint-type/paint-type.component';
import {CleaningRequirementComponent} from './space-management-lookup/components/cleaning-requirement/cleaning-requirement.component';
import {SpaceHazardTypesComponent} from './space-management-lookup/components/space-hazard-types/space-hazard-types.component';
import {ZoneTypeComponent} from './space-management-lookup/components/zone-type/zone-type.component';
import {SpaceTypeComponent} from './space-management-lookup/components/space-type/space-type.component';
import {AttributeTypeComponent} from './space-management-lookup/components/attribute-type/attribute-type.component';
import {RealPropertyReferenceDataComponent} from './real-property-reference-data/real-property-reference-data.component';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {DmisIdComponent} from './facility-management-lookup/components/dmis-id/dmis-id.component';
import {FacilityAttributeComponent} from './facility-management-lookup/components/facility-attribute/facility-attribute.component';
import {ComponentSubtypeUnitComponent} from './sections-lookup/components/component-subtype-unit/component-subtype-unit.component';
import { RpirProjectTypeComponent } from './plans-projects-lookup/components/rpir-project-type/rpir-project-type.component';


@NgModule({
  declarations: [
    RealPropertyReferenceDataComponent,
    FloorPlanLayerComponent,
    CapitalImprovementReasonComponent,
    ProjectMilestoneListComponent,
    ProjectCodeComponent,
    ProjectTypeComponent,
    RequirementCategoryComponent,
    RequirementCodeComponent,
    RequirementExecutionMethodComponent,
    RequirementTypeComponent,
    RequirementWorkMethodComponent,
    ComponentSubtypeComponent,
    ComponentSubtypeHierarchyComponent,
    PaintTypeComponent,
    CleaningRequirementComponent,
    SpaceHazardTypesComponent,
    ZoneTypeComponent,
    SpaceTypeComponent,
    AttributeTypeComponent,
    DmisIdComponent,
    FacilityAttributeComponent,
    ComponentSubtypeUnitComponent,
    RpirProjectTypeComponent
  ],
  imports: [
    CommonModule,
    ReferenceDataRoutingModule,
    CommonComponentsModule.forRoot(),
    DirectivesModule,
    FormsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
  ]
})
export class ReferenceDataModule {
}

