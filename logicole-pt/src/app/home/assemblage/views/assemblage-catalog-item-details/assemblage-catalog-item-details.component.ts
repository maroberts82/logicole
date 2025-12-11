import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-assemblage-catalog-item-details',
  templateUrl: './assemblage-catalog-item-details.component.html'
})
export class AssemblageCatalogItemDetailsComponent implements OnInit, OnDestroy {
  public application: string = 'AM';
  public display: boolean;
  private transitionParams: any;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  constructor(private transition: Transition) { }

  public ngOnInit() {
    this.transitionParams = this.transition.params();
    if (this.transitionParams && this.transitionParams.display) {
      this.display = this.transitionParams.display;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
