import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvOwnersComponent} from './inv-owners.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvOwnersFilterPipe} from './pipes/inv-owners-filter.pipe';
import {InvOwnerDetailsComponent} from './inv-owner-details/inv-owner-details.component';
import {UIRouterModule} from '@uirouter/angular';
import {DirectivesModule} from '../../../directives/directives.module';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule,
    PipesModule,
    DirectivesModule,
    UIRouterModule
  ],
  declarations: [
    InvOwnersComponent,
    InvOwnerDetailsComponent,
    InvOwnersFilterPipe
  ],
  exports: [
    InvOwnersComponent,
    InvOwnerDetailsComponent
  ]
})
export class InvOwnersModule {
}
