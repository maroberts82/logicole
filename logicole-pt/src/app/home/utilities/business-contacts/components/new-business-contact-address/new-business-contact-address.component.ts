import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-new-business-contact-address',
  templateUrl: './new-business-contact-address.component.html',
  styles: []
})
export class NewBusinessContactAddressComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('editAddressForm') public editAddressForm: NgForm;

  @Output() public saveBusinessContactAddressClicked: EventEmitter<string> = new EventEmitter();

  constructor(public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isAddressFormValid(): boolean {
    return this.editAddressForm.valid;
  }

  public isAddressFormDirty(): boolean {
    if (this.editAddressForm) {
      return this.editAddressForm.dirty;
    } else {
      return false;
    }
  }

}
