import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {RefDataSearchComponent} from './ref-data-search.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {ViewsModule} from '../../jmlfdc-admin/system-notification/views/views.module';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {UIRouterModule} from '@uirouter/angular';
import {RefDataListComponent} from './components/ref-data-list/ref-data-list.component';
import {DirectivesModule} from '../../../directives/directives.module';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule,
    PipesModule,
    FormsModule,
    ViewsModule,
    UIRouterModule,
    DirectivesModule
  ],
  declarations: [RefDataSearchComponent, RefDataListComponent],
  exports: [RefDataSearchComponent]
})
export class RefDataSearchModule {
}
