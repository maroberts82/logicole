import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {EnterpriseSourcingService} from '../../services/enterprise-sourcing.service';

@Component({
  selector: 'lc-item-sourcing-detail-content',
  templateUrl: './enterprise-sourcing-detail-content.component.html'
})
export class EnterpriseSourcingDetailContentComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editMode: boolean = false;
  public canEdit: boolean = false;

  public get yesNo(): object[] {
    return [{value: true, text: 'Yes'}, {value: false, text: 'No'}];
  }

  @ViewChild('itemSourcingDetailForm')
  public itemSourcingDetailForm: NgForm;

  constructor(public enterpriseSourcingService: EnterpriseSourcingService, public utilService: UtilService,
              private logger: LoggerService, public notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.load();
  }

  private load(): void {
    this.enterpriseSourcingService.selectedItem = this.enterpriseSourcingService.currentEnterpriseSourcing;
    }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.enterpriseSourcingService.refreshComponents$,
      this.load.bind(this));
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }
}
