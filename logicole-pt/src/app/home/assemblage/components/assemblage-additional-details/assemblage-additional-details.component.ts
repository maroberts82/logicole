import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Assemblage} from '../../models/assemblage.model';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {AssemblageService} from '../../services/assemblage.service';

@Component({
  selector: 'lc-assemblage-additional-details',
  templateUrl: './assemblage-additional-details.component.html'
})
export class AssemblageAdditionalDetailsComponent implements OnInit, OnDestroy {

  @Input() public newAssemblage: boolean = false;
  @Input() public assemblage: Assemblage;
  @Input() public assemblageItem: AssemblageItem;

  public itemCollapsed: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private navigationService: StateNavigationService,
              public assemblageService: AssemblageService) { }

  public ngOnInit() { }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addNewItem() {
    this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_ITEM_NEW, {
      'assemblage': this.assemblage
    });
  }
}
