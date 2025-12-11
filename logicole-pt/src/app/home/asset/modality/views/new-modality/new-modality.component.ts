import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ModalityService} from '../../services/modality.service';
import {Modality} from '../../models/modality.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ModalityEditComponent} from '../../components/modality-main-card/modality-edit/modality-edit.component';
import {Nomenclature} from '../../../classification/nomenclature/models/nomenclature.model';

@Component({
  selector: 'lc-new-modality',
  templateUrl: './new-modality.component.html',
  styleUrls: []
})
export class NewModalityComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public modality: Modality = new Modality();
  public nomenclatures: Nomenclature[] = [];

  @ViewChild(ModalityEditComponent) public modalityDetailComponent: ModalityEditComponent;

  constructor(private modalityService: ModalityService,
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
    this.modalityDetailComponent.save();
  }


}
