import {Component, OnInit, ViewChild} from '@angular/core';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {LoggerService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {TrainingItem} from '../../../models/training-item.model';

@Component({
  selector: 'lc-training',
  templateUrl: './training.component.html'
})
export class TrainingComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public traineeTypes: string[];
  public trainingLocations: string[];
  public isLoadingTraineeTypes: boolean = false;
  public isLoadingTraineeLocations: boolean = false;

  @ViewChild('trainingForm', { static: true }) public trainingForm: NgForm;

  constructor(private logger: LoggerService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.loadTraineeTypes();
    this.loadTrainingLocations();
    this.subscribeToFormChanges();
  }

  public subscribeToFormChanges(): void {
    this.trainingForm.valueChanges
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.verifyTrainingForm();
      });
  }

  public verifyTrainingForm(): void {
    setTimeout(() => {
      this.requestService.verifyTrainingForm();
    });
  }

  private loadTraineeTypes(): void {
    this.isLoadingTraineeTypes = true;
    this.requestApiService.getTraineeTypes()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingTraineeTypes = false))
      .subscribe(types => {
      this.traineeTypes = this.utilService.sortByName(types, 'equipTraineeTypeTx').map(type => type.equipTraineeTypeTx);
    });
  }

  private loadTrainingLocations(): void {
    this.isLoadingTraineeLocations = true;
    this.requestApiService.getTrainingLocations()
      .pipe(takeUntil(this.destroy$),
        finalize(() => this.isLoadingTraineeLocations = false))
      .subscribe(types => {
      this.trainingLocations = this.utilService.sortByName(types, 'trainingLocationTypeTx').map(type => type.trainingLocationTypeTx);
    });
  }

  public setTrainingType(trainingType: string, training: TrainingItem): void {
    if (trainingType) {
      training.trainees = trainingType;
    } else {
      training.trainees = null;
    }
    this.requestService.verifyTrainingForm();
  }

  public setTrainingLocation(trainingLocation: string, training: TrainingItem): void {
    if (trainingLocation) {
      training.location = trainingLocation;
    } else {
      training.location = null;
    }
    this.requestService.verifyTrainingForm();
  }
}
