import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {ServiceRequest} from '../../../../models/service-request.model';
import {NgForm} from '@angular/forms';
import {PriorityGroup} from '../../../work-orders/models/priority-group.model';
import {Subject} from 'rxjs';
import {map, takeUntil, tap} from 'rxjs/operators';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {ServiceRequestService} from '../../services/service-request.service';

@Component({
  selector: 'lc-service-request-details-content',
  templateUrl: './service-request-details-content.component.html'
})
export class ServiceRequestDetailsContentComponent implements OnInit {

  @Input()
  public serviceRequest: ServiceRequest;
  @Input()
  public isActionButtonsAvailable: boolean;
  @Input()
  public isEditMode: boolean;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public updateDetails: EventEmitter<ServiceRequest> = new EventEmitter<ServiceRequest>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('serviceRequestDetailsForm')
  public serviceRequestDetailsForm: NgForm;
  public minRequestDate: Date;
  public maxRequestDate: Date;

  public requestTypes: string[];
  public priorityGroups: PriorityGroup[];

  public originalServiceRequest: ServiceRequest;

  constructor(private notificationService: NotificationService,
              private serviceRequestService: ServiceRequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.setRequestDateLimits();
    this.loadRequestTypeOptions();
    this.loadPriorityGroupOptions();
  }

  public setRequestDateLimits(): void {
    this.minRequestDate = this.utilService.getPastDate(60);
    this.maxRequestDate = new Date();
  }

  public loadRequestTypeOptions(): void {
    this.serviceRequestService.getRequestTypes().pipe(
      tap(typeRefs => this.requestTypes = typeRefs),
      map(() => null),
      takeUntil(this.destroy$)
    ).subscribe();
  }

  public loadPriorityGroupOptions(): void {
    this.serviceRequestService.getPriorityGroups().pipe(
      tap(groups => {
        this.priorityGroups = this.utilService.sortResults(groups, 'priority', true);
      }),
      map(() => null),
      takeUntil(this.destroy$)
    ).subscribe();
  }

  public onEditDetails(): void {
    this.isEditMode = true;
    this.originalServiceRequest = this.utilService.deepCopy(this.serviceRequest);
    this.editTriggered.emit(true);
  }

  public onCancelEditDetails(): void {
    this.isEditMode = false;
    this.serviceRequest = this.originalServiceRequest;
    this.editTriggered.emit(false);
  }

  public onSaveDetails(): void {
    if (this.serviceRequestDetailsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.serviceRequestDetailsForm));
      return;
    }
    this.isEditMode = false;
    this.updateDetails.emit(this.serviceRequest);
    this.editTriggered.emit(false);
  }
}
