import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'lc-assemblage-checkout',
  templateUrl: './assemblage-checkout.component.html'
})
export class AssemblageCheckoutComponent implements OnInit {
  public application: string = 'AM';

  constructor() { }

  ngOnInit(): void {
  }

}
