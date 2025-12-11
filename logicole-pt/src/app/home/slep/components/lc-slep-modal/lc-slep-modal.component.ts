import {Component, OnInit} from '@angular/core';

@Component({
  selector: 'lc-slep-modal',
  templateUrl: './lc-slep-modal.component.html'
})
export class LcSlepModalComponent implements OnInit {
  public title: string;
  public body: string;
  public buttons: Array<any>;
  public parent: any;

  constructor() {
  }

  public ngOnInit(): void {
  }

  public onButtonClicked(action: string, text: string): void {
    this.parent.lcModalButtonClicked(action, text);
  }
}
