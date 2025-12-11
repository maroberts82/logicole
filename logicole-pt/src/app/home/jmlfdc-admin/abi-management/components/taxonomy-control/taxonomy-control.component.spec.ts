import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TaxonomyControlComponent} from './taxonomy-control.component';
import {LcButtonComponent, LcLoadingIconComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {TaxonomyDataService} from '../../services/taxonomy-data.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiTaxonomyApiService} from '../../services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../services/abi-taxonomy-api.service.mock';
import {TaxonomyExplorerControlComponent} from './taxonomy-explorer-control/taxonomy-explorer-control.component';
import {TaxonomySearchControlComponent} from './taxonomy-search-control/taxonomy-search-control.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UnspscRecord} from '../../models/unspsc-record.model';
import {TaxonomyDataServiceMock} from '../../services/taxonomy-data.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';

describe('TaxonomyControlComponent', () => {
  let component: TaxonomyControlComponent;
  let fixture: ComponentFixture<TaxonomyControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        TaxonomyControlComponent,
        TaxonomyExplorerControlComponent,
        TaxonomySearchControlComponent,
        LcButtonComponent,
        LcLoadingIconComponent,
        LcTextInputComponent
      ],
      providers: [
        LoggerService,
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const taxonomyDataService = TestBed.inject(TaxonomyDataService);
    taxonomyDataService.records = [{
      key: 'test',
      level: 0,
      segmentId: '123',
      segmentTitle: 'test'
    } as UnspscRecord];
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaxonomyControlComponent);
    component = fixture.componentInstance;
    component.dtcSelectedUnspscRecord = new UnspscRecord();
    component.dtcInitialUnspscCode = 'test';
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
