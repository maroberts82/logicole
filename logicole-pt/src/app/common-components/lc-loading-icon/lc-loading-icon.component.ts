import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-loading-icon',
  templateUrl: './lc-loading-icon.component.html'
})
export class LcLoadingIconComponent implements OnInit {

  @Input() public loadingMsg: string;
  @Input() public hideLoadingMsg: boolean = false;

  constructor() { }

  public ngOnInit() {
    if (!this.loadingMsg && !this.hideLoadingMsg){
      this.loadingMsg = 'Loading...';
    }
  }

}
