import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {LcRpimDataCopyComponent} from './lc-rpim-data-copy/lc-rpim-data-copy.component';
import {LcAssetsControlComponent} from './lc-assets-control/lc-assets-control.component';
import {LcSpaceControlComponent} from './lc-space-control/lc-space-control.component';
import {LcTextExpanderComponent} from './lc-text-expander/lc-text-expander.component';
import {LcMessageBoxControlComponent} from './lc-message-box-control/lc-message-box-control.component';
import {CommonComponentsModule} from '@lc-common-components';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import {DirectivesModule} from '../../../directives/directives.module';
import {LcRoomSelectionControlComponent} from './lc-room-selection-control/lc-room-selection-control.component';
import {LcZoneSelectionControlComponent} from './lc-zone-selection-control/lc-zone-selection-control.component';
import {LcOccupantSelectionControlComponent} from './lc-occupant-selection-control/lc-occupant-selection-control.component';
import {LcProjectLocationHierarchyComponent} from './lc-location-hierachy/lc-project-location-hierarchy.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    DirectivesModule,
    CommonComponentsModule.forRoot()
  ],
  declarations: [
    LcAssetsControlComponent,
    LcMessageBoxControlComponent,
    LcOccupantSelectionControlComponent,
    LcRoomSelectionControlComponent,
    LcRpimDataCopyComponent,
    LcSpaceControlComponent,
    LcTextExpanderComponent,
    LcZoneSelectionControlComponent,
    LcProjectLocationHierarchyComponent,
  ],

  exports: [
    LcAssetsControlComponent,
    LcMessageBoxControlComponent,
    LcOccupantSelectionControlComponent,
    LcRoomSelectionControlComponent,
    LcRpimDataCopyComponent,
    LcSpaceControlComponent,
    LcTextExpanderComponent,
    LcZoneSelectionControlComponent,
    LcProjectLocationHierarchyComponent,
  ]
})
export class RealPropertyComponentsModule { }
