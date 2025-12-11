import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TaxonomySearchControlComponent} from './taxonomy-search-control.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcLoadingIconComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {TaxonomyDataServiceMock} from '../../../services/taxonomy-data.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('TaxonomySearchControlComponent', () => {
  let component: TaxonomySearchControlComponent;
  let fixture: ComponentFixture<TaxonomySearchControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        TaxonomySearchControlComponent,
        LcTextInputComponent,
        LcButtonComponent,
        LcLoadingIconComponent
      ],
      providers: [
        LoggerService,
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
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
    fixture = TestBed.createComponent(TaxonomySearchControlComponent);
    component = fixture.componentInstance;
    component.initialUnspscCode = 'test';
    component.selectedUnspscRecord = new UnspscRecord();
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
