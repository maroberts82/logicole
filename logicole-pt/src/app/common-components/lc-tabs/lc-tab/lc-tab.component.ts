import {Component, Input, OnInit, TemplateRef, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-tab',
  templateUrl: './lc-tab.component.html'
})
export class LcTabComponent implements OnInit {

  @Input()
  public tabId: string;
  @Input()
  public text: string;
  @Input()
  public title: string;
  @Input()
  public ariaLabel: string;

  @ViewChild('tabTemplate', {static: true})
  public tabTemplate: TemplateRef<any>;

  constructor() {
  }

  public ngOnInit(): void {
    if (!this.title) {
      this.title = `View ${this.text}`;
    }
    if (!this.ariaLabel) {
      this.ariaLabel = `${this.text}`;
    }
  }

}
