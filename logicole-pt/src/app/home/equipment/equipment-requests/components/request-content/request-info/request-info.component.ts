import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {LoggerService, LoginService} from '@lc-services/*';
import {CurrentUserProfile} from '@lc-app-models';
import {UtilService} from '../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-request-info',
  templateUrl: './request-info.component.html'
})
export class RequestInfoComponent implements OnInit, OnDestroy {

  private currentUser: CurrentUserProfile;
  public requestTypes: any[];
  public requestTypeOptions: any[];
  public requestReasons: any[];
  @Output() public additionalRequestFieldsNeeded: EventEmitter<boolean> = new EventEmitter<boolean>();
  public filteredRequestReasons: any[];
  public criticalCodes: any[];
  public requestTypeCode: string;
  public requestReasonCode: string;
  public minDate: Date = new Date();

  @ViewChild('requestInformationForm', {static: true})
  public requestInformationForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.currentUser = this.loginService.getCurrentUser();
    this.subscribeToFormChanges();
    this.subscribeToRequestDataRefresh();
    this.setInitFields();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToFormChanges(): void {
    this.requestInformationForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyRequestForm();
      });
  }

  public subscribeToRequestDataRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.refreshRequestData$,
      this.setRequestTypeReasonFields.bind(this)
    );

    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.buildRequest$,
      this.refreshRequestInfoComponent.bind(this)
    );
  }

  private verifyRequestForm(): void {
    setTimeout(() => {
      this.requestService.verifyRequestForm();
    });
  }

  public refreshRequestInfoComponent(): void {
    this.setInitFields();
  }

  public setInitFields(): void {
    this.loadRequestTypes();
    this.loadRequestReasons();
    this.loadCriticalityCodes();
    this.minDate.setDate(this.minDate.getDate() + 1);
    this.requestService.requestInformationForm = this.requestInformationForm;
    this.setRequestTypeReasonFields();
  }

  private setRequestTypeReasonFields(): void {
    if (this.requestService.request.requestInformation.requestType) {
      this.requestTypeCode = this.requestService.request.requestInformation.requestType.code;
    } else {
      this.requestTypeCode = null;
    }
    if (this.requestService.request.requestInformation.requestReason) {
      this.requestReasonCode = this.requestService.request.requestInformation.requestReason.code;
    } else {
      this.requestReasonCode = null;
    }
  }

  private loadRequestTypes(): void {
    this.requestApiService.getEquipmentRequestTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(types => {
        this.requestTypes = this.utilService.sortByName(types, 'name');
        this.requestTypeOptions = this.requestTypes.map(type => {
          return {
            text: type.name,
            value: type.code
          };
        });
      });
  }

  private loadRequestReasons(): void {
    this.requestApiService.getEquipmentRequestReasons()
      .pipe(takeUntil(this.destroy$))
      .subscribe(reasons => {
        this.requestReasons = this.utilService.sortByName(reasons, 'name');
        this.setRequestReasons();
      });
  }

  private loadCriticalityCodes(): void {
    if (this.currentUser.profile.currentNodeRef) {
      this.requestApiService.getCriticalCodes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(requestCriticality => {
          this.criticalCodes = requestCriticality[0].criticalCodes.map(code => {
            return {
              text: code.code + ' - ' + code.description,
              value: code.code
            };
          });
        });
    } else {
      this.logger.warn('User is not associated with a organization');
    }
  }

  public setRequestType(code: string): void {
    this.requestService.request.requestInformation.requestType = this.requestTypes.find(type => type.code === code);
    this.requestService.request.requestInformation.requestReason = null;
    this.setRequestTypeReasonFields();
    this.setRequestReasons();
  }

  private setRequestReasons(): void {
    if (this.requestService.request.requestInformation.requestType && (this.requestService.request.requestInformation.requestType.code === 'N' ||
      this.requestService.request.requestInformation.requestType.code === 'A' || this.requestService.request.requestInformation.requestType.code === 'U')) {
      this.additionalRequestFieldsNeeded.emit(true);
      if (this.requestService.request.requestInformation.replacedItems.length === 0) {
        this.requestService.addItemBeingReplaced();
      }
    } else {
      this.requestService.request.requestInformation.replacedItems = [];
      this.additionalRequestFieldsNeeded.emit(false);
      this.requestService.clearItemBeingReplaced();
    }
    this.filteredRequestReasons = [];
    if (this.requestService.request.requestInformation.requestType && this.requestReasons) {
      this.requestReasons.forEach(reason => {
        if (reason.mask.indexOf(this.requestService.request.requestInformation.requestType.code) !== -1) {
          this.filteredRequestReasons.push({text: reason.name, value: reason.code});
        }
      });
    }
    this.requestService.verifyRequestForm();
  }

  public setRequestReason(code: string): void {
    this.requestService.request.requestInformation.requestReason = this.requestReasons.find(reason => reason.code === code);
  }

}
