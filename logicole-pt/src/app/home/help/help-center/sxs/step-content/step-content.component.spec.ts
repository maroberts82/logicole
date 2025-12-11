import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {StepContentComponent} from './step-content.component';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../../services/services.module';
import {HelpCenterService} from '../../help-center.service';
import {HelpCenterServiceMock} from '../../help-center.service.mock';
import {PxPipe} from '../../px.pipe';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {SxsService} from '../sxs.service';
import {SxsServiceMock} from '../sxs.service.mock';

describe('StepContentComponent', () => {
  let component: StepContentComponent;
  let fixture: ComponentFixture<StepContentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [StepContentComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: SxsService, useClass: SxsServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StepContentComponent);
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
