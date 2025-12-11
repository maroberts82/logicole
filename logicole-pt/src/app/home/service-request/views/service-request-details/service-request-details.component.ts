import {Component, OnInit, ViewChild} from '@angular/core';
import {ServiceRequest} from '../../../../models/service-request.model';
import {ServiceRequestService} from '../../services/service-request.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {ServiceRequestDetailsContentComponent} from '../../components/service-request-details-content/service-request-details-content.component';
import {ServiceRequestLocationContentComponent} from '../../components/service-request-location-content/service-request-location-content.component';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RouteConstants} from '@lc-constants/*';
import {Attachment} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-service-request-details',
  templateUrl: './service-request-details.component.html'
})
export class ServiceRequestDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public serviceRequest: ServiceRequest;

  @ViewChild(ServiceRequestDetailsContentComponent)
  public serviceRequestDetailsContentComponent: ServiceRequestDetailsContentComponent;
  @ViewChild(ServiceRequestLocationContentComponent)
  public serviceRequestLocationContentComponent: ServiceRequestLocationContentComponent;

  public EQUIPMENT_TAB: string = 'equipment';
  public SURVEY_TAB: string = 'survey';
  public ATTACHMENTS_TAB: string = 'attachments';
  public activeTab: string = this.EQUIPMENT_TAB;

  public isEditEnabled: boolean;
  public isChildInEdit: boolean;
  public hasServiceRequestSurveyPermission: boolean;

  @ViewChild('cancelRequestForm')
  public cancelRequestForm: NgForm;
  public isCancelRequestPending: boolean;

  constructor(private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public serviceRequestService: ServiceRequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.serviceRequest = this.serviceRequestService.currentServiceRequest;
    this.isEditEnabled = this.getEditEnabled();
    this.updatePermissions();
  }

  private getEditEnabled(): boolean {
    const isWorkflowStateValid = this.serviceRequest.workflowState.currentStep.name === 'Submitted'
      && !this.serviceRequest.isRequestCancelPending;
    const isUsersRequest = this.serviceRequest.createdByRef.id === this.loginService.getCurrentUser().profile.id;
    return isWorkflowStateValid && isUsersRequest;
  }

  private updatePermissions(): void {
    const isAboveReviewStep: boolean = this.serviceRequest.workflowState.currentPosition > 2;
    this.hasServiceRequestSurveyPermission = isAboveReviewStep;
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public onCloneServiceRequest(): void {
    this.serviceRequestService.cloneServiceRequest(this.serviceRequest.id).pipe(
      takeUntil(this.destroy$),
    ).subscribe(serviceRequest => {
      this.serviceRequestService.clonedServiceRequest = serviceRequest;
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.SERVICE_REQUEST_NEW, {cloneFromId: this.serviceRequest.id});
    });
  }

  public onUpdateDetails(serviceRequest: ServiceRequest): void {
    this.serviceRequestService.updateDetails(serviceRequest).pipe(
      takeUntil(this.destroy$)
    ).subscribe(serviceRequest => {
      this.serviceRequest = serviceRequest;
      this.notificationService.successMsg('Service Request details saved successfully');
    });
  }

  public onUpdateLocation(serviceRequest: ServiceRequest): void {
    this.serviceRequestService.updateLocation(serviceRequest).pipe(
      takeUntil(this.destroy$)
    ).subscribe(serviceRequest => {
      this.serviceRequest = serviceRequest;
      this.notificationService.successMsg('Service Request location saved successfully');
    });
  }

  public onUpdateAssets(serviceRequest: ServiceRequest): void {
    this.serviceRequestService.updateAssets(serviceRequest).pipe(
      takeUntil(this.destroy$)
    ).subscribe(serviceRequest => {
      this.serviceRequest = serviceRequest;
      this.notificationService.successMsg('Service Request equipment saved successfully');
    });
  }

  public saveAttachment(attachment: Attachment): void {
    this.serviceRequestService.saveAttachment(this.serviceRequest.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      const attachmentIndex = this.serviceRequest.attachments.findIndex(a => a.fileRef.fileId === attachment.fileRef.fileId);
      this.serviceRequest.attachments[attachmentIndex] = response;
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public addAttachment(attachment: Attachment): void {
    this.serviceRequestService.saveAttachment(this.serviceRequest.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.serviceRequest.attachments.push(response);
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public removeAttachment(attachmentId: string): void {
    this.serviceRequestService.removeAttachment(this.serviceRequest.id, attachmentId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.serviceRequest.attachments = response;
      this.notificationService.successMsg('Attachment removed successfully');
    });
  }

  public onCancelRequest(): void {
    if (this.cancelRequestForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.cancelRequestForm, true));
      return;
    }
    this.serviceRequestService.requestCancel(this.serviceRequest).pipe(
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.isCancelRequestPending = false;
      this.notificationService.successMsg('Service Request cancellation requested');
      this.navigationService.navigateToState(RouteConstants.SERVICE_REQUEST_SEARCH);
    });
  }

  public onStartCancelRequest(): void {
    this.serviceRequest.newComment = {text: ''};
    this.isCancelRequestPending = true;
  }

  public onCancelCancelRequest(): void {
    this.isCancelRequestPending = false;
    this.serviceRequest.newComment.text = '';
  }
}
