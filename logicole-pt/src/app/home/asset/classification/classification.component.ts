import {Component, OnInit} from '@angular/core';

import {SidePanelService} from '../../../services/side-panel.service';
import {AssetClassificationService} from './services/asset-classification.service';

@Component({
  selector: 'lc-classification',
  templateUrl: './classification.component.html'
})
export class ClassificationComponent implements OnInit {
  constructor(public assetClassificationService: AssetClassificationService,
              public sidePanelService: SidePanelService) {
  }

  public ngOnInit() {
  }
}
