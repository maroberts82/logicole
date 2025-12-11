import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'lc-assemblage-shipments',
  templateUrl: './assemblage-shipments.component.html'
})
export class AssemblageShipmentsComponent implements OnInit {
  public isInShipmentTabActive: boolean = true;

  constructor() { }

  ngOnInit(): void {
  }


  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public switchTab(tab: string) {
    if (tab === 'InShipment') {
      this.setInShipmentTabActive();
    }
  }

  private setInShipmentTabActive() {
    this.isInShipmentTabActive = true;
  }
}
