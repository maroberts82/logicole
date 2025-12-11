import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TrainingReadonlyComponent} from './training-readonly.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';

describe('TrainingReadonlyComponent', () => {
  let component: TrainingReadonlyComponent;
  let fixture: ComponentFixture<TrainingReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [TrainingReadonlyComponent],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(TrainingReadonlyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
