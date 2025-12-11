import {Component, OnDestroy, Input, ElementRef} from '@angular/core';
import {Step} from '../models/step.model';
import {SxsService} from '../sxs.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-step',
  templateUrl: './step.component.html'
})
export class StepComponent implements OnDestroy {

  public step: Step;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private el: ElementRef,
              public sxsService: SxsService) {

    sxsService.currentStep$.pipe(takeUntil(this.destroy$)).subscribe(
      step => {
        this.makeCurrent(step.idx === this.step.idx);
      }
    );
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set stepModel(step: Step) {
    this.step = step;
  }

  public makeCurrent(val: boolean) {
    if (this.step) {
      this.step.isCurrent = val;

      if (val) {
        // TODO transition in css is animating the changes to the text color, but not the scrolling.  Want to do something like this:
        // this.parentSXS.$stepsContainer.animate({ scrollTop: this.scrollPosition}, 500, function() { });
        this.el.nativeElement.scrollIntoView({block: 'center'});
      }
    }
  }


}
