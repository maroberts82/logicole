import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {StepComponent} from './step.component';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../../services/services.module';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {SxsService} from '../sxs.service';
import {SxsServiceMock} from '../sxs.service.mock';

describe('StepComponent', () => {
  let component: StepComponent;
  let fixture: ComponentFixture<StepComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [StepComponent],
      providers: [
        LoggerService,
        {provide: SxsService, useClass: SxsServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(StepComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
