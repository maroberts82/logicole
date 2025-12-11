import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {SpecialCharacterSelectComponent} from './components/special-character-select/special-character-select.component';
import {CommonComponentsModule} from '@lc-common-components';

@NgModule({
  declarations: [
    SpecialCharacterSelectComponent
  ],
  imports: [
    CommonModule,
    CommonComponentsModule.forRoot()
  ],
  exports: [
    SpecialCharacterSelectComponent
  ]
})
export class MaintenanceCoreModule {
}
