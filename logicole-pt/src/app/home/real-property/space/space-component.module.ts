import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {SpaceManagementComponent} from './views/space-management/space-management.component';
import {CommonComponentsModule} from '@lc-common-components';
import {SpaceSizeFilterComponent} from './components/space-size-filter/space-size-filter.component';
import {SpaceVacantFilterComponent} from './components/space-vacant-filter/space-vacant-filter.component';
import {SpaceAuditFilterComponent} from './components/space-audit-filter/space-audit-filter.component';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';

@NgModule({
    imports: [
        FormsModule,
        CommonModule,
        DirectivesModule,
        CommonComponentsModule,
        ReactiveFormsModule,
        UIRouterModule
    ],
  declarations: [
    SpaceManagementComponent,
    SpaceSizeFilterComponent,
    SpaceVacantFilterComponent,
    SpaceAuditFilterComponent
  ],

  exports: [
    SpaceManagementComponent,
    SpaceSizeFilterComponent,
    SpaceVacantFilterComponent,
    SpaceAuditFilterComponent
  ]
})
export class SpaceComponentModule {
}
