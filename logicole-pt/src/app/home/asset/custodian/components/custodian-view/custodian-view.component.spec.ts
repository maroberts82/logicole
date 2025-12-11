import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CustodianViewComponent} from './custodian-view.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CustodianService} from '../../services/custodian.service';
import {CustodianServiceMock} from '../../services/custodian.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {AssetClassificationServiceMock} from '../../../classification/services/asset-classification.service.mock';

describe('CustodianViewComponent', () => {
  let component: CustodianViewComponent;
  let fixture: ComponentFixture<CustodianViewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        CustodianViewComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: CustodianService, useClass: CustodianServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CustodianViewComponent);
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
