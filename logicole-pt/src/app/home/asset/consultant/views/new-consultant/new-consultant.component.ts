import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Consultant} from '../../models/consultant.model';
import {ConsultantService} from '../../services/consultant.service';
import {ConsultantEditComponent} from '../../components/consultant-main-card/consultant-edit/consultant-edit.component';

@Component({
  selector: 'lc-new-consultant',
  templateUrl: './new-consultant.component.html',
  styleUrls: []
})
export class NewConsultantComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public consultant: Consultant = new Consultant();

  @ViewChild(ConsultantEditComponent) public consultantDetailComponent: ConsultantEditComponent;

  constructor(private consultantService: ConsultantService,
              private navigationService: StateNavigationService) { }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public save(): void {
    this.consultantDetailComponent.save();
  }


}
