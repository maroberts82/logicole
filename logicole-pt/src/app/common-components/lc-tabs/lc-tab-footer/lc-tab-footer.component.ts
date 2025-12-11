import {Component, TemplateRef, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-tab-footer',
  templateUrl: './lc-tab-footer.component.html'
})
export class LcTabFooterComponent {

  @ViewChild('footerTemplate', {static: true})
  public footerTemplate: TemplateRef<any>;

  constructor() {
  }

}
