import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {ManufacturerRequestGeneralComponent} from '../manufacturer-request-general/manufacturer-request-general.component';
import {ManufacturerRequestContactComponent} from '../manufacturer-request-contact/manufacturer-request-contact.component';
import {ManufacturerRequestKnownAsComponent} from '../manufacturer-request-known-as/manufacturer-request-known-as.component';

@Component({
  selector: 'lc-manufacturer-request-details',
  templateUrl: './manufacturer-request-details.component.html'
})
export class ManufacturerRequestDetailsComponent implements OnInit, OnDestroy {
  @Input() public editingCard: string = null;
  @Output() public editCardChange: EventEmitter<string> = new EventEmitter<string>();

  public readOnlyMode: boolean = false;
  public createNew: boolean = false;
  public showRejected: boolean = false;
  public showAccepted: boolean = false;

  public editManufacturerRequest: ManufacturerRequest = new ManufacturerRequest();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('manufacturerRequestGeneral')
  public manufacturerRequestGeneral: ManufacturerRequestGeneralComponent;
  @ViewChild('manufacturerRequestContact')
  public manufacturerRequestContact: ManufacturerRequestContactComponent;
  @ViewChild('manufacturerRequestKnownAs')
  public manufacturerRequestKnownAs: ManufacturerRequestKnownAsComponent;

  constructor(public classificationRequestService: ClassificationRequestService,
              private utilService: UtilService) { }

  public ngOnInit() {
    if (this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedManufacturerRequest.id)) {
      this.createNew = true;
    } else if (this.classificationRequestService.selectedManufacturerRequest.status !== ClassificationRequestStatus.SUBMITTED_FOR_REVIEW
      && this.classificationRequestService.selectedManufacturerRequest.status !== ClassificationRequestStatus.REWORK) {
      this.readOnlyMode = true;
    }

    if (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.ACCEPTED) {
      this.showAccepted = true;
    } else if (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.REJECTED) {
      this.showRejected = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditCard(editing: string | null): void {
    this.editCardChange.emit(editing);
  }

}
