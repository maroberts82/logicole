import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LossInformationViewComponent} from './loss-information-view.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';

describe('LossInformationViewComponent', () => {
  let component: LossInformationViewComponent;
  let fixture: ComponentFixture<LossInformationViewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [LossInformationViewComponent],
      providers: [
        InterceptorService,
        LoggerService,
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock}
      ]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LossInformationViewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
