import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {TaxonomyExplorerControlComponent} from './taxonomy-explorer-control.component';
import {LoggerService} from '@lc-logger-service';
import {LcLoadingIconComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {AbiTaxonomyApiService} from '../../../services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../services/abi-taxonomy-api.service.mock';
import {TaxonomyDataServiceMock} from '../../../services/taxonomy-data.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('TaxonomyExplorerControlComponent', () => {
  let component: TaxonomyExplorerControlComponent;
  let fixture: ComponentFixture<TaxonomyExplorerControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        TaxonomyExplorerControlComponent,
        LcLoadingIconComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
      ]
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
    fixture = TestBed.createComponent(TaxonomyExplorerControlComponent);
    component = fixture.componentInstance;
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
