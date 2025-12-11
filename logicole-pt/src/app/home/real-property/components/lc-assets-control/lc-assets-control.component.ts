import {Component, Input, OnInit} from '@angular/core';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';

@Component({
  selector: 'lc-assets-control',
  templateUrl: './lc-assets-control.component.html'
})
export class LcAssetsControlComponent implements OnInit {
  @Input() public collapsed: boolean = false;
  @Input() public assetRefList: AssetRef[] = [];
  constructor() { }

  public ngOnInit() {
  }

}
