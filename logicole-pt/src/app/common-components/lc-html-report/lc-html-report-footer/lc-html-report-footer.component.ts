import {Component, Input, TemplateRef, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-html-report-footer',
  templateUrl: './lc-html-report-footer.component.html'
})
export class LcHtmlReportFooterComponent {
  @Input()
  public custom: TemplateRef<void>;
  @Input()
  public height: number = 0;

  @ViewChild(TemplateRef)
  public template;

  constructor() {
  }

  public getHeight(): number {
    return this.height * 1;
  }
}
