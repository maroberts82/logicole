import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TransferSummaryComponent} from './transfer-summary.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {Asset} from '../../../../asset-management/models/asset.model';

describe('TransferSummaryComponent', () => {
  let component: TransferSummaryComponent;
  let fixture: ComponentFixture<TransferSummaryComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [TransferSummaryComponent],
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
    fixture = TestBed.createComponent(TransferSummaryComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentList = Array.of(new Asset());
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
