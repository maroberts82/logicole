import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';

@Component({
  selector: 'assemblage-cart',
  templateUrl: './assemblage-cart.component.html',

})
export class AssemblageCartComponent implements OnInit, OnDestroy {
  public application: string = 'AM';
  private destroy$: Subject<boolean> = new Subject<boolean>();
  constructor() { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
