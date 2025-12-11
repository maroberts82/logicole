import {Component, ElementRef, OnDestroy, OnInit, QueryList, ViewChildren} from '@angular/core';
import {CdkDragDrop, moveItemInArray} from '@angular/cdk/drag-drop';
import {ContentConstants, ElementConstants, RouteConstants} from '@lc-constants/*';
import {EquipmentRequestPrioritization} from './models/equipment-request-prioritization.model';
import {EquipmentRequestPrioritizationService} from './services/equipment-request-prioritization.service';
import {PrioritizationTotalCostPipe} from './services/request-prioritization-total-cost.pipe';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {PermissionService} from '../../../services/permission.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {RequestService} from '../equipment-requests/services/request.service';
import {RequestApiService} from '../equipment-requests/services/request-api.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-equipment-request-prioritization',
  templateUrl: './equipment-request-prioritization.component.html',
  styleUrls: ['./equipment-request-prioritization.component.scss']
})
export class EquipmentRequestPrioritizationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public ACQUISITION_DATE_PLACEHOLDER: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
  public ACQUISITION_DATE_FORMAT: string = ContentConstants.STANDARD_DATE_FORMAT;

  public cancellingRequest: boolean = false;
  public dateRangeOptions: string[] = ['last 30 days', 'last 60 days', 'this fiscal year', 'last fiscal year', 'Custom Dates'];
  public dateRangeSelection: string;
  public loadingPrioritizedRequests: boolean = false;
  public loadingTotalOfRequestsSentToDmlss: boolean = false;
  public todayDate: Date;
  public userSpecifiedStartDate: Date;
  public userSpecifiedEndDate: Date;
  public prioritizedRequests: EquipmentRequestPrioritization[] = [];
  public totalValueofRequests: number;
  public totalValueOfPrioritized: number;

  public canPrioritizeRequests: boolean = false;
  public canSendRequestsToDmlss: boolean = false;
  public canCancelPrioritization: boolean = false;

  public isAllSelected: boolean;
  public isEditingRequestPrioritization: boolean = false;

  @ViewChildren('moveUpButton', {read: ElementRef}) private moveUpButtons: QueryList<ElementRef>;
  @ViewChildren('moveDownButton', {read: ElementRef}) private moveDownButtons: QueryList<ElementRef>;

  constructor(private equipmentRequestPrioritizationService: EquipmentRequestPrioritizationService,
              private filterOn: FilterOnPipe,
              private prioritizationTotalCostPipe: PrioritizationTotalCostPipe,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private requestService: RequestService,
              private requestApiService: RequestApiService) { }

  public ngOnInit() {
    this.initDate();
    this.getPrioritizedRequests();

    this.canPrioritizeRequests = this.permissionService.checkElements(ElementConstants.EQUIP_REQUEST_EDIT_PRIORITIZATION);
    this.canSendRequestsToDmlss = this.permissionService.checkElements(ElementConstants.EQUIP_REQUEST_SEND_PRIORITIZATION_DMLSS);
    this.canCancelPrioritization = this.permissionService.checkElements(ElementConstants.EQUIP_REQUEST_CANCEL_PRIORITIZATION);

  }

  public cancelRequests() {
    this.cancellingRequest = true;
    this.updatePrioritySequence();
    this.equipmentRequestPrioritizationService.cancelPrioritization(this.prioritizedRequests)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.prioritizedRequests = result.map(obj => new EquipmentRequestPrioritization(obj));
          this.totalValueOfPrioritized = 0;
        }
        this.cancellingRequest = false;
        this.requestService.refreshRequestData$.next(true);
      });
  }

  public removeRequestPrioritization(index: number): void {
    this.equipmentRequestPrioritizationService.removeRequestPrioritization(this.prioritizedRequests[index].id)
      .pipe(
        tap(_ => {
          this.isEditingRequestPrioritization = false;
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Request Prioritization removed');
          this.prioritizedRequests = result.map(obj => new EquipmentRequestPrioritization(obj));
          this.totalValueOfPrioritized = this.prioritizationTotalCostPipe.transform(this.prioritizedRequests);
          this.requestService.refreshRequestData$.next(true);
        }
      });
  }

  public drop(event: CdkDragDrop<EquipmentRequestPrioritization[]>) {
    moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    this.totalValueOfPrioritized = this.prioritizationTotalCostPipe.transform(this.prioritizedRequests);
  }

  public getPrioritizedRequests() {
    this.loadingPrioritizedRequests = true;
    this.equipmentRequestPrioritizationService.getPrioritizedRequestPrioritization()
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.prioritizedRequests = this.prioritizedRequests.concat(result.map(obj => new EquipmentRequestPrioritization(obj)));
        this.totalValueOfPrioritized = this.prioritizationTotalCostPipe.transform(this.prioritizedRequests);
        this.loadingPrioritizedRequests = false;
      });
  }

  public getValueOfRequestsSentToDmlss() {
    this.loadingTotalOfRequestsSentToDmlss = true;
    this.totalValueofRequests = null;
    this.equipmentRequestPrioritizationService.getValueOfRequestsSentToDmlss(this.userSpecifiedStartDate, this.userSpecifiedEndDate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.totalValueofRequests = result;
        this.loadingTotalOfRequestsSentToDmlss = false;
      });
  }

  public isSelected() {
    return (this.filterOn.transform(this.prioritizedRequests, 'selected', true)).length > 0;
  }

  public moveRequestDown(previousIndex: number){
    const id: string = this.prioritizedRequests[previousIndex].id;
    const requestToMoveDown = this.prioritizedRequests.splice(previousIndex, 1);
    this.prioritizedRequests.splice(previousIndex + 1, 0, requestToMoveDown[0]);
    setTimeout(() => {
      this.moveDownButtons.find(button => button.nativeElement.id === 'moveDownButton' + id)?.nativeElement.focus();
    });
  }

  public moveRequestUp(previousIndex: number){
    const id: string = this.prioritizedRequests[previousIndex].id;
    const requestToMoveUp = this.prioritizedRequests.splice(previousIndex, 1);
    this.prioritizedRequests.splice(previousIndex - 1, 0, requestToMoveUp[0]);
    setTimeout(() => {
      this.moveUpButtons.find(button => button.nativeElement.id === 'moveUpButton' + id)?.nativeElement.focus();
    });
  }

  public onSelectAllSwitchClick(): void {
    this.prioritizedRequests.forEach((requestPrioritization: EquipmentRequestPrioritization) => {
      if (requestPrioritization.canSendToDmlssAndCancel) {
        requestPrioritization['selected'] = this.isAllSelected;
      }
    });
    this.totalValueOfPrioritized = this.prioritizationTotalCostPipe.transform(this.prioritizedRequests);
  }

  public onSelectedRequestChange(request: EquipmentRequestPrioritization): void {
    if (!request.selected) {
      this.isAllSelected = false;
    }
    this.totalValueOfPrioritized = this.prioritizationTotalCostPipe.transform(this.prioritizedRequests);
  }

  public sendPrioritizedRequestsToDmlss() {
    this.updatePrioritySequence();
    this.equipmentRequestPrioritizationService.sendPrioritizedRequestsToDmlss(this.prioritizedRequests)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.prioritizedRequests = result.map(obj => new EquipmentRequestPrioritization(obj));
          this.totalValueOfPrioritized = 0;
          this.userSpecifiedEndDate = new Date();
          this.getValueOfRequestsSentToDmlss();
          this.requestService.refreshRequestData$.next(true);
        }
    });
  }

  public setDateRange() {
    switch (this.dateRangeSelection){
      case 'Custom Dates':
        console.log('setting custom date');
        // This is a return because we don't want to run the search yet until the user has selected dates
        return;
      case 'last 30 days':
        this.userSpecifiedEndDate = new Date();
        this.userSpecifiedStartDate = new Date();
        this.userSpecifiedStartDate.setDate(this.userSpecifiedEndDate.getDate() - 30);
        break;
      case 'last 60 days':
        this.userSpecifiedEndDate = new Date();
        this.userSpecifiedStartDate = new Date();
        this.userSpecifiedStartDate.setDate(this.userSpecifiedEndDate.getDate() - 60);
        break;
      case 'this fiscal year':
        // First set it to the current date
        const startDate = new Date();

        // This sets the date to October 1
        startDate.setMonth(9);
        startDate.setDate(1);

        // If todayDate is before October then set it to the previous year
        if (this.todayDate.getMonth() < 9) {
          startDate.setFullYear(this.todayDate.getFullYear() - 1);
        }
        this.userSpecifiedEndDate = new Date();
        this.userSpecifiedStartDate = startDate;
        break;
      case 'last fiscal year':
        // First set it to the current date
        const endDate = new Date();
        const startDate2 = new Date();
        // This sets the date to October 1; fiscal year
        endDate.setMonth(8);
        endDate.setDate(30);
        startDate2.setMonth(9);
        startDate2.setDate(1);

        // If todayDate is before October then set it to the previous year
        if (this.todayDate.getMonth() < 9) {
          endDate.setFullYear(this.todayDate.getFullYear() - 1);
        }
        startDate2.setFullYear(endDate.getFullYear() - 1);

        this.userSpecifiedEndDate = endDate;
        this.userSpecifiedStartDate = startDate2;
        break;
      default:
        break;
    }
    this.getValueOfRequestsSentToDmlss();
  }

  public setUserSpecifiedEndDate(date: any) {
    if (this.dateRangeSelection === 'Custom Dates') {
      this.userSpecifiedEndDate = date;
      this.getValueOfRequestsSentToDmlss();
    }
  }

  public setUserSpecifiedStartDate(date: any) {
    if (this.dateRangeSelection === 'Custom Dates') {
      this.userSpecifiedStartDate = date;
      this.getValueOfRequestsSentToDmlss();
    }
  }

  public updatePrioritizedRequests() {
    this.updatePrioritySequence();
    this.equipmentRequestPrioritizationService.updatePrioritizedRequests(this.prioritizedRequests)
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  private initDate() {
    this.todayDate = new Date();
    this.userSpecifiedEndDate = new Date();
    this.userSpecifiedStartDate = new Date();
    this.dateRangeSelection = this.dateRangeOptions[0];
    this.setDateRange();
  }

  private updatePrioritySequence(){
    // set the sequence to the index
    for (let i = 0; i < this.prioritizedRequests.length; i++) {
      this.prioritizedRequests[i].sequence = i;
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToNER(request: EquipmentRequestPrioritization): void {
    this.requestService.clearWorkflow();
    this.navigationService.navigateToState(RouteConstants.LOADING).then(() => {
      this.requestApiService.getEquipmentRequest(request.equipmentRequestId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(equipmentRequest => {
          this.requestService.request = equipmentRequest;
          if (this.requestService.request.workflowProcessingRef.id) {
            this.requestService.loadWorkflowProcessing(this.requestService.request.workflowProcessingRef.id)
              .pipe(takeUntil(this.destroy$))
              .subscribe(() => {
                this.requestService.loadWorkflowDefinition(this.requestService.workflowProcessing.workflowDefinitionRef.id)
                  .pipe(takeUntil(this.destroy$))
                  .subscribe(() => {
                    this.requestService.determineIfRequestIsAtUsersLevel();
                    this.requestService.progressBarElementWidth = {'width': 100 / this.requestService.workflowDefinition.levelDefinitions.length + '%'};

                    this.requestApiService.buildReviews(this.requestService.request.id)
                      .pipe(takeUntil(this.destroy$))
                      .subscribe(reviews => {
                        const currentLevelId = this.requestService.workflowProcessing.currentLevelId;
                        this.requestService.workflowProcessing.levels.find(level => level.levelId === currentLevelId).reviews = reviews;
                        this.requestService.commentToBeAdded = '';
                        if (!this.requestService.workflowProcessing.isCompleted) {
                          this.requestService.loadRequestCompletionOptions()
                            .pipe(takeUntil(this.destroy$))
                            .subscribe(() => {
                              this.goToRequest();
                            });
                        } else {
                          this.goToRequest();
                        }
                      });
                  });
                this.requestService.getWorkflowSmeReviewSummaryList(this.requestService.request.id);
              });
          } else {
            this.goToRequest();
          }
        });
    });
  }

  public onRemoveRequestPrioritization(requestPrioritization: EquipmentRequestPrioritization): void {
    this.isEditingRequestPrioritization = true;
    requestPrioritization.markedForDelete = true;
  }

  public onCancelRemove(requestPrioritization: EquipmentRequestPrioritization): void {
    this.isEditingRequestPrioritization = false;
    requestPrioritization.markedForDelete = false;
  }

  private goToRequest(): void {
    const params = { referer: RouteConstants.EQUIPMENT_PRIORITIZATION };
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_REQUEST, params);
  }
}
