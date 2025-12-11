import {NgModule} from '@angular/core';
import {CommonModule, DecimalPipe} from '@angular/common';
import {SpaceOccupantDetailsComponent} from './views/space-occupant-details/space-occupant-details.component';
import {SpaceOccupantsCoreComponent} from './components/space-occupants-core/space-occupants-core.component';
import {SpaceOccupantDetailComponent} from './components/space-occupants-core/space-occupants-detail/space-occupants-detail.component';
import {SpaceOccupantsComponent} from './views/space-occupants/space-occupants.component';
import {SpaceOccupantsAddressComponent} from './components/space-occupants-address-tab-pane/space-occupants-address/space-occupants-address.component';
import {SpaceOccupantsAddressTabPaneComponent} from './components/space-occupants-address-tab-pane/space-occupants-address-tab-pane.component';
import {SpaceOccupantsRoomRecordComponent} from './components/space-occupants-room-record-tab-pane/space-occupants-room-record/space-occupants-room-record.component';
import {SpaceOccupantsRoomRecordTabPaneComponent} from './components/space-occupants-room-record-tab-pane/space-occupants-room-record-tab-pane.component';
import {SpaceDetailsComponent} from './views/space-details/space-details.component';
import {SpaceAttachmentsComponent} from './components/space-attachments/space-attachments.component';
import {SpaceDataComponent} from './components/space-data/space-data.component';
import {SpaceCoreComponent} from './components/space-core/space-core.component';
import {SpaceNotesComponent} from './components/space-notes/space-notes.component';
import {SpaceAdditionalComponent} from './components/space-core/space-additional/space-additional.component';
import {SpaceClassificationComponent} from './components/space-core/space-classification/space-classification.component';
import {SpaceCleaningRequirementsComponent} from './components/space-core/space-cleaning-requirements/space-cleaning-requirements.component';
import {SpaceDrawingComponent} from './components/space-drawing/space-drawing.component';
import {SpaceMeasurementComponent} from './components/space-core/space-measurement/space-measurement.component';
import {SpaceRecordAuditComponent} from './components/space-core/space-record-audit/space-record-audit.component';
import {SpaceAttributesComponent} from './components/space-data/space-attributes/space-attributes.component';
import {SpaceCommunicationsComponent} from './components/space-data/space-communications/space-communications.component';
import {SpaceDataDropsComponent} from './components/space-data/space-data-drops/space-data-drops.component';
import {SpaceOccupancyComponent} from './components/space-core/space-occupancy/space-occupancy.component';
import {SpaceHazardsComponent} from './components/space-hazards-tab-pane/space-hazards/space-hazards.component';
import {SpaceHazardsTabPaneComponent} from './components/space-hazards-tab-pane/space-hazards-tab-pane.component';
import {SpaceGraphicalSearchComponent} from './views/space-graphical-search/space-graphical-search.component';
import {SpaceBulkUpdateSelectFieldsComponent} from './components/space-bulk-update/space-bulk-update-select-fields/space-bulk-update-select-fields.component';
import {SpaceBulkUpdateConfirmComponent} from './components/space-bulk-update/space-bulk-update-confirm/space-bulk-update-confirm.component';
import {SpaceBulkUpdateHazardsComponent} from './components/space-bulk-update/space-bulk-update-hazards/space-bulk-update-hazards.component';
import {SpaceBulkUpdateAttributesComponent} from './components/space-bulk-update/space-bulk-update-attributes/space-bulk-update-attributes.component';
import {SpaceBulkUpdateFloorComponent} from './components/space-bulk-update/space-bulk-update-floor/space-bulk-update-floor.component';
import {SpaceBulkUpdateZonesComponent} from './components/space-bulk-update/space-bulk-update-zones/space-bulk-update-zones.component';
import {SpaceBulkUpdateSharedOccupancyComponent} from './components/space-bulk-update/space-bulk-update-shared-occupancy/space-bulk-update-shared-occupancy.component';
import {SpaceBulkUpdateNameComponent} from './components/space-bulk-update/space-bulk-update-name/space-bulk-update-name.component';
import {SpaceBulkUpdateCurrentRoomTypeAndCodeComponent} from './components/space-bulk-update/space-bulk-update-current-room-type-and-code/space-bulk-update-current-room-type-and-code.component';
import {SpaceBulkUpdateCategoryCodeComponent} from './components/space-bulk-update/space-bulk-update-category-code/space-bulk-update-category-code.component';
import {SpaceBulkUpdateTagComponent} from './components/space-bulk-update/space-bulk-update-tag/space-bulk-update-tag.component';
import {SpaceBulkUpdateVacantComponent} from './components/space-bulk-update/space-bulk-update-vacant/space-bulk-update-vacant.component';
import {SpaceBulkUpdateCleaningRequirementComponent} from './components/space-bulk-update/space-bulk-update-cleaning-requirement/space-bulk-update-cleaning-requirement.component';
import {SpaceBulkUpdateAuditDataComponent} from './components/space-bulk-update/space-bulk-update-audit-data/space-bulk-update-audit-data.component';
import {SpaceBulkUpdateDmisComponent} from './components/space-bulk-update/space-bulk-update-dmis/space-bulk-update-dmis.component';
import {SpaceBulkUpdateDesignRoomTypeAndCodeComponent} from './components/space-bulk-update/space-bulk-update-design-room-type-and-code/space-bulk-update-design-room-type-and-code.component';
import {SpaceBulkUpdateSignageNameComponent} from './components/space-bulk-update/space-bulk-update-signage-name/space-bulk-update-signage-name.component';
import {SpaceBulkUpdateResultsComponent} from './components/space-bulk-update/space-bulk-update-results/space-bulk-update-results.component';
import {SpaceRelatedRecordsTabPaneComponent} from './components/space-related-records-tab-pane/space-related-records-tab-pane.component';
import {SpaceAssetsComponent} from './components/space-related-records-tab-pane/space-assets/space-assets.component';
import {SpaceProjectsComponent} from './components/space-related-records-tab-pane/space-projects/space-projects.component';
import {SpaceWorkOrdersComponent} from './components/space-related-records-tab-pane/space-work-orders/space-work-orders.component';
import {SpaceRequirementsComponent} from './components/space-related-records-tab-pane/space-requirements/space-requirements.component';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {UIRouterModule} from '@uirouter/angular';
import {SpaceBulkUpdatePrimaryOccupantComponent} from './components/space-bulk-update/space-bulk-update-primary-occupant/space-bulk-update-primary-occupant.component';
import {NewSpaceComponent} from './views/new-space/new-space.component';
import {NewSpaceOccupantComponent} from './views/new-space-occupant/new-space-occupant.component';
import {SpaceComponentModule} from './space-component.module';
import {SpaceComponent} from './space.component';
import {SpaceRoutingModule} from './space-routing.module';
import {DrawingDetailsComponent} from './views/drawing-details/drawing-details.component';
import {DrawingSpaceRecordsPaneComponent} from './views/drawing-details/components/drawing-space-records-pane/drawing-space-records-pane.component';
import {DrawingAddRoomsResultsComponent} from './views/drawing-add-rooms/drawing-add-rooms-results/drawing-add-rooms-results.component';
import {DrawingAddRoomsComponent} from './views/drawing-add-rooms/drawing-add-rooms.component';
import {DrawingConversionNotesPaneComponent} from './views/drawing-details/components/drawing-conversion-notes-pane/drawing-conversion-notes-pane.component';
import {DrawingDetailsHeaderComponent} from './views/drawing-details/components/drawing-details-header/drawing-details-header.component';
import {DrawingDetailsPaneComponent} from './views/drawing-details/components/drawing-details-pane/drawing-details-pane.component';
import {DrawingDiscrepancyPaneComponent} from './views/drawing-details/components/drawing-discrepancy-pane/drawing-discrepancy-pane.component';
import {DrawingDashboardDetailsComponent} from './views/drawing-dashboard-details/drawing-dashboard-details.component';
import {DrawingManagementComponent} from './views/drawing-management/drawing-management.component';
import {DrawingBulkUploadComponent} from './views/drawing-bulk-upload/drawing-bulk-upload.component';
import {DrawingManagementTableComponent} from './views/drawing-details/components/drawing-management-table/drawing-management-table.component';
import {DrawingDiscrepancyTableComponent} from './views/drawing-details/components/drawing-discrepancy-table/drawing-discrepancy-table.component';
import {SpaceReportsComponent} from './views/space-reports/space-reports.component';
import {SpaceOccupantGraphicalSearchComponent} from './views/space-occupant-graphical-search/space-occupant-graphical-search.component';

