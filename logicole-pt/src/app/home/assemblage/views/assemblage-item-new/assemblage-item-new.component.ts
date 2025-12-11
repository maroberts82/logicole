import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {Assemblage} from '../../models/assemblage.model';
import {TextValue} from '../../../../models/text-value.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {AssemblageService} from '../../services/assemblage.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-assemblage-item-new',
  templateUrl: './assemblage-item-new.component.html'
})
export class AssemblageItemNewComponent implements OnInit, OnDestroy {
  @ViewChild('assemblageItemForm') public assemblageItemForm: NgForm;

  private transitionParams: any;

  public assemblage: Assemblage;

  public areResultsLoading: boolean = false;
  public searchButtonClicked: boolean = false;

  public searchInput: string = '';

  public commingledCodeOptions: TextValue[] = [];
  public criticalCodeOptions: TextValue[] = [];
  public deferredCodeOptions: TextValue[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private transition: Transition,
              public assemblageService: AssemblageService) { }

  public ngOnInit() {
    this.transitionParams = this.transition.params();

    this.loadAssemblage();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getItems(search?: string): void {

    this.searchButtonClicked = true;

    if (search !== null) {
      this.searchInput = search;
    }
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
  }

  public cancelNewAssemblageItem(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
       'assemblage': this.assemblage,
       'newAssemblage': false
    });
  }

  public loadAssemblage() {
    this.assemblageService.getAssemblageById(this.transitionParams.assemblage.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(assemblage => {
        this.assemblage = assemblage;
      });
  }
}
