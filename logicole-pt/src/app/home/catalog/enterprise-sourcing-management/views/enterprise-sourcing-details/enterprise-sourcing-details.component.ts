import {Component, OnDestroy, OnInit} from '@angular/core';
import {StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {EnterpriseSourcingService} from '../../services/enterprise-sourcing.service';

@Component({
  selector: 'lc-item-sourcing-details',
  templateUrl: './enterprise-sourcing-details.component.html'
})
export class EnterpriseSourcingDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public headerTitle: string;

  constructor(public enterpriseSourcingService: EnterpriseSourcingService, public navService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.headerTitle = this.enterpriseSourcingService.selectedItem.enterpriseProductIdentifier + ' Details';
  }

  public onBack(): void {
    this.enterpriseSourcingService.clearState();
    this.navService.back();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
