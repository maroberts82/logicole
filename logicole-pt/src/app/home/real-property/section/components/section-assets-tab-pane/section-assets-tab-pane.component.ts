import {Component, OnInit, ViewChild} from '@angular/core';
import {SectionAssetsComponent} from './section-assets/section-assets.component';

@Component({
  selector: 'lc-section-assets-tab-pane',
  templateUrl: './section-assets-tab-pane.component.html',
  styles: []
})
export class SectionAssetsTabPaneComponent implements OnInit {

  @ViewChild('sectionAssetsComponent') public sectionAssetsComponent: SectionAssetsComponent;

  constructor() {
  }

  public ngOnInit() {
  }

  public refreshAssetsPanel() {
    if (this.sectionAssetsComponent) {
      this.sectionAssetsComponent.populateAssetList();
    }
  }

}
