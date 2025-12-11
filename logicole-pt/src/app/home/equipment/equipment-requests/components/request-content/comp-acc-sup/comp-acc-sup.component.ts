import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-comp-acc-sup',
  templateUrl: './comp-acc-sup.component.html'
})
export class CompAccSupComponent implements OnInit, OnDestroy {

  public extraItemsType: string[] = ['Accessory', 'Component', 'Option', 'Repair Part', 'Supply'];

  @ViewChild('supplementaryItemsForm', {static: true})
  public supplementaryItemsForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.supplementaryItemsForm = this.supplementaryItemsForm;
    this.subscribeToFormChanges();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToFormChanges(): void {
    this.supplementaryItemsForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyCompAccSuppliesForm();
      });
  }

  public verifyCompAccSuppliesForm(): void {
    setTimeout(() => {
      this.requestService.verifyCompAccSuppliesForm();
    });
  }

}