@NgModule({
  imports: [
    CommonModule,
    DirectivesModule,
    FormsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
    UIRouterModule,
    CommonComponentsModule,
    SpaceComponentModule,
    SpaceRoutingModule,
    ReactiveFormsModule,
  ],
  declarations: [
    DrawingAddRoomsResultsComponent,
    DrawingAddRoomsComponent,
    DrawingBulkUploadComponent,
    DrawingConversionNotesPaneComponent,
    DrawingDetailsComponent,
    DrawingDetailsHeaderComponent,
    DrawingDetailsPaneComponent,
    DrawingDashboardDetailsComponent,
    DrawingDiscrepancyTableComponent,
    DrawingDiscrepancyPaneComponent,
    DrawingManagementComponent,
    DrawingManagementTableComponent,
    DrawingSpaceRecordsPaneComponent,
    SpaceAdditionalComponent,
    SpaceAssetsComponent,
    SpaceAttachmentsComponent,
    SpaceAttributesComponent,
    SpaceBulkUpdateAttributesComponent,
    SpaceBulkUpdateAuditDataComponent,
    SpaceBulkUpdateCategoryCodeComponent,
    SpaceBulkUpdateCleaningRequirementComponent,
    SpaceBulkUpdateConfirmComponent,
    SpaceBulkUpdateCurrentRoomTypeAndCodeComponent,
    SpaceBulkUpdateDesignRoomTypeAndCodeComponent,
    SpaceBulkUpdateDmisComponent,
    SpaceBulkUpdateFloorComponent,
    SpaceBulkUpdateHazardsComponent,
    SpaceBulkUpdateNameComponent,
    SpaceBulkUpdateResultsComponent,
    SpaceBulkUpdateSelectFieldsComponent,
    SpaceBulkUpdateSharedOccupancyComponent,
    SpaceBulkUpdateSignageNameComponent,
    SpaceBulkUpdateTagComponent,
    SpaceBulkUpdateVacantComponent,
    SpaceBulkUpdateZonesComponent,
    SpaceClassificationComponent,
    SpaceCleaningRequirementsComponent,
    SpaceCommunicationsComponent,
    SpaceCoreComponent,
    SpaceDataComponent,
    SpaceDataDropsComponent,
    SpaceDetailsComponent,
    SpaceDrawingComponent,
    SpaceGraphicalSearchComponent,
    SpaceHazardsComponent,
    SpaceHazardsTabPaneComponent,
    SpaceMeasurementComponent,
    SpaceNotesComponent,
    SpaceOccupancyComponent,
    SpaceOccupantDetailComponent,
    SpaceOccupantDetailsComponent,
    SpaceOccupantsAddressComponent,
    SpaceOccupantsAddressTabPaneComponent,
    SpaceOccupantsComponent,
    SpaceOccupantsCoreComponent,
    SpaceOccupantGraphicalSearchComponent,
    SpaceOccupantsRoomRecordComponent,
    SpaceOccupantsRoomRecordTabPaneComponent,
    SpaceProjectsComponent,
    SpaceRecordAuditComponent,
    SpaceRelatedRecordsTabPaneComponent,
    SpaceRequirementsComponent,
    SpaceWorkOrdersComponent,
    SpaceBulkUpdatePrimaryOccupantComponent,
    NewSpaceComponent,
    NewSpaceOccupantComponent,
    SpaceComponent,
    SpaceReportsComponent
  ],
  providers: [
    DecimalPipe,
  ]

})
export class SpaceModule {
}
