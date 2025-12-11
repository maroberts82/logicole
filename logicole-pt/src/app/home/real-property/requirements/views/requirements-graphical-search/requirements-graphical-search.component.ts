import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-requirements-graphical-search',
  templateUrl: './requirements-graphical-search.component.html'
})

export class RequirementsGraphicalSearchComponent implements OnInit, OnDestroy {

  public roomIds: Array<string> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private transition: Transition) {
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().roomIds) {
      this.roomIds = this.transition.params().roomIds;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
