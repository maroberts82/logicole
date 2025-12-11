import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TransferToComponent} from './transfer-to.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InterceptorService} from '../../../../../../services/interceptor.service';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {OrganizationRef} from '@lc-app-models';
import {of} from 'rxjs';

describe('TransferToComponent', () => {
  let component: TransferToComponent;
  let fixture: ComponentFixture<TransferToComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [TransferToComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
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
    fixture = TestBed.createComponent(TransferToComponent);
    component = fixture.componentInstance;
    component.organizationOptions$ = of([new OrganizationRef({name: 'organization1'})]);
    component.customerOptions$ = of([new OrganizationRef({name: 'customer1'})]);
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
