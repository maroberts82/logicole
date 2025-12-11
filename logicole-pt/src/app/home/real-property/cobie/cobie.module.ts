import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {RealPropertyComponentsModule} from '../components/real-property-components.module';
import {COBieAdministrationComponent} from './views/cobie-administration/cobie-administration.component';
import {COBieComponent} from './cobie.component';
import {COBieRoutingModule} from './cobie-routing.module';
import {COBieImportComponent} from './components/cobie-import/cobie-import.component';
import {COBieExportComponent} from './components/cobie-export/cobie-export.component';
import {COBieDetailsComponent} from './views/cobie-details/cobie-details.component';
import {COBieContactComponent} from './components/cobie-contact/cobie-contact.component';
import {COBieFacilityComponent} from './components/cobie-facility/cobie-facility.component';
import {COBieSpaceComponent} from './components/cobie-space/cobie-space.component';
import {COBieAttributeComponent} from './components/cobie-attribute/cobie-attribute.component';
import {COBieFloorComponent} from './components/cobie-floor/cobie-floor.component';
import {COBieZoneComponent} from './components/cobie-zone/cobie-zone.component';
import {COBieEquipmentComponent} from './components/cobie-equipment/cobie-equipment.component';

@NgModule({
  declarations: [
    COBieComponent,
    COBieAdministrationComponent,
    COBieExportComponent,
    COBieImportComponent,
    COBieAttributeComponent,
    COBieContactComponent,
    COBieDetailsComponent,
    COBieEquipmentComponent,
    COBieFacilityComponent,
    COBieFloorComponent,
    COBieSpaceComponent,
    COBieZoneComponent
  ],
  imports: [
    COBieRoutingModule,
    CommonComponentsModule,
    CommonModule,
    DirectivesModule,
    FormsModule,
    ReactiveFormsModule,
    RealPropertyComponentsModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot(),
    UIRouterModule
  ]
})
export class COBieModule {
}
