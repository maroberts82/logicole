import { Component, OnInit, Input } from '@angular/core';
import { SidePanelService } from '../../../services/side-panel.service';

@Component({
  selector: 'lc-right-side-panel',
  templateUrl: './lc-right-side-panel.component.html'
})
export class LcRightSidePanelComponent implements OnInit {

  @Input() public isOpen: boolean;
  @Input() public panelWidth: string;

  private isPanelOpen: boolean = false;

  constructor(public sidePanelService: SidePanelService) { }

  public ngOnInit() {
    if (this.isOpen) {
      this.isPanelOpen = true;
    }
    this.onParametersChanged();
  }

  private onParametersChanged(): void {
    if (this.panelWidth) {
      this.sidePanelService.rightPanelWidthOpened = this.panelWidth;
    }

    // Because all the side panels share the same service we have to check this so the
    // so the panel is correctly open/close when the page opens.
    if (this.isPanelOpen !== this.sidePanelService.isRightPanelShown) {
      this.sidePanelService.toggleRightPanel();
    }
  }
}
