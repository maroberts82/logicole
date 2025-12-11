import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {DodaacFilterPipe} from './dodaac-filter.pipe';
import {ServiceFilterPipe} from './service-filter.pipe';
import {UserFilterPipe} from './user-filter.pipe';

@NgModule({
  imports: [
    CommonModule
  ],
  declarations: [
    DodaacFilterPipe,
    ServiceFilterPipe,
    UserFilterPipe
  ],
  exports: [
    DodaacFilterPipe,
    ServiceFilterPipe,
    UserFilterPipe
  ]
})
export class SlepPipesModule {
}
